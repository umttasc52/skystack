function CMain(gameConfig) {
    var is_update;
    var is_preloader_removed = false;
    var index_progress = 0;
    var total_progress = 0;
    var state = STATE_LOADING;
    var gameConfig;
    var preloader;
    var menu;
    var help;
    var game;
    var congratulations;
    this.initContainer = function() {
        
        var canvas = document.getElementById('canvas');
        s_oStage = new createjs.Stage(canvas);
        createjs.Touch.enable(s_oStage);
        s_oStage.preventSelection = false;
        var userAgent = navigator.userAgent || '';
        var isMobileUserAgent = /Android|webOS|iPhone|iPod|BlackBerry|IEMobile|Opera Mini|Mobile/i.test(userAgent);
        var isTouchIPad = /iPad/i.test(userAgent)
            || (navigator.platform === 'MacIntel' && navigator.maxTouchPoints > 1);
        var hasCoarsePointer = window.matchMedia
            ? window.matchMedia('(pointer: coarse)').matches
            : (navigator.maxTouchPoints || 0) > 0;
        s_bMobile = isMobileUserAgent || isTouchIPad || hasCoarsePointer;
        if (s_bMobile === false) {
            s_oStage.enableMouseOver(20);
            $('body').on('contextmenu', '#canvas', function(ev) {
                return false;
            });
        }
        s_iPrevTime = new Date().getTime();
        createjs.Ticker.addEventListener('tick', this._update);
        createjs.Ticker.setFPS(30);
        if (navigator.userAgent.match(/Windows Phone/i)) {
            DISABLE_SOUND_MOBILE = true;
        }
        s_oSpriteLibrary = new CSpriteLibrary();
        preloader = new CPreloader();
        is_update = true;
    };
    this.soundLoaded = function() {
        index_progress++;
        var current_progress = Math.floor(index_progress / total_progress * 100);
        preloader.refreshLoader(current_progress);
        if (index_progress === total_progress) {
            this._onRemovePreloader();
        }
    };
    this._initSounds = function() {
        var sound_list = new Array();
        sound_list.push({
            'path': './sounds/',
            'filename': 'cut',
            'loop': false,
            'volume': 1,
            'ingamename': 'cut'
        });
        sound_list.push({
            'path': './sounds/',
            'filename': 'click',
            'loop': false,
            'volume': 1,
            'ingamename': 'click'
        });
        sound_list.push({
            'path': './sounds/',
            'filename': 'game_over',
            'loop': false,
            'volume': 1,
            'ingamename': 'game_over'
        });
        sound_list.push({
            'path': './sounds/',
            'filename': 'perfect',
            'loop': false,
            'volume': 1,
            'ingamename': 'perfect'
        });
        sound_list.push({
            'path': './sounds/',
            'filename': 'soundtrack',
            'loop': true,
            'volume': 1,
            'ingamename': 'soundtrack'
        });
        total_progress += sound_list.length;
        s_aSounds = new Array();
        for (var soundIndex = 0; soundIndex < sound_list.length; soundIndex++) {
            s_aSounds[sound_list[soundIndex].ingamename] = new Howl({
                'src': [sound_list[soundIndex].path + sound_list[soundIndex].filename + '.mp3', sound_list[soundIndex].path + sound_list[soundIndex].filename + '.ogg'],
                'autoplay': false,
                'preload': true,
                'loop': sound_list[soundIndex].loop,
                'volume': sound_list[soundIndex].volume,
                'onload': function() { s_oMain.soundLoaded(); }
            });
        }
    };
    this._loadImages = function() {
        s_oSpriteLibrary.init(this._onImagesLoaded, this._onAllImagesLoaded, this);
        // UI and score assets are extracted from the two sprite atlases.
        s_oSpriteLibrary.addSprite('but_play');
        s_oSpriteLibrary.addSprite('but_exit');
        s_oSpriteLibrary.addSprite('but_restart_small');
        s_oSpriteLibrary.addSprite('but_yes');
        s_oSpriteLibrary.addSprite('but_home');
        s_oSpriteLibrary.addSprite('but_restart');
        s_oSpriteLibrary.addSprite('but_start');
        s_oSpriteLibrary.addSprite('but_no');
        s_oSpriteLibrary.addSprite('but_fullscreen');
        s_oSpriteLibrary.addSprite('msg_box');
        s_oSpriteLibrary.addSprite('audio_icon');
        s_oSpriteLibrary.addSprite('logo_menu');
        s_oSpriteLibrary.addSprite('bg_score');
        s_oSpriteLibrary.addSprite('bg_bestscore');
        // Large backgrounds remain standalone assets.
        s_oSpriteLibrary.addSprite('bg_menu', './images/bg_menu.webp');
        s_oSpriteLibrary.addSprite('bg_game', './images/bg_game.webp');
        total_progress += s_oSpriteLibrary.getNumSprites();
        s_oSpriteLibrary.loadSprites();
    };
    this._onImagesLoaded = function() {
        index_progress++;
        var progressPercent = Math.floor(index_progress / total_progress * 100);
        preloader.refreshLoader(progressPercent);
        if (index_progress === total_progress) {
            this._onRemovePreloader();
        }
    };
    this._onAllImagesLoaded = function() {};
    this.preloaderReady = function() {
        this._loadImages();
        if (DISABLE_SOUND_MOBILE === false || s_bMobile === false) {
            this._initSounds();
        }
        is_update = true;
    };
    this._onRemovePreloader = function() {
        if (is_preloader_removed) {
            return;
        }
        is_preloader_removed = true;
        preloader.unload();
        if (!isIOS()) {
            s_oSoundTrack = playSound('soundtrack', 1, true);
        }
        this.gotoMenu();

        // Reveal the WebView only after the menu has had a chance to render.
        // The native splash remains in place while images and sounds load.
        setTimeout(function() {
            if (typeof gradle !== 'undefined' && gradle.event_ext) {
                gradle.event_ext('game_ready');
            }
        }, 120);
    };
    this.gotoMenu = function() {
        menu = new CMenu();
        state = STATE_MENU;
    };
    this.gotoGame = function() {
        game = new CGame(gameConfig);
        state = STATE_GAME;
    };
    this.gotoHelp = function() {
        help = new CHelpPanel(0, 0, s_oSpriteLibrary.getSprite("msg_box"));
        state = STATE_HELP;
    };
    this.gotoCongratulations = function(score, unusedOptions) {
        congratulations = new CWinPanel(s_oSpriteLibrary.getSprite("msg_box"), true);
        congratulations.show(score);
        state = STATE_MENU;
    };
    this.stopUpdate = function() {
        is_update = false;
        createjs.Ticker.paused = true;
        $('#block_game').css('display', 'block');
        if (DISABLE_SOUND_MOBILE === false || s_bMobile === false) {
            Howler.mute(true);
        }
    };
    this.startUpdate = function() {
        s_iPrevTime = new Date()['getTime']();
        is_update = true;
        createjs.Ticker.paused = false;
        $('#block_game').css('display', 'none');
        if (DISABLE_SOUND_MOBILE === false || s_bMobile === false) {
            if (s_bAudioActive) {
                Howler.mute(false);
            }
        }
    };
    this._update = function(tickEvent) {
        if (is_update === false || document.hidden) {
            return;
        }
        var currentTime = new Date().getTime();
        s_iTimeElaps = currentTime - s_iPrevTime;
        s_iCntTime += s_iTimeElaps;
        s_iCntFps++;
        s_iPrevTime = currentTime;
        if (s_iCntTime >= 1000) {
            s_iCurFps = s_iCntFps;
            s_iCntTime -= 1000;
            s_iCntFps = 0;
        }
        if (state === STATE_GAME) {
            game.update();
        }
        s_oStage.update(tickEvent);
    };
    s_oMain = this;
    gameConfig = gameConfig;
    ENABLE_CHECK_ORIENTATION = gameConfig.check_orientation;
    ENABLE_FULLSCREEN = gameConfig.fullscreen;
    this.initContainer();
}
var s_bMobile;
var s_bAudioActive = true;
var s_bFullscreen = false;
var s_iCntTime = 0;
var s_iTimeElaps = 0;
var s_iPrevTime = 0;
var s_iCntFps = 0;
var s_iCurFps = 0;
var s_oAdsLevel = 1;
var s_iBestScore;
var s_oDrawLayer;
var s_oStage;
var s_oMain;
var s_oSpriteLibrary;
var s_oSoundTrack = null;
var s_aSounds;