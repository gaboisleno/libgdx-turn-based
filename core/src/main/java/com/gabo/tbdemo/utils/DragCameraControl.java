package com.gabo.tbdemo.utils;

import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Camera;

public class DragCameraControl extends InputAdapter {
    private boolean dragging;
    private float lastX, lastY;
    private Camera camera;

    public DragCameraControl(Camera camera) {
        this.camera = camera;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        lastX = screenX;
        lastY = screenY;
        dragging = true;
        return true;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        if (dragging) {
            float deltaX = screenX - lastX;
            float deltaY = screenY - lastY;
            camera.position.add(-deltaX * .5f, deltaY * .5f, 0);
            camera.update();
            lastX = screenX;
            lastY = screenY;
        }
        return true;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        dragging = false;
        return true;
    }
}
