package com.gabo.tbdemo.entities.units.foes;

import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.assets.Atlases;
import com.gabo.tbdemo.utils.AnimatedSprite;

public class Thief extends EnemyUnit {

    public Thief(float x, float y) {
        super(x, y);
        setName("Thief");

        animation = new AnimatedSprite(Core.assets.get(Atlases.skeleton));
        animation.setAnimation("idle");
    }

}
