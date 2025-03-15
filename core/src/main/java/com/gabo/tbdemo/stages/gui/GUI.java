package com.gabo.tbdemo.stages.gui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.interfaces.PhaseListener;
import com.gabo.tbdemo.stages.core.GameManager;

public class GUI extends Stage implements PhaseListener {
    Skin skin;
    GameManager gameManager;

    Table banner;
    Label textBanner;

    Table options;

    public GUI() {
        setViewport(new FitViewport(Core.VWIDTH * 2, Core.VHEIGHT * 2));
        getCamera().position.set(Core.VWIDTH, Core.VHEIGHT, 0);
        getCamera().update();
        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));

        gameManager = GameManager.getInstance();
        gameManager.addPhaseListener(this);

        addBanner();
        addMenu();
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
    public void onPhaseChange(String phase) {
        textBanner.setText(phase);
        banner.addAction(Actions.sequence(
                Actions.fadeIn(0.5f),
                Actions.delay(1.f),
                Actions.fadeOut(0.5f)));
    }

    private void addBanner() {
        banner = new Table();
        banner.setFillParent(true);
        banner.center();

        textBanner = new Label("Game Start", skin);
        banner.add(textBanner).expandX().pad(10);

        addActor(banner);
        banner.addAction(Actions.sequence(
                Actions.fadeIn(0.5f),
                Actions.delay(1.f),
                Actions.fadeOut(0.5f)));

    }

    private void addMenu() {
        Table options = new Table();
        options.setFillParent(true);
        options.left().bottom().pad(20);

        TextButton end = new TextButton("End Turn", skin);
        options.add(end).width(64).row();

        end.addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (gameManager != null && gameManager.currentUnit != null) {
                    gameManager.currentUnit.endTurn();
                }
                return true;
            }
        });

        addActor(options);
    }
    /*
     * private void addTable() {
     * Table table = new Table();
     * table.setFillParent(true);
     * table.bottom();
     * 
     * Table menu = new Table();
     * // menu.setVisible(false);
     * menu.setFillParent(true);
     * menu.left();
     * 
     * addMovementCard(table, menu);
     * addMovementCard(table, menu);
     * 
     * addActor(table);
     * addActor(menu);
     * }
     * 
     * private void addMovementCard(Table table, Table menu) {
     * TextButton cardButton = new TextButton("Card Move", skin);
     * table.add(cardButton).pad(10).width(64);
     * 
     * cardButton.addListener(new ClickListener() {
     * 
     * @Override
     * public void clicked(InputEvent event, float x, float y) {
     * menu.setVisible(!menu.isVisible());
     * 
     * if (menu.isVisible()) {
     * menu.clear();
     * 
     * // Card options
     * TextButton move = new TextButton("Move", skin);
     * TextButton discard = new TextButton("Discard", skin);
     * 
     * // Add card options to menu
     * menu.add(move).pad(10).width(64).row();
     * menu.add(discard).pad(10).width(64).row();
     * 
     * // Listener for move button
     * move.addListener(new ClickListener() {
     * 
     * @Override
     * public void clicked(InputEvent event, float x, float y) {
     * GameManager.getInstance().setGameState(GameState.PLAYER_TURN);
     * menu.setVisible(false);
     * }
     * });
     * 
     * // Listener for discard button
     * discard.addListener(new ClickListener() {
     * 
     * @Override
     * public void clicked(InputEvent event, float x, float y) {
     * menu.setVisible(false);
     * }
     * });
     * }
     * }
     * });
     * }
     */

}
