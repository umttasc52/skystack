function CHelpPanel(iXPos, iYPos, oSprite) {
    var _oGroup;
    var _oPage1Container;
    var _bClick = false;

    this._init = function() {
        _oGroup = new createjs.Container();
        _oGroup.alpha = 0;
        var oFade = new createjs.Shape();
        oFade.graphics.beginFill("rgba(0,0,0,0.78)").drawRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);
        _oGroup.addChild(oFade);

        _oPage1Container = new createjs.Container();
        var oTitle = new createjs.Text(TEXT_CONTROLS, "42px " + FONT_GAME, TEXT_COLOR);
        oTitle.textAlign = "center";
        oTitle.x = CANVAS_WIDTH_HALF;
        oTitle.y = CANVAS_HEIGHT * 0.32;
        _oPage1Container.addChild(oTitle);

        var oInstructions = new createjs.Text(
            "Tap the screen to place each moving stack.\n\nAlign it with the stack below.\n\nEach successful placement earns one point.",
            "27px " + FONT_GAME,
            TEXT_COLOR
        );
        oInstructions.textAlign = "center";
        oInstructions.textBaseline = "middle";
        oInstructions.lineWidth = CANVAS_WIDTH * 0.78;
        oInstructions.lineHeight = 48;
        oInstructions.x = CANVAS_WIDTH_HALF;
        oInstructions.y = CANVAS_HEIGHT * 0.5;
        _oPage1Container.addChild(oInstructions);

        var oClose = new createjs.Text("CONTINUE", "30px " + FONT_GAME, TEXT_COLOR);
        oClose.textAlign = "center";
        oClose.x = CANVAS_WIDTH_HALF;
        oClose.y = CANVAS_HEIGHT * 0.72;
        oClose.cursor = "pointer";
        oClose.on("click", this._onExitHelp, this);
        _oPage1Container.addChild(oClose);

        _oGroup.addChild(_oPage1Container);
        s_oStage.addChild(_oGroup);
        createjs.Tween.get(_oGroup).to({ alpha: 1 }, 250, createjs.Ease.cubicOut);
    };

    this.unload = function() {
        if (!_oGroup) return;
        createjs.Tween.removeTweens(_oGroup);
        s_oStage.removeChild(_oGroup);
        _oGroup = null;
        _oPage1Container = null;
        if (s_oHelpPanel === this) s_oHelpPanel = null;
    };

    this._onExitHelp = function() {
        if (_bClick || !_oGroup) return;
        _bClick = true;
        var oGroup = _oGroup;
        var oParent = this;
        createjs.Tween.get(oGroup).to({ alpha: 0 }, 250, createjs.Ease.cubicOut).call(function() {
            oParent.unload();
        });
    };

    s_oHelpPanel = this;
    this._init();
    return this;
}

var s_oHelpPanel = null;
