package com.gabo.tbdemo.stages.gui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.Window;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.entities.Unit;
import com.gabo.tbdemo.entities.actions.Action;
import com.gabo.tbdemo.entities.actions.BaseAction;
import com.gabo.tbdemo.entities.cpu.EnemyUnit;
import com.gabo.tbdemo.entities.player.PlayerUnit;
import com.gabo.tbdemo.interfaces.PhaseListener;
import com.gabo.tbdemo.interfaces.UnitListener;
import com.gabo.tbdemo.screens.GameScreen;
import com.gabo.tbdemo.stages.core.GameManager;

public class GUI extends Stage implements PhaseListener, UnitListener {
    Skin skin;
    GameManager gameManager;
    GameScreen gameScreen;

    Table banner;
    Label textBanner;

    Window options;

    ShapeRenderer shapeRenderer;

    public GUI(GameScreen gameScreen) {
        this.gameScreen = gameScreen;
        setViewport(new FitViewport(Core.VWIDTH * 2, Core.VHEIGHT * 2));
        getCamera().position.set(Core.VWIDTH, Core.VHEIGHT, 0);
        getCamera().update();
        skin = new Skin(Gdx.files.internal("skin/uiskin.json"));

        shapeRenderer = new ShapeRenderer();
        gameManager = GameManager.getInstance();
        gameManager.addPhaseListener(this);
        gameManager.addUnitListener(this);

        addBanner();
        addActionsWindow();
        addSettings();

        addWindowExample();
    }

    @Override
    public boolean keyDown(int keyCode) {
        if (keyCode == Keys.TAB) {
            gameManager.focusNextUnit();
            return true;
        }
        return super.keyDown(keyCode);
    }

    @Override
    public void act(float delta) {
        super.act(delta);
    }

    @Override
    public void draw() {
        super.draw();
    }

    @Override
    /*
     * Show the current phase
     */
    public void onPhaseChange(String phase) {
        textBanner.setText(phase);
        banner.addAction(Actions.sequence(
                Actions.fadeIn(0.5f),
                Actions.delay(1.f),
                Actions.fadeOut(0.5f)));
    }

    /*
     * Add the menu options to return to the main menu
     */
    private void addSettings() {
        Table settings = new Table();
        settings.setFillParent(true);
        settings.left().top().pad(20);
        TextButton btn = new TextButton("Exit", this.skin);
        settings.add(btn).width(64);
        addActor(settings);
        btn.addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                gameScreen.goBackMenu();
                return true;
            }
        });
    }

    /*
     * Show the actual game turn with a fade in and out animation
     */
    private void addBanner() {
        banner = new Table();
        banner.setFillParent(true);
        banner.top().pad(10);

        textBanner = new Label("Game Start", skin);
        banner.add(textBanner).expandX().pad(10);

        addActor(banner);
        banner.addAction(Actions.sequence(
                Actions.fadeIn(0.5f),
                Actions.delay(2.f),
                Actions.fadeOut(0.5f)));

    }

    /*
     * Add the menu to the bottom of the screen, where the player can select the
     * actions that the unit can do
     */
    private void addActionsWindow() {
        options = new Window("", skin);
        options.defaults().center();

        float x = Gdx.graphics.getWidth();
        float y = Gdx.graphics.getHeight() / 2;
        options.setPosition(x, y);
        options.setVisible(false);
        addActor(options);
    }

    /*
     * Clear and update the menu with the actions that the unit can do
     */
    public void updateMenu(Unit unit) {

        TextButton btn;
        int btnHeight = 24;
        int btnWidth = 128;
        options.clear();

        if (unit == null || unit instanceof EnemyUnit) {
            options.setVisible(false);
            return;
        }

        options.setVisible(true);

        for (Action action : ((PlayerUnit) unit).actions) {
            btn = new TextButton(action.getName(), skin);
            options.add(btn).width(btnWidth).height(btnHeight).row();
            btn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    super.clicked(event, x, y);
                    if (action.start() && action.requiresTarget()) {
                        gameManager.setPendingAction(action);
                        options.clear();

                        TextButton cancelBtn = new TextButton("Cancel", skin);
                        options.add(cancelBtn).width(btnWidth).height(btnHeight).row();
                        cancelBtn.addListener(new ClickListener() {
                            @Override
                            public void clicked(InputEvent event, float x, float y) {
                                super.clicked(event, x, y);
                                if (gameManager.getPendingAction() != null) {
                                    ((BaseAction) gameManager.getPendingAction()).cancel();
                                    updateMenu(unit);
                                }
                            }
                        });
                        options.pack();
                    }
                }
            });

            if (!action.isEnabled()) {
                btn.setDisabled(true);
                btn.clearListeners();
            }
        }
        options.pack();
        animateWindow(options);
    }

    public void animateWindow(Window options) {
        float fromX = this.getViewport().getWorldWidth() - options.getWidth();
        float fromY = this.getViewport().getWorldHeight() / 2;

        options.getColor().a = 0f;
        options.setPosition(fromX, fromY);

        options.addAction(Actions.parallel(
                Actions.moveTo(fromX - 20, fromY, 0.25f),
                Actions.fadeIn(0.25f)));
    }

    @Override
    public void onUnitChange(Unit unit) {
        updateMenu(unit);
    }

    public void addWindowExample() {
        int margin = 40;
        Window window = new Window("", this.skin);
        window.setSize(this.getViewport().getWorldWidth() - margin, this.getViewport().getWorldHeight() / 3);
        window.setPosition(margin / 2, margin / 2);
        window.setMovable(false);

        Label text = new Label(
                "* Click the blue units to select them and issue commands.\n* Green cells indicate valid movement areas.\n* You can also drag the camera to move around the map.\n\n-Click to close this dialog-",
                this.skin);
        text.setWrap(true);
        text.setAlignment(Align.topLeft);

        window.add(text).expand().fill().pad(20);
        addActor(window);

        window.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                window.remove();
            }
        });
    }
}
