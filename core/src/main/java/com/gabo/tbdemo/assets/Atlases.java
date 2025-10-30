package com.gabo.tbdemo.assets;

public enum Atlases {
    archer, knight, wizard, slime, skeleton;

    public String getPath() {
        return "atlases/" + name() + ".atlas";
    }
}
