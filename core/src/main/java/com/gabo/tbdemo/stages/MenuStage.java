package com.gabo.tbdemo.stages;

import com.badlogic.gdx.Gdx;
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

        skin = new Skin(Gdx.files.internal("skin/uiskin.json"));
        buildMenu();
        addCredits();
    }

    private void buildMenu() {
        VerticalGroup group = new VerticalGroup();
        group.setFillParent(true);
        group.space(50);
        group.center();
        group.fill();

        Label title = new Label("War Emblem: Prototype", skin);
        title.setAlignment(Align.center);

        TextButton newgame = new TextButton("Start", skin);

        group.addActor(title);
        group.addActor(newgame);

        addActor(group);

        newgame.addListener(new ClickListener() {
            @Override
            public void clicked(com.badlogic.gdx.scenes.scene2d.InputEvent event, float x, float y) {
                core.setScreen(new GameScreen(core));
            }
        });
    }

    public void addCredits() {
        Table table = new Table();
        table.setFillParent(true);
        table.bottom().padBottom(5);

        Label label = new Label("@Gaboisleno - 2025", this.skin);
        table.add(label);

        addActor(table);
    }
}
