package io.github.ldev22.services;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTile;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.GdxRuntimeException;
import io.github.ldev22.Main;
import io.github.ldev22.asset.AssetService;
import io.github.ldev22.asset.MapAsset;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class TiledService {
    private final AssetService assetService;
    private TiledMap currentMap;
    private World physicsWorld;
    //the consumers are defined because we want to be able to
    //define what happens when the map changes or when an object is loaded
    //consumer was introduced in java 8 and is a functional interface
    //
    private Consumer<TiledMap> mapChangeConsumer;
    private Consumer<TiledMapTileMapObject> loadObjectConsumer;
    private LoadTileConsumer loadTileConsumer;

    private BiConsumer<String, MapObject> loadTriggerConsumer;
    public TiledService(AssetService assetService , World physicsWorld){
        this.assetService = assetService;
        this.mapChangeConsumer = null;
        this.loadObjectConsumer = null;
        this.currentMap = null;
        this.loadTileConsumer = null;
        this.physicsWorld = physicsWorld;
        this.loadTriggerConsumer = null;
    }
    //this service is responsible for loading and managing tiled maps
    //from the Tiled editor
    public TiledMap loadMap(MapAsset mapAsset){
        TiledMap tiledMap = this.assetService.load(MapAsset.MAIN);
        tiledMap.getProperties().put("mapAsset", mapAsset);
        return tiledMap;
    }

    public void setMap(TiledMap tiledMap){
        if(currentMap != null){
            this.assetService.unload(this.currentMap.getProperties().get("mapAsset", MapAsset.class));

            Array<Body> bodies = new Array<>();
            physicsWorld.getBodies(bodies);
            //cleans up bodies not linked to entity
            for (Body body : bodies) {
                if("environments".equals(body.getUserData())){
                    physicsWorld.destroyBody(body);
                }
            }
        }

        this.currentMap = tiledMap;
        loadMapObjects(tiledMap);
        if(this.mapChangeConsumer != null){
            this.mapChangeConsumer.accept(tiledMap);
        }
    }

    private void loadMapObjects(TiledMap tiledMap){
        for(MapLayer layer : tiledMap.getLayers()){
            if("objects".equals(layer.getName())) {
                loadObjectLayer(layer);
            }else if(layer instanceof TiledMapTileLayer){
                TiledMapTileLayer tileLayer = (TiledMapTileLayer) layer;
                loadTileLayer(tileLayer);
            }else if("trigger".equals(layer.getName())){
                loadTriggerLayer(layer);
            }
        }

        spawnMapBoundary(tiledMap);
    }

    private void loadTriggerLayer(MapLayer layer) {
        if(loadTriggerConsumer == null) return;
        for(MapObject mapObject : layer.getObjects()){
            if(mapObject.getName() == null || mapObject.getName().isEmpty()){
                throw new GdxRuntimeException("Trigger object must have a name");
            }
            if(mapObject instanceof RectangleMapObject){
                RectangleMapObject rectMapobject = (RectangleMapObject) mapObject;
                loadTriggerConsumer.accept(mapObject.getName(), rectMapobject);
            }else{
                throw new GdxRuntimeException("Unsupported trigger object type: " + mapObject.getClass().getSimpleName());
            }
        }
    }

    public void setLoadTriggerConsumer(BiConsumer<String, MapObject> loadTriggerConsumer) {
        this.loadTriggerConsumer = loadTriggerConsumer;
    }

    private void spawnMapBoundary(TiledMap tiledMap) {
        Integer width = tiledMap.getProperties().get("width", Integer.class);
        Integer tileW = tiledMap.getProperties().get("tilewidth", Integer.class);
        Integer height = tiledMap.getProperties().get("height", Integer.class);
        Integer tileH = tiledMap.getProperties().get("tileheight", Integer.class);

        float mapW = width * tileW * Main.UNIT_SCALE;
        float mapH = height * tileH * Main.UNIT_SCALE;
        float halfH = mapH / 2;
        float halfW = mapW / 2;
        float boxThickness = 0.5f;

        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.StaticBody;
        bodyDef.position.setZero();

        bodyDef.fixedRotation = true;
        Body physicsBody = physicsWorld.createBody(bodyDef);
        physicsBody.setUserData("environment");
        //left edge
        PolygonShape shape = new PolygonShape();
        shape.setAsBox(boxThickness, halfH, new Vector2(-boxThickness, halfH), 0f);
        physicsBody.createFixture(shape, 0f).setFriction(0f);
        shape.dispose();
        //right edge
        shape = new PolygonShape();
        shape.setAsBox(boxThickness, halfH, new Vector2(mapW + boxThickness, halfH), 0f);
        physicsBody.createFixture(shape, 0f).setFriction(0f);
        shape.dispose();
        //top edge
        shape = new PolygonShape();
        shape.setAsBox(halfW, boxThickness, new Vector2(halfW, mapH + boxThickness), 0f);
        physicsBody.createFixture(shape, 0f).setFriction(0f);
        shape.dispose();
        //bottom edge
        shape = new PolygonShape();
        shape.setAsBox(halfW, boxThickness, new Vector2(halfW, -boxThickness), 0f);
        physicsBody.createFixture(shape, 0f).setFriction(0f);
        shape.dispose();
    }

    private void loadTileLayer(TiledMapTileLayer tileLayer) {
        if(loadTileConsumer == null) return;
        for(int i = 0; i < tileLayer.getHeight(); i++){
            for(int j = 0; j < tileLayer.getWidth(); j++){
                TiledMapTileLayer.Cell cell = tileLayer.getCell(j, i);
                if(cell == null){
                    continue;
                }else{
                    loadTileConsumer.accept(cell.getTile(), j, i);
                }
            }
        }
    }

    private void loadObjectLayer(MapLayer objectLayer){
        if(loadObjectConsumer == null) return;

        for(MapObject mapObject : objectLayer.getObjects()){
            if(mapObject instanceof TiledMapTileMapObject){
                TiledMapTileMapObject tileMapObject = (TiledMapTileMapObject) mapObject;
                loadObjectConsumer.accept(tileMapObject);
            }else{
                throw new GdxRuntimeException("Unsupported object" + mapObject.getClass().getSimpleName());
            }
        }
    }

    public void setMapChangeConsumer(Consumer<TiledMap> mapChangeConsumer) {
        this.mapChangeConsumer = mapChangeConsumer;
    }

    public void setLoadObjectConsumer(Consumer<TiledMapTileMapObject> loadObjectConsumer) {
        this.loadObjectConsumer = loadObjectConsumer;
    }

    public void setLoadTileConsumer(LoadTileConsumer loadTileConsumer) {
        this.loadTileConsumer = loadTileConsumer;
    }

    @FunctionalInterface
    public interface LoadTileConsumer{
        void accept(TiledMapTile tile, float x, float y);
    }}
