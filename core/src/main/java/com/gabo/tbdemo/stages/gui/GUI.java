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
import com.gabo.tbdemo.entities.Unit;
import com.gabo.tbdemo.interfaces.PhaseListener;
import com.gabo.tbdemo.interfaces.UnitListener;
import com.gabo.tbdemo.stages.core.GameManager;

public class GUI extends Stage implements PhaseListener, UnitListener {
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
        gameManager.addUnitListener(this);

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
        options = new Table();
        options.setFillParent(true);
        options.left().bottom().pad(20);

        addActor(options);
    }

    public void updateMenu(Unit unit) {
        TextButton btn;
        options.clear();

        if (unit == null)
            return;

        btn = new TextButton("Aim", skin);
        options.add(btn).width(64).row();
        btn.addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (gameManager != null && unit != null) {
                    unit.aim();
                }
                return true;
            }
        });
        btn = new TextButton("Move", skin);
        options.add(btn).width(64).row();
        btn.addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (gameManager != null && unit != null) {
                    unit.move();
                }
                return true;
            }
        });

        if (unit.alreadyMoved) {
            btn.clearListeners();
            btn.setDisabled(true);
        }

        btn = new TextButton("End Turn", skin);
        options.add(btn).width(64).row();
        btn.addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (gameManager != null && unit != null) {
                    unit.endTurn();
                }
                return true;
            }
        });
    }

    @Override
    public void onUnitChange(Unit unit) {
        updateMenu(unit);
    }

}
