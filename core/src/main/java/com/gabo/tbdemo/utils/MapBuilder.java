package com.gabo.tbdemo.utils;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.gabo.tbdemo.entities.hero.Hero;
import com.gabo.tbdemo.entities.slot.Slot;

public class MapBuilder {

    private static final String HERO = "hero";
    private static final String WALLS = "walls";
    private static final String SLOTS = "slots";

    Stage stage;
    TmxMapLoader mapLoader;
    TiledMap map;

    public MapBuilder(String mapUrl, Stage stage) {
        this.stage = stage;
        mapLoader = new TmxMapLoader();
        map = mapLoader.load(mapUrl);
        addObjectsToStage();
    }

    private void addObjectsToStage() {
        MapLayer layer;

        //
        layer = getLayer(SLOTS);
        Group slots = new Group();
        slots.setName(SLOTS);
        layer.getObjects().forEach(object -> {
            float x = object.getProperties().get("x", Float.class);
            float y = object.getProperties().get("y", Float.class);
            Slot slot = new Slot(x, y);
            slots.addActor(slot);
        });
        stage.addActor(slots);

        //
        layer = getLayer(HERO);
        layer.getObjects().forEach(object -> {
            float x = object.getProperties().get("x", Float.class);
            float y = object.getProperties().get("y", Float.class);
            Hero hero = new Hero(x, y);
            stage.addActor(hero);
        });
    }

    public MapLayer getLayer(String layerName) {
        return map.getLayers().get(layerName);
    }

    public MapRenderer getMapRenderer() {
        return new OrthogonalTiledMapRenderer(map);
    }

    public int getMapWidth() {
        return this.map.getProperties().get("width", Integer.class)
                * map.getProperties().get("tilewidth", Integer.class);
    }

    public int getMapHeight() {
        return this.map.getProperties().get("height", Integer.class)
                * map.getProperties().get("tileheight", Integer.class);
    }
}
