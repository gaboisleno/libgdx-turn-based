package com.gabo.tbdemo.assets;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.utils.Disposable;

public class Assets implements Disposable {
    private final AssetManager manager;

    public Assets() {
        manager = new AssetManager();
    }

    public void loadAllImages() {
        for (Atlases img : Atlases.values()) {
            manager.load(img.getPath(), TextureAtlas.class);
        }
    }

    public void finishLoading() {
        manager.finishLoading();
    }

    public boolean update() {
        return manager.update();
    }

    public float getProgress() {
        return manager.getProgress();
    }

    public TextureAtlas get(Atlases img) {
        return manager.get(img.getPath(), TextureAtlas.class);
    }

    @Override
    public void dispose() {
        manager.dispose();
    }
}
