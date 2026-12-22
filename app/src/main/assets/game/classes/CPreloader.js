function CPreloader() {
    // The native Android splash screen is the only loading screen.
    // Keep this compatibility object because CMain reports progress through it.
    this._init = function() {
        setTimeout(function() {
            if (s_oMain) {
                s_oMain.preloaderReady();
            }
        }, 0);
    };

    this.unload = function() {};

    this.hide = function() {
        if (s_oMain) {
            s_oMain.gotoMenu();
        }
    };

    this.refreshLoader = function() {};
    this._init();
}
