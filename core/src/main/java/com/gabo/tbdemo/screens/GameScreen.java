package com.gabo.tbdemo.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.ScreenUtils;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.stages.core.GameManager;
import com.gabo.tbdemo.stages.gui.GUI;
import com.gabo.tbdemo.stages.worlds.LevelManager;
import com.gabo.tbdemo.utils.DragCameraControl;

public class GameScreen implements Screen {

    Core core;
    Stage stage;
    GUI gui;
    LevelManager levelManager;
    DragCameraControl dragCameraControl;

    public GameScreen(Core core) {
        this.core = core;
    }

    @Override
    public void show() {
        GameManager.init();
        this.levelManager = new LevelManager();

        stage = levelManager.getCurrentLevel();
        gui = new GUI(this);
        dragCameraControl = new DragCameraControl(stage);

        InputMultiplexer inputMultiplexer = new InputMultiplexer();
        inputMultiplexer.addProcessor(gui);
        inputMultiplexer.addProcessor(stage);
        inputMultiplexer.addProcessor(dragCameraControl);
        Gdx.input.setInputProcessor(inputMultiplexer);

        GameManager.getInstance().setStage(stage);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0f, 0f, 0f, 1f);
        stage.act(delta);
        stage.draw();

        gui.act(delta);
        gui.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height);
        gui.getViewport().update(width, height, true);
    }

    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void hide() {

    }

    @Override
    public void dispose() {

    }

    public void goBackMenu() {
        core.setScreen(new MainMenuScreen(core));
    }

}
