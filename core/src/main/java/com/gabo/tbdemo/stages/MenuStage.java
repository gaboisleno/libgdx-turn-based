package com.gabo.tbdemo.stages;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.VerticalGroup;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.screens.GameScreen;

public class MenuStage extends Stage {
    Skin skin;
    Core core;

    public MenuStage(Core core) {
        this.core = core;
        setViewport(new FitViewport(Core.VWIDTH * 2, Core.VHEIGHT * 2));
        getCamera().position.set(Core.VWIDTH, Core.VHEIGHT, 0);
        getCamera().update();

        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));
        buildMenu();
        addCredits();
    }

    private void buildMenu() {
        VerticalGroup group = new VerticalGroup();
        group.setFillParent(true);
        group.space(10);
        group.center();
        group.fill();

        Label title = new Label("Libgdx Turn Based", skin);
        title.setAlignment(Align.center);

        TextButton newgame = new TextButton("New Game", skin);
        TextButton exit = new TextButton("Exit", skin);

        group.addActor(title);
        group.addActor(newgame);
        group.addActor(exit);

        addActor(group);

        newgame.addListener(new ClickListener() {
            @Override
            public void clicked(com.badlogic.gdx.scenes.scene2d.InputEvent event, float x, float y) {
                core.setScreen(new GameScreen(core));
            }
        });

        exit.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                Gdx.app.exit();
            }
        });
    }

    public void addCredits() {
        Table table = new Table();
        table.setFillParent(true);
        table.bottom().padBottom(5);

        Label label = new Label("twitter @Gaboisleno - 2025", this.skin);
        table.add(label);

        addActor(table);
    }
}
