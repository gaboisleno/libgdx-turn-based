package com.gabo.tbdemo.utils;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.gabo.tbdemo.assets.Assets;
import com.gabo.tbdemo.entities.cursor.Cursor;
import com.gabo.tbdemo.entities.objects.ExitDoor;
import com.gabo.tbdemo.entities.objects.Wall;
import com.gabo.tbdemo.entities.units.allies.Archer;
import com.gabo.tbdemo.entities.units.allies.Knight;
import com.gabo.tbdemo.entities.units.allies.Wizard;
import com.gabo.tbdemo.entities.units.foes.Slime;
import com.gabo.tbdemo.entities.units.foes.Thief;
import com.gabo.tbdemo.stages.worlds.LevelStage;

public class MapBuilder {

    private static final String WALLS = "walls";
    public static final String ALLY_GROUP = "allies";
    public static final String ENEMY_GROUP = "foes";
    public static final String EXIT_GROUP = "exit";

    Assets assets = new Assets();

    LevelStage stage;
    TmxMapLoader mapLoader;
    public TiledMap map;

    public MapBuilder(String mapUrl, LevelStage stage) {
        this.stage = stage;
        mapLoader = new TmxMapLoader();
        map = mapLoader.load(mapUrl);

        assets.loadAllImages();

        // map properties
        stage.setObjetive(map.getProperties().get("objetive", String.class));
        stage.welcomeMessage = (map.getProperties().get("welcome_message", String.class));

        addObjectsToStage();
    }

    private void addObjectsToStage() {
        MapLayer layer;

        Group friends = new Group();
        friends.setName(ALLY_GROUP);
        friends.setTouchable(Touchable.enabled);

        Group foes = new Group();
        foes.setName(ENEMY_GROUP);
        foes.setTouchable(Touchable.enabled);

        // Foes
        layer = getLayer(ENEMY_GROUP);
        if (layer != null) {
            layer.getObjects().forEach(object -> {
                String type = object.getProperties().get("type", String.class);
                if (type != null) {
                    Vector2 pos = getObjectPosition(object);
                    Actor foe = null;
                    switch (type) {
                        case "Slime":
                            foe = new Slime(pos.x, pos.y);
                            break;

                        case "Thief":
                            foe = new Thief(pos.x, pos.y);
                            break;
                        default:
                            break;
                    }
                    if (foe != null) {
                        foes.addActor(foe);
                    }
                }
            });
        }

        // Walls
        layer = getLayer(WALLS);
        if (layer != null) {
            layer.getObjects().forEach(object -> {
                Vector2 pos = getObjectPosition(object);
                Wall wall = new Wall(pos.x, pos.y);
                stage.addActor(wall);
            });
        }

        // Exit
        layer = getLayer(EXIT_GROUP);
        if (layer != null) {
            layer.getObjects().forEach(object -> {
                Vector2 pos = getObjectPosition(object);
                ExitDoor exitDoor = new ExitDoor(pos.x, pos.y);
                stage.addActor(exitDoor);
            });
        }

        // Allies
        layer = getLayer(ALLY_GROUP);
        if (layer != null) {
            layer.getObjects().forEach(object -> {
                Vector2 pos = getObjectPosition(object);
                String type = object.getProperties().get("type", String.class);

                if (type != null) {
                    Actor hero = null;
                    switch (type) {

                        case "Archer":
                            hero = new Archer(pos.x, pos.y);
                            break;

                        case "Knight":
                            hero = new Knight(pos.x, pos.y);
                            break;

                        case "Wizard":
                            hero = new Wizard(pos.x, pos.y);
                            break;

                        default:
                            break;
                    }
                    if (hero != null) {
                        friends.addActor(hero);
                    }
                }
            });
        }

        // Add units groups
        stage.addActor(friends);
        stage.addActor(foes);

        // Cursor always on top
        Cursor cursor = new Cursor();
        stage.addActor(cursor);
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

    private Vector2 getObjectPosition(MapObject object) {
        float x = object.getProperties().get("x", Float.class);
        float y = object.getProperties().get("y", Float.class);
        return new Vector2(x, y);
    }
}
