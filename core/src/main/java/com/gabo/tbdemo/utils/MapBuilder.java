package com.gabo.tbdemo.utils;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.gabo.tbdemo.entities.EnemyUnit;
import com.gabo.tbdemo.entities.hero.Hero;
import com.gabo.tbdemo.entities.wall.Wall;

public class MapBuilder {

    private static final String HERO = "hero";
    private static final String WALLS = "walls";
    public static final String ALLY_GROUP = "friends";
    public static final String ENEMY_GROUP = "foes";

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

        Group friends = new Group();
        friends.setName(ALLY_GROUP);
        friends.setTouchable(Touchable.enabled);

        Group foes = new Group();
        foes.setName(ENEMY_GROUP);

        // Foes
        layer = getLayer(ENEMY_GROUP);
        layer.getObjects().forEach(object -> {
            float x = object.getProperties().get("x", Float.class);
            float y = object.getProperties().get("y", Float.class);
            EnemyUnit enemy = new EnemyUnit(x, y);
            foes.addActor(enemy);
        });

        // Walls
        layer = getLayer(WALLS);
        layer.getObjects().forEach(object -> {
            float x = object.getProperties().get("x", Float.class);
            float y = object.getProperties().get("y", Float.class);
            Wall wall = new Wall(x, y);
            stage.addActor(wall);
        });

        // Hero
        layer = getLayer(HERO);
        layer.getObjects().forEach(object -> {
            float x = object.getProperties().get("x", Float.class);
            float y = object.getProperties().get("y", Float.class);
            Hero hero = new Hero(x, y);

            friends.addActor(hero);
        });

        // Add units groups
        stage.addActor(friends);
        stage.addActor(foes);

        // Cursor always on top
        // Cursor cursor = new Cursor();
        // stage.addActor(cursor);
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
