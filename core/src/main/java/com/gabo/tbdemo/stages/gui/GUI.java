package com.gabo.tbdemo.stages.gui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Dialog;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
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

    Table options;
    Table cancel;

    ShapeRenderer shapeRenderer;

    public GUI(GameScreen gameScreen) {
        this.gameScreen = gameScreen;
        setViewport(new FitViewport(Core.VWIDTH * 2, Core.VHEIGHT * 2));
        getCamera().position.set(Core.VWIDTH, Core.VHEIGHT, 0);
        getCamera().update();
        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));

        shapeRenderer = new ShapeRenderer();
        gameManager = GameManager.getInstance();
        gameManager.addPhaseListener(this);
        gameManager.addUnitListener(this);

        addBanner();
        addMenu();
        addSettings();
        addCancel();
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
        if (gameManager != null) {
            options.setVisible(!gameManager.hasPendingAction());
            cancel.setVisible(gameManager.hasPendingAction());
        }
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
    private void addMenu() {
        options = new Table();
        options.setFillParent(true);
        options.center().bottom().pad(20);

        addActor(options);
    }

    /*
     * Clear and update the menu with the actions that the unit can do
     */
    public void updateMenu(Unit unit) {
        TextButton btn;
        options.clear();

        if (unit == null)
            return;

        if (unit instanceof EnemyUnit)
            return;

        for (Action action : ((PlayerUnit) unit).actions) {

            btn = new TextButton(action.getName(), skin);

            options.add(btn)
                    .width(64)
                    .height(32)
                    .pad(5);

            btn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    super.clicked(event, x, y);
                    if (action.start() && action.requiresTarget()) {
                        gameManager.setPendingAction(action);
                    }
                }
            });

            if (!action.isEnabled()) {
                btn.setDisabled(true);
                btn.clearListeners();
            }
        }

    }

    @Override
    public void onUnitChange(Unit unit) {
        updateMenu(unit);
    }

    public void showCompleted() {
        Label label = new Label("Demo level", skin);
        label.setWrap(true);
        label.setAlignment(Align.center); // opcional: centrar el texto

        Label labeltwo = new Label("Click to close.", skin);
        labeltwo.setWrap(true);
        labeltwo.setAlignment(Align.center); // opcional: centrar el texto

        Dialog dialog = new Dialog("Important", skin);

        // Asegurarte de que el label se expanda y se ajuste correctamente
        dialog.getContentTable().add(label).width(350).pad(20).expand().fill().row();
        dialog.getContentTable().add(labeltwo).width(350).pad(20).expand().fill().row();
        // Omití setSize y dejá que pack calcule el tamaño real
        dialog.pack();

        // Mostrar el diálogo centrado en el Stage
        dialog.show(this);
        dialog.addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                dialog.remove();
                return true;
            }
        });
    }

    public void addCancel() {
        cancel = new Table();
        cancel.setFillParent(true);
        cancel.left().bottom().pad(20);

        TextButton btn = new TextButton("Cancel", this.skin);
        cancel.add(btn).width(64).height(32).row();

        addActor(cancel);
        btn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (gameManager.getPendingAction() != null) {
                    ((BaseAction) gameManager.getPendingAction()).cancel();
                }
            }
        });
    }

}
