package com.gabo.tbdemo.entities.units.foes;

import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.assets.Atlases;
import com.gabo.tbdemo.utils.AnimatedSprite;

public class Slime extends EnemyUnit {

    public Slime(float x, float y) {
        super(x, y);
        setName("Slime");
        animation = new AnimatedSprite(Core.assets.get(Atlases.slime));
        animation.setAnimation("idle");
    }
}
