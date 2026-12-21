/*
 * Atlas-backed sprite library.
 * Each atlas frame is exposed as a canvas image, preserving the existing
 * CreateJS Bitmap and SpriteSheet interfaces and their original dimensions.
 */
var GAME_ATLAS_FRAMES = {
    "but_exit": { atlas: "ui_atlas.webp", x: 0, y: 0, width: 1254, height: 1254 },
    "but_restart_small": { atlas: "ui_atlas.webp", x: 1254, y: 0, width: 1254, height: 1254 },
    "but_yes": { atlas: "ui_atlas.webp", x: 2508, y: 0, width: 1254, height: 1254 },
    "but_home": { atlas: "ui_atlas.webp", x: 0, y: 1254, width: 1254, height: 1254 },
    "but_restart": { atlas: "ui_atlas.webp", x: 1254, y: 1254, width: 1254, height: 1254 },
    "but_start": { atlas: "ui_atlas.webp", x: 2508, y: 1254, width: 1254, height: 1254 },
    "but_no": { atlas: "ui_atlas.webp", x: 0, y: 2508, width: 1254, height: 1254 },
    "but_play": { atlas: "ui_atlas.webp", x: 1254, y: 2508, width: 1377, height: 1142 },
    "msg_box": { atlas: "ui_atlas.webp", x: 0, y: 3762, width: 1623, height: 969 },
    "logo_menu": { atlas: "ui_atlas.webp", x: 1623, y: 3762, width: 500, height: 384 },
    "but_fullscreen": { atlas: "ui_atlas.webp", x: 2123, y: 3762, width: 184, height: 93 },
    "bg_score": { atlas: "score_atlas.webp", x: 0, y: 0, width: 1254, height: 1254 },
    "audio_icon": { atlas: "score_atlas.webp", x: 0, y: 1254, width: 1764, height: 891 },
    "bg_bestscore": { atlas: "score_atlas.webp", x: 0, y: 2145, width: 1774, height: 887 }
};

var GAME_STANDALONE_SIZES = {
    "bg_menu": { width: 960, height: 1440 },
    "bg_game": { width: 960, height: 1440 },
    "progress_bar": { width: 476, height: 30 }
};

function CSpriteLibrary() {
    var _oLibSprites = {};
    var _oAtlases = {};
    var _iNumSprites = 0;
    var _iCntSprites = 0;
    var _cbCompleted;
    var _cbTotalCompleted;
    var _cbOwner;
    var _bCompleted = false;

    this.init = function(cbCompleted, cbTotalCompleted, cbOwner) {
        _iNumSprites = 0;
        _iCntSprites = 0;
        _bCompleted = false;
        _cbCompleted = cbCompleted;
        _cbTotalCompleted = cbTotalCompleted;
        _cbOwner = cbOwner;
        _oLibSprites = {};
        _oAtlases = {};
    };

    this.addSprite = function(szKey, szPath) {
        if (Object.prototype.hasOwnProperty.call(_oLibSprites, szKey)) return;

        var frame = GAME_ATLAS_FRAMES[szKey];
        if (frame) {
            if (!_oAtlases[frame.atlas]) {
                _oAtlases[frame.atlas] = {
                    path: "./images/atlases/" + frame.atlas,
                    image: new Image(),
                    loaded: false,
                    failed: false,
                    settled: false
                };
                _iNumSprites++;
            }
            _oLibSprites[szKey] = {
                atlas: frame.atlas,
                frame: frame,
                canvas: null
            };
            return;
        }

        _oLibSprites[szKey] = {
            path: szPath,
            image: new Image(),
            failed: false,
            fallback: GAME_STANDALONE_SIZES[szKey] || { width: 1, height: 1 }
        };
        _iNumSprites++;
    };

    this.getSprite = function(szKey) {
        if (!Object.prototype.hasOwnProperty.call(_oLibSprites, szKey)) return null;

        var entry = _oLibSprites[szKey];
        if (!entry.atlas) {
            return entry.failed ? this._createFallback(entry.fallback.width, entry.fallback.height) : entry.image;
        }

        var atlas = _oAtlases[entry.atlas];
        if (!atlas || !atlas.loaded) return null;

        if (!entry.canvas) {
            var frame = entry.frame;
            entry.canvas = document.createElement("canvas");
            entry.canvas.width = frame.width;
            entry.canvas.height = frame.height;
            if (!atlas.failed) {
                var context = entry.canvas.getContext("2d");
                if (context) {
                    context.drawImage(
                        atlas.image,
                        frame.x, frame.y, frame.width, frame.height,
                        0, 0, frame.width, frame.height
                    );
                    if (szKey === "but_yes") {
                        var imageData = context.getImageData(0, 0, frame.width, frame.height);
                        var pixels = imageData.data;
                        var pixelCount = frame.width * frame.height;
                        var visited = new Uint8Array(pixelCount);
                        var queue = new Int32Array(pixelCount);
                        var head = 0;
                        var tail = 0;

                        function addBackgroundPixel(index) {
                            if (visited[index]) return;
                            var offset = index * 4;
                            if (pixels[offset + 3] === 0 ||
                                Math.max(pixels[offset], pixels[offset + 1], pixels[offset + 2]) > 72) return;
                            visited[index] = 1;
                            queue[tail++] = index;
                        }

                        for (var edgeX = 0; edgeX < frame.width; edgeX++) {
                            addBackgroundPixel(edgeX);
                            addBackgroundPixel((frame.height - 1) * frame.width + edgeX);
                        }
                        for (var edgeY = 0; edgeY < frame.height; edgeY++) {
                            addBackgroundPixel(edgeY * frame.width);
                            addBackgroundPixel(edgeY * frame.width + frame.width - 1);
                        }

                        while (head < tail) {
                            var index = queue[head++];
                            pixels[index * 4 + 3] = 0;
                            var x = index % frame.width;
                            var y = Math.floor(index / frame.width);
                            if (x > 0) addBackgroundPixel(index - 1);
                            if (x + 1 < frame.width) addBackgroundPixel(index + 1);
                            if (y > 0) addBackgroundPixel(index - frame.width);
                            if (y + 1 < frame.height) addBackgroundPixel(index + frame.width);
                        }

                        context.putImageData(imageData, 0, 0);
                    }
                }
            }
        }
        return entry.canvas;
    };

    this._createFallback = function(width, height) {
        var canvas = document.createElement("canvas");
        canvas.width = width;
        canvas.height = height;
        return canvas;
    };

    this._onSpritesLoaded = function() {
        if (_bCompleted) return;
        _bCompleted = true;
        if (typeof _cbTotalCompleted === "function") _cbTotalCompleted.call(_cbOwner);
    };

    this._onSpriteLoaded = function() {
        if (typeof _cbCompleted === "function") _cbCompleted.call(_cbOwner);
        _iCntSprites++;
        if (_iCntSprites >= _iNumSprites) this._onSpritesLoaded();
    };

    this.loadSprites = function() {
        var self = this;

        for (var atlasName in _oAtlases) {
            if (!Object.prototype.hasOwnProperty.call(_oAtlases, atlasName)) continue;
            (function(atlas) {
                function settle(failed) {
                    if (atlas.settled) return;
                    atlas.settled = true;
                    atlas.loaded = true;
                    atlas.failed = failed;
                    if (failed) console.error("Unable to load sprite atlas: " + atlas.path);
                    self._onSpriteLoaded();
                }
                atlas.image.onload = function() { settle(false); };
                atlas.image.onerror = function() { settle(true); };
                atlas.image.src = atlas.path;
            })(_oAtlases[atlasName]);
        }

        for (var key in _oLibSprites) {
            if (!Object.prototype.hasOwnProperty.call(_oLibSprites, key)) continue;
            var entry = _oLibSprites[key];
            if (entry.atlas) continue;

            (function(sprite) {
                var settled = false;
                function settle(failed) {
                    if (settled) return;
                    settled = true;
                    sprite.failed = failed;
                    if (failed) console.error("Unable to load sprite: " + sprite.path);
                    self._onSpriteLoaded();
                }
                sprite.image.onload = function() { settle(false); };
                sprite.image.onerror = function() { settle(true); };
                sprite.image.src = sprite.path;
            })(entry);
        }

        if (_iNumSprites === 0) this._onSpritesLoaded();
    };

    this.getNumSprites = function() {
        return _iNumSprites;
    };
}
