package com.gabo.tbdemo.utils;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Animation.PlayMode;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureAtlas.AtlasRegion;
import com.badlogic.gdx.utils.Array;

public class AnimatedSprite {
    public Sprite sprite;

    private TextureAtlas atlas;
    private Animation<AtlasRegion> animation;
    private AtlasRegion frame;
    private float stateTime;
    private boolean flipH;
    private String currentAnimation;

    public AnimatedSprite(String atlasUrl) {
        atlas = new TextureAtlas(atlasUrl);
        currentAnimation = "";
        stateTime = 0f;
    }

    public void update(float delta, float x, float y) {
        if (animation == null || currentAnimation.isEmpty()) {
            return;
        }

        if (animation.getPlayMode() == PlayMode.NORMAL) {
            if (animation.isAnimationFinished(delta)) {
                setAnimation("idle", false);
            }
        }

        stateTime += delta;
        frame = animation.getKeyFrame(stateTime);
        sprite.setRegion(frame);

        if (flipH != sprite.isFlipX()) {
            sprite.flip(flipH, false);
        }

        sprite.setPosition(x, y);
    }

    public void draw(Batch batch) {
        sprite.draw(batch);
    }

    public void setAnimation(String animationName, boolean flipH) {
        this.flipH = flipH;
        stateTime = 0f;

        if (animationName.equals(currentAnimation)) {
            return;
        }

        currentAnimation = animationName;

        Array<AtlasRegion> frames = atlas.findRegions(animationName);
        if (frames.size == 0) {
            return;
        }

        animation = new Animation<>(0.1f, frames, Animation.PlayMode.LOOP);

        if (sprite == null) {
            sprite = new Sprite(frames.first());
        } else {
            sprite.setRegion(frames.first());
        }
    }

    public void setPlayMode(Animation.PlayMode playMode) {
        if (animation != null) {
            animation.setPlayMode(playMode);
        }
    }

    public void setFrameSpeed(float speed) {
        if (animation != null) {
            animation.setFrameDuration(speed);
        }
    }

}
