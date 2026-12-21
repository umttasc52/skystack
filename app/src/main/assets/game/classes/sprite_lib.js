/*
 * Atlas-backed sprite library.
 * Atlas entries are exposed as canvas images so existing CreateJS consumers
 * (Bitmap, SpriteSheet, width/height calculations) remain unchanged.
 */
var GAME_ATLAS_FRAMES = {"but_exit":{"atlas":"ui_atlas.png","x":0,"y":0,"width":1254,"height":1254},"but_restart_small":{"atlas":"ui_atlas.png","x":1254,"y":0,"width":1254,"height":1254},"but_yes":{"atlas":"ui_atlas.png","x":2508,"y":0,"width":1254,"height":1254},"but_home":{"atlas":"ui_atlas.png","x":0,"y":1254,"width":1254,"height":1254},"but_restart":{"atlas":"ui_atlas.png","x":1254,"y":1254,"width":1254,"height":1254},"but_start":{"atlas":"ui_atlas.png","x":2508,"y":1254,"width":1254,"height":1254},"but_no":{"atlas":"ui_atlas.png","x":0,"y":2508,"width":1254,"height":1254},"but_play":{"atlas":"ui_atlas.png","x":1254,"y":2508,"width":1377,"height":1142},"msg_box":{"atlas":"ui_atlas.png","x":0,"y":3762,"width":1623,"height":969},"logo_menu":{"atlas":"ui_atlas.png","x":1623,"y":3762,"width":500,"height":384},"but_fullscreen":{"atlas":"ui_atlas.png","x":2123,"y":3762,"width":184,"height":93},"bg_score":{"atlas":"score_atlas.png","x":0,"y":0,"width":1254,"height":1254},"audio_icon":{"atlas":"score_atlas.png","x":0,"y":1254,"width":1764,"height":891},"bg_bestscore":{"atlas":"score_atlas.png","x":0,"y":2145,"width":1774,"height":887}};

function CSpriteLibrary() {
    var _oLibSprites = {};
    var _oAtlases = {};
    var _iNumSprites = 0;
    var _iCntSprites = 0;
    var _cbCompleted;
    var _cbTotalCompleted;
    var _cbOwner;

    this.init = function(cbCompleted, cbTotalCompleted, cbOwner) {
        _iNumSprites = 0;
        _iCntSprites = 0;
        _cbCompleted = cbCompleted;
        _cbTotalCompleted = cbTotalCompleted;
        _cbOwner = cbOwner;
        _oLibSprites = {};
        _oAtlases = {};
    };

    this.addSprite = function(szKey, szPath) {
        if (Object.prototype.hasOwnProperty.call(_oLibSprites, szKey)) {
            return;
        }

        var frame = GAME_ATLAS_FRAMES[szKey];
        if (frame) {
            var atlasPath = "./images/atlases/" + frame.atlas;
            if (!_oAtlases[frame.atlas]) {
                _oAtlases[frame.atlas] = {
                    path: atlasPath,
                    image: new Image(),
                    loaded: false,
                    frames: {}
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
            image: new Image()
        };
        _iNumSprites++;
    };

    this.getSprite = function(szKey) {
        if (!Object.prototype.hasOwnProperty.call(_oLibSprites, szKey)) {
            return null;
        }

        var entry = _oLibSprites[szKey];
        if (!entry.atlas) {
            return entry.image;
        }

        var atlas = _oAtlases[entry.atlas];
        if (!atlas || !atlas.loaded) {
            return null;
        }

        if (!entry.canvas) {
            var frame = entry.frame;
            var canvas = document.createElement("canvas");
            canvas.width = frame.width;
            canvas.height = frame.height;
            var context = canvas.getContext("2d");
            context.drawImage(
                atlas.image,
                frame.x, frame.y, frame.width, frame.height,
                0, 0, frame.width, frame.height
            );
            entry.canvas = canvas;
        }
        return entry.canvas;
    };

    this._onSpritesLoaded = function() {
        _cbTotalCompleted.call(_cbOwner);
    };

    this._onSpriteLoaded = function() {
        _cbCompleted.call(_cbOwner);
        if (++_iCntSprites === _iNumSprites) {
            this._onSpritesLoaded();
        }
    };

    this.loadSprites = function() {
        var self = this;

        for (var atlasName in _oAtlases) {
            if (!Object.prototype.hasOwnProperty.call(_oAtlases, atlasName)) continue;
            (function(atlas) {
                atlas.image.onload = function() {
                    atlas.loaded = true;
                    self._onSpriteLoaded();
                };
                atlas.image.onerror = function() {
                    console.error("Unable to load sprite atlas: " + atlas.path);
                };
                atlas.image.src = atlas.path;
            })(_oAtlases[atlasName]);
        }

        for (var key in _oLibSprites) {
            if (!Object.prototype.hasOwnProperty.call(_oLibSprites, key)) continue;
            var entry = _oLibSprites[key];
            if (entry.atlas) continue;

            (function(sprite) {
                sprite.image.onload = function() {
                    self._onSpriteLoaded();
                };
                sprite.image.onerror = function() {
                    console.error("Unable to load sprite: " + sprite.path);
                };
                sprite.image.src = sprite.path;
            })(entry);
        }

        if (_iNumSprites === 0) {
            this._onSpritesLoaded();
        }
    };

    this.getNumSprites = function() {
        return _iNumSprites;
    };
}
