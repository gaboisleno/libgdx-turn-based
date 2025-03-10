package com.gabo.tbdemo.stages.gui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.utils.GameManager;
import com.gabo.tbdemo.utils.GameManager.GameState;

public class GUI extends Stage {
    Skin skin;

    public GUI() {
        setViewport(new FitViewport(Core.VWIDTH * 2, Core.VHEIGHT * 2));
        getCamera().position.set(Core.VWIDTH, Core.VHEIGHT, 0);
        getCamera().update();
        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));
        addTable();
    }

    @Override
    public void act(float delta) {
        super.act(delta);
    }

    @Override
    public void draw() {
        /*
         * if (GameManager.getInstance().gameState == GameState.SELECTING_CARD) {
         * super.draw();
         * }
         */
    }

    private void addTable() {
        Table table = new Table();
        table.setFillParent(true);
        table.bottom();

        Table menu = new Table();
        menu.setVisible(false);
        menu.setFillParent(true);
        menu.left();

        // addMovementCard(table, menu);
        // addMovementCard(table, menu);

        addActor(table);
        addActor(menu);
    }

    private void addMovementCard(Table table, Table menu) {
        TextButton cardButton = new TextButton("Card Move", skin);
        table.add(cardButton).pad(10).width(64);

        cardButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                menu.setVisible(!menu.isVisible());

                if (menu.isVisible()) {
                    menu.clear();

                    // Card options
                    TextButton move = new TextButton("Move", skin);
                    TextButton discard = new TextButton("Discard", skin);

                    // Add card options to menu
                    menu.add(move).pad(10).width(64).row();
                    menu.add(discard).pad(10).width(64).row();

                    // Listener for move button
                    move.addListener(new ClickListener() {
                        @Override
                        public void clicked(InputEvent event, float x, float y) {
                            GameManager.getInstance().setGameState(GameState.PLAYER_TURN);
                            menu.setVisible(false);
                        }
                    });

                    // Listener for discard button
                    discard.addListener(new ClickListener() {
                        @Override
                        public void clicked(InputEvent event, float x, float y) {
                            menu.setVisible(false);
                        }
                    });
                }
            }
        });
    }
}
