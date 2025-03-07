package com.gabo.tbdemo;

import com.badlogic.gdx.Game;
import com.gabo.tbdemo.screens.MainMenuScreen;

/**
 * {@link com.badlogic.gdx.ApplicationListener} implementation shared by all
 * platforms.
 */
public class Core extends Game {

    public static final int VWIDTH = 320;
    public static final int VHEIGHT = 180;
    public static final int CELL_WIDTH = 16;
    public static final int CELL_HEIGHT = 16;
    public static final boolean DEBUG = false;

    @Override
    public void create() {
        setScreen(new MainMenuScreen(this));
    }
}