function CPause() {
    var _oContainer;
    var _oFade;
    var _oContinueText;

    this._init = function() {
        _oContainer = new createjs.Container();
        _oContainer.alpha = 0;

        _oFade = new createjs.Shape();
        _oFade.graphics.beginFill("black").drawRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);
        _oFade.alpha = 0.5;
        _oContainer.addChild(_oFade);

        var oPauseText = new createjs.Text(TEXT_PAUSE, "50px " + FONT_GAME, TEXT_COLOR);
        oPauseText.x = CANVAS_WIDTH * 0.5;
        oPauseText.y = CANVAS_HEIGHT * 0.5 - 130;
        oPauseText.textAlign = "center";
        _oContainer.addChild(oPauseText);

        _oContinueText = new createjs.Text("TAP TO CONTINUE", "30px " + FONT_GAME, TEXT_COLOR);
        _oContinueText.x = CANVAS_WIDTH * 0.5;
        _oContinueText.y = CANVAS_HEIGHT * 0.5 + 70;
        _oContinueText.textAlign = "center";
        _oContinueText.cursor = "pointer";
        _oContinueText.on("click", this._onLeavePause, this);
        _oContainer.addChild(_oContinueText);

        s_oStage.addChild(_oContainer);
        createjs.Tween.get(_oContainer).to({ alpha: 1 }, 300, createjs.Ease.quartOut);
    };

    this.unload = function() {
        if (!_oContainer) return;
        createjs.Tween.removeTweens(_oContainer);
        if (_oContinueText) {
            _oContinueText.off("click", this._onLeavePause);
            _oContinueText = null;
        }
        s_oStage.removeChild(_oContainer);
        _oContainer = null;
        _oFade = null;
    };

    this._onLeavePause = function() {
        if (!_oContainer) return;
        var oContainer = _oContainer;
        createjs.Tween.get(oContainer).to({ alpha: 0 }, 300, createjs.Ease.quartIn).call(function() {
            if (s_oInterface) s_oInterface.unloadPause();
            if (s_oGame) s_oGame.unpause(true);
        });
    };

    this._init();
    return this;
}
