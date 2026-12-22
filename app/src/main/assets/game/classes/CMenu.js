function CMenu() {
    var _pStartPosAudio;
    var _pStartPosPlay;
    var _pStartPosInfo;
    var _pStartPosFullscreen;

    var _oBg;
    var _oFBg;
    var _oButPlay;
    var _oButPrivacy;
    var _oButNoAds;
    var _oButRestore;
    var _oFade;
    var _oAudioToggle;
    var _oContainerReset;
    var _oContainerStack;
    var _oButFullscreen;
    var _fRequestFullScreen = null;
    var _fCancelFullScreen = null;
    var _bTransitioning = false;

    var _oLogo;
    this._init = function() {
        var savedBestScore = getItem("box_best_score");
        var parsedBestScore = Number(savedBestScore);
        s_iBestScore = savedBestScore !== null && isFinite(parsedBestScore)
            && parsedBestScore >= 0 ? Math.floor(parsedBestScore) : 0;

        var iColorPos = Math.floor(Math.random() * COLOR_GRADIENTS_STACKS.length);
        var oBackground = document.getElementById("game-background");
        if (oBackground) {
            oBackground.style.backgroundImage = 'url("images/bg_menu.webp")';
        }

        _oContainerStack = new createjs.Container();
        s_oStage.addChild(_oContainerStack);
        var iRate = 1.3;
        var aEdge = new Array();
        for (var i = 0; i < NUM_OF_EDGES_FOR_STACK; i++) {
            aEdge.push(new CEdge(START_EDGES_POSITION[i].startX * iRate, START_EDGES_POSITION[i].startY * iRate,
                START_EDGES_POSITION[i].endX * iRate, START_EDGES_POSITION[i].endY * iRate));
        }

        var iBgColorPos = iColorPos + 32;
        if (iBgColorPos >= COLOR_GRADIENTS_STACKS.length) {
            var iDif = iBgColorPos - COLOR_GRADIENTS_STACKS.length;
            iBgColorPos = iDif;
        }

        var oPos = {
            x: CANVAS_WIDTH_HALF - 122,
            y: CANVAS_HEIGHT_HALF + 30
        };

        var oSprite = s_oSpriteLibrary.getSprite('but_play');
        _pStartPosPlay = {
            x: CANVAS_WIDTH / 2,
            y: CANVAS_HEIGHT - 380
        };
        _oButPlay = new CGfxButton(_pStartPosPlay.x, _pStartPosPlay.y, oSprite, s_oStage);
        _oButPlay.setScale(Math.min(1.05, _oButPlay.getButton().scaleX * 1.35));
        _oButPlay.addEventListener(ON_MOUSE_UP, this._onButPlayRelease, this);

        _oButPlay.pulseAnimation();
		
        // Styled menu action buttons
        function createMenuActionButton(label, y, width, height, fillTop, fillBottom, strokeColor, textColor, fontSize, onRelease) {
            var button = new createjs.Container();
            button.x = CANVAS_WIDTH / 2;
            button.y = y;
            button.cursor = "pointer";
            var shadow = new createjs.Shape();
            shadow.graphics.beginFill("rgba(0,0,0,0.24)").drawRoundRect(-width / 2 + 3, -height / 2 + 7, width, height, 24);
            button.addChild(shadow);
            var background = new createjs.Shape();
            background.graphics.setStrokeStyle(4).beginStroke(strokeColor)
                .beginLinearGradientFill([fillTop, fillBottom], [0, 1], 0, -height / 2, 0, height / 2)
                .drawRoundRect(-width / 2, -height / 2, width, height, 24);
            button.addChild(background);
            var highlight = new createjs.Shape();
            highlight.graphics.setStrokeStyle(2.7).beginStroke("rgba(255,255,255,0.28)")
                .moveTo(-width / 2 + 24, -height / 2 + 9).lineTo(width / 2 - 24, -height / 2 + 9);
            button.addChild(highlight);
            var text = new createjs.Text(label, "bold " + fontSize + "px Arial", textColor);
            text.textAlign = "center";
            text.textBaseline = "middle";
            text.y = -1;
            button.addChild(text);
            button.on("pressup", onRelease);
            button.on("mouseover", function() { button.scaleX = 1.035; button.scaleY = 1.035; });
            button.on("mouseout", function() { button.scaleX = 1; button.scaleY = 1; });
            s_oStage.addChild(button);
            return button;
        }

        _oButNoAds = createMenuActionButton("REMOVE ADS  •  LIFETIME", CANVAS_HEIGHT - 195, 340, 52,
            "#ffe27a", "#f59b24", "#fff0ad", "#56300c", 20, function() { gradle.buyNoAds(); });
        _oButRestore = createMenuActionButton("RESTORE PURCHASE", CANVAS_HEIGHT - 124, 300, 46,
            "#ffffff", "#dcecff", "#ffffff", "#24516f", 18, function() { gradle.restoreNoAds(); });
        _oButPrivacy = createMenuActionButton("PRIVACY POLICY", CANVAS_HEIGHT - 55, 344, 57,
            "rgba(12,72,110,0.88)", "rgba(7,48,82,0.92)", "rgba(255,255,255,0.72)", "#ffffff", 23,
            this._onButPrivacyRelease.bind(this));
		
		

        if (DISABLE_SOUND_MOBILE === false || s_bMobile === false) {
            var oSprite = s_oSpriteLibrary.getSprite('audio_icon');
            // Anchor the sound control to the top-right corner of the game canvas.
            var iAudioButtonSize = Math.min(104, oSprite.height, oSprite.width / 2);
            _pStartPosAudio = {
                x: CANVAS_WIDTH - (iAudioButtonSize / 2) - 24,
                y: (iAudioButtonSize / 2) + 24
            };
            _oAudioToggle = new CToggle(_pStartPosAudio.x, _pStartPosAudio.y, oSprite, s_bAudioActive, s_oStage);
            _oAudioToggle.setScale(Math.min(1, 104 / (oSprite.width / 2), 104 / oSprite.height));
            _oAudioToggle.addEventListener(ON_MOUSE_UP, this._onAudioToggle, this);
        }

        var oSpriteLogo = s_oSpriteLibrary.getSprite("logo_menu");
		
        _oLogo = createBitmap(oSpriteLogo);
        _oLogo.x = CANVAS_WIDTH_HALF;
        _oLogo.y = -oSpriteLogo.width * 0.5; 
		_oLogo.regX = oSpriteLogo.width * 0.5;
        _oLogo.regY = oSpriteLogo.height * 0.5;
        _oLogo.rotation = -15;
        // Fit the rotated logo inside the currently visible mobile viewport,
        // preserving a 50px logical margin on both sides.
        var fLogoScale = getResponsiveLogoScale(oSpriteLogo);
        _oLogo.scaleX = fLogoScale;
        _oLogo.scaleY = fLogoScale;
        s_oStage.addChild(_oLogo);


        var doc = window.document;
        var docEl = doc.documentElement;
        _fRequestFullScreen = docEl.requestFullscreen || docEl.mozRequestFullScreen || docEl.webkitRequestFullScreen || docEl.msRequestFullscreen;
        _fCancelFullScreen = doc.exitFullscreen || doc.mozCancelFullScreen || doc.webkitExitFullscreen || doc.msExitFullscreen;

        if (ENABLE_FULLSCREEN === false) {
            _fRequestFullScreen = false;
        }

        if (_fRequestFullScreen && inIframe() === false) {
            oSprite = s_oSpriteLibrary.getSprite("but_fullscreen")
            _pStartPosFullscreen = {
                x: CANVAS_WIDTH - (oSprite.width / 2) - 15,
                y: (oSprite.height / 2) + 15
            };
            _oButFullscreen = new CToggle(_pStartPosFullscreen.x, _pStartPosFullscreen.y, oSprite, s_bFullscreen, s_oStage);
            _oButFullscreen.setScale(Math.min(1, 72 / (oSprite.width / 2), 72 / oSprite.height));
            _oButFullscreen.addEventListener(ON_MOUSE_UP, this._onFullscreen, this);
        }



        _oContainerReset = new createjs.Container();
        s_oStage.addChild(_oContainerReset);

        _oFade = new createjs.Shape();
        _oFade.graphics.beginFill("black").drawRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);

        s_oStage.addChild(_oFade);

        createjs.Tween.get(_oLogo).wait(300).to({
            rotation: 0
        }, 1000, createjs.Ease.cubicOut);
        createjs.Tween.get(_oLogo).wait(300).to({
            y: CANVAS_HEIGHT_HALF - 96
        }, 1000, createjs.Ease.bounceOut);

        createjs.Tween.get(_oFade, {
            override: true
        }).to({
            alpha: 0
        }, 500, createjs.Ease.cubicOut).call(function() {
            _oFade.visible = false;
        });

        this.refreshButtonPos(s_iOffsetX, s_iOffsetY);
    };

    function getResponsiveLogoScale(sprite) {
        var visibleWidth = Math.max(200, CANVAS_WIDTH - (2 * Math.max(0, s_iOffsetX || 0)));
        var angle = Math.abs(_oLogo.rotation) * Math.PI / 180;
        var rotatedWidth = (Math.abs(sprite.width * Math.cos(angle)) + Math.abs(sprite.height * Math.sin(angle)));
        var availableWidth = Math.max(100, visibleWidth - 100);
        return Math.min(1.35, availableWidth / rotatedWidth, (CANVAS_HEIGHT * 0.38) / sprite.height);
    }

    this.refreshButtonPos = function(iNewX, iNewY) {
        if (_oLogo) {
            var logoSprite = s_oSpriteLibrary.getSprite("logo_menu");
            var logoScale = getResponsiveLogoScale(logoSprite);
            _oLogo.scaleX = logoScale;
            _oLogo.scaleY = logoScale;
            _oLogo.x = CANVAS_WIDTH_HALF;
        }

        if (DISABLE_SOUND_MOBILE === false || s_bMobile === false) {
            _oAudioToggle.setPosition(_pStartPosAudio.x - iNewX, iNewY + _pStartPosAudio.y);
        }

        if (_fRequestFullScreen && inIframe() === false) {
            _oButFullscreen.setPosition(_pStartPosFullscreen.x - iNewX, _pStartPosFullscreen.y + iNewY);
        }

        // Keep the purchase actions inside the visible canvas when a device crops
        // the top/bottom edges to fill a tall or wide display.
        var bottomInset = Math.max(0, iNewY || 0);
        if (_oButNoAds) _oButNoAds.y = CANVAS_HEIGHT - bottomInset - 195;
        if (_oButRestore) _oButRestore.y = CANVAS_HEIGHT - bottomInset - 124;
        if (_oButPrivacy) _oButPrivacy.y = CANVAS_HEIGHT - bottomInset - 55;
    };

    this.unload = function() {
        _oButPlay.unload();
        _oButPlay = null;
        if (_oButPrivacy) { s_oStage.removeChild(_oButPrivacy); _oButPrivacy = null; }
        if (_oButNoAds) { s_oStage.removeChild(_oButNoAds); _oButNoAds = null; }
        if (_oButRestore) { s_oStage.removeChild(_oButRestore); _oButRestore = null; }


        if (DISABLE_SOUND_MOBILE === false || s_bMobile === false) {
            _oAudioToggle.unload();
            _oAudioToggle = null;
        }

        if (_fRequestFullScreen && inIframe() === false) {
            _oButFullscreen.unload();
        }

        s_oStage.removeAllChildren();

        s_oMenu = null;
    };

    this._onAudioToggle = function() {
        Howler.mute(s_bAudioActive);
		gradle.mute = s_bAudioActive;
        s_bAudioActive = !s_bAudioActive;
    };

    this._onButInfoRelease = function() {
        //on logo click here
        console.log('btn_info');
    };

    this._onButPlayRelease = function() {
		gradle.event('btn_play');
        if (isIOS() && s_oSoundTrack === null) {
            s_oSoundTrack = playSound("soundtrack", 1, true);
        }

        this.fadeAnim();

    };
	
	this._onButLeaderRelease = function() {
		gradle.event('btn_profile');
	};

    this._onButPrivacyRelease = function() {
        gradle.event('btn_privacy');
    };

    this.resetFullscreenBut = function() {
        if (_fRequestFullScreen && inIframe() === false) {
            _oButFullscreen.setActive(s_bFullscreen);
        }
    };

    this._onFullscreen = function() {
        if (s_bFullscreen) {
            _fCancelFullScreen.call(window.document);
        } else {
            _fRequestFullScreen.call(window.document.documentElement);
        }

        sizeHandler();
    };

    this.fadeAnim = function() {
        if (_bTransitioning) {
            return;
        }
        _bTransitioning = true;

        var oParent = this;
        _oFade.visible = true;
        createjs.Tween.removeTweens(_oFade);
        _oFade.alpha = 0;

        // A restrained overlay avoids the harsh full-black flash between scenes.
        createjs.Tween.get(_oFade, {
            override: true
        }).to({
            alpha: 0.28
        }, 220, createjs.Ease.cubicOut).call(function() {
            oParent.unload();
            s_oMain.gotoGame();
        });
    };

    s_oMenu = this;

    this._init();
}

var s_oMenu = null;