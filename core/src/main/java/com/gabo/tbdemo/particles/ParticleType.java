package com.gabo.tbdemo.particles;

public enum ParticleType {
    HEAL("heal.p"),
    CRITIC("critic.p"),
    HIT("hit.p"),
    MISS("miss.p");

    private final String fileName;

    ParticleType(String file) {
        fileName = file;
    }

    public String getPath() {
        return ParticleActor.FOLDER + "/" + fileName;
    }
};
