package com.gabo.tbdemo.particles;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.scenes.scene2d.Actor;

public class ParticleActor extends Actor {
    public ParticleEffect effect;
    public static final String FOLDER = "particles";

    private boolean emitting = false;

    public ParticleActor(ParticleType type) {
        super();
        effect = new ParticleEffect();
        effect.load(Gdx.files.internal(type.getPath()), Gdx.files.internal(FOLDER));
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        if (emitting) {
            effect.update(delta);
            if (effect.isComplete()) {
                emitting = false;
                remove();
            }
        }
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        if (emitting) {
            effect.draw(batch);
        }
    }

    public ParticleActor emit(float x, float y) {
        effect.setPosition(x, y);
        effect.start();
        emitting = true;
        return this;
    }

}
