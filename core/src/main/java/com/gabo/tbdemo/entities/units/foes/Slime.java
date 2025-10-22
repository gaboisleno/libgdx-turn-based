package com.gabo.tbdemo.entities.units.foes;

import com.gabo.tbdemo.utils.AnimatedSprite;

public class Slime extends EnemyUnit {
    static final String ATLAS = "atlases/slime.atlas";

    public Slime(float x, float y) {
        super(x, y);
        setName("Slime");
        animation = new AnimatedSprite(ATLAS);
        animation.setAnimation("idle");
    }
}
