package com.gabo.tbdemo.entities.cpu.thief;

import com.gabo.tbdemo.entities.cpu.EnemyUnit;
import com.gabo.tbdemo.utils.AnimatedSprite;

public class Thief extends EnemyUnit {
    static final String ATLAS = "atlases/skeleton.atlas";

    public Thief(float x, float y) {
        super(x, y);
        setName("Thief");

        animation = new AnimatedSprite(ATLAS);
        animation.setAnimation("idle");
    }

}
