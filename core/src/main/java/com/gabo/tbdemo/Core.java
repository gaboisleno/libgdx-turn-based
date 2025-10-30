package com.gabo.tbdemo;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Cursor;
import com.badlogic.gdx.graphics.Pixmap;
import com.gabo.tbdemo.assets.Assets;
import com.gabo.tbdemo.screens.MainMenuScreen;

/**
 * {@link com.badlogic.gdx.ApplicationListener} implementation shared by all
 * platforms.
 * 
 * @author gabriel isleño isleno.gabriel@gmail.com
 * @date 2025 july 19
 */
public class Core extends Game {

    public static final int VWIDTH = 320;
    public static final int VHEIGHT = 180;
    public static final int CELL_WIDTH = 16;
    public static final int CELL_HEIGHT = 16;
    public static final boolean DEBUG = false;

    public static Assets assets;

    @Override
    public void create() {
        assets = new Assets();
        assets.loadAllImages();
        assets.finishLoading();

        setCustomPointer();
        setScreen(new MainMenuScreen(this));
    }

    private void setCustomPointer() {
        Pixmap pixmap = new Pixmap(Gdx.files.internal("hud/pointer.png"));
        Cursor cursor = Gdx.graphics.newCursor(pixmap, 0, 0);
        Gdx.graphics.setCursor(cursor);
    }

    @Override
    public void dispose() {
        super.dispose();
        assets.dispose();
    }
}