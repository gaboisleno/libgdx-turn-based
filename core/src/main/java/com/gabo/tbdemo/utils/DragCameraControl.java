package com.gabo.tbdemo.utils;

import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.gabo.tbdemo.stages.worlds.TestStage;

public class DragCameraControl extends InputAdapter {
    private boolean dragging;
    private float lastX, lastY;
    private Camera camera;
    private float worldWidth;
    private float worldHeight;

    public DragCameraControl(Stage stage) {
        this.camera = stage.getCamera();
        worldWidth = ((TestStage) stage).mapBuilder.getMapWidth();
        worldHeight = ((TestStage) stage).mapBuilder.getMapHeight();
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
            lastX = screenX;
            lastY = screenY;
            clampCamera();
            camera.update();
        }
        return true;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        dragging = false;
        return true;
    }

    private void clampCamera() {
        float halfW = camera.viewportWidth / 2f;
        float halfH = camera.viewportHeight / 2f;

        camera.position.x = MathUtils.clamp(camera.position.x, halfW, worldWidth - halfW);
        camera.position.y = MathUtils.clamp(camera.position.y, halfH, worldHeight - halfH);
    }
}
