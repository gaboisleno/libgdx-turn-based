package com.gabo.tbdemo.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.scenes.scene2d.Event;
import com.badlogic.gdx.scenes.scene2d.EventListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.ScreenUtils;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.stages.core.GameManager;
import com.gabo.tbdemo.stages.gui.GuiStage;
import com.gabo.tbdemo.stages.gui.GuiService;
import com.gabo.tbdemo.stages.worlds.LevelStage;
import com.gabo.tbdemo.stages.worlds.LevelManager;
import com.gabo.tbdemo.stages.worlds.events.LevelCompleteEvent;
import com.gabo.tbdemo.utils.DragCameraControl;

public class GameScreen implements Screen {

    Core core;

    Stage stage;
    GuiStage gui;

    LevelManager levelManager;
    DragCameraControl dragCameraControl;

    public GameScreen(Core core) {
        this.core = core;
        GameManager.init();
    }

    @Override
    public void show() {
        levelManager = new LevelManager();
        gui = new GuiStage(this);

        GuiService.getInstance().setGui(gui);

        setStage(levelManager.getCurrentLevel());
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0f, 0f, 0f, 1f);
        if (!GuiService.getInstance().isMessageShowing) {
            stage.act(delta);
        }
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

    public void setStage(Stage newStage) {
        if (this.stage != null) {
            this.stage.dispose();
        }
        this.stage = newStage;
        stage.getViewport().update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), false);

        GameManager.getInstance().setStage(stage);
        dragCameraControl = new DragCameraControl(stage);

        InputMultiplexer inputMultiplexer = new InputMultiplexer();
        inputMultiplexer.addProcessor(gui);
        inputMultiplexer.addProcessor(stage);
        inputMultiplexer.addProcessor(dragCameraControl);

        Gdx.input.setInputProcessor(inputMultiplexer);

        stage.addListener(new EventListener() {
            @Override
            public boolean handle(Event event) {
                if (event instanceof LevelCompleteEvent) {
                    nextLevel();
                    return true;
                }
                return false;
            }
        });

        LevelStage level = (LevelStage) stage;
        level.welcomeMessage();
    }

    public void nextLevel() {
        this.levelManager.nextLevel();
        LevelStage level = levelManager.getCurrentLevel();
        setStage(level);
    }

}
