package io.github.ldev22.services;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.TextureData;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.FileTextureData;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapObjects;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTile;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.utils.GdxRuntimeException;

import io.github.ldev22.Main;
import io.github.ldev22.asset.AssetService;
import io.github.ldev22.asset.AtlasAsset;
import io.github.ldev22.asset.SoundAsset;
import io.github.ldev22.component.*;
import io.github.ldev22.component.Transform;

public class TiledAshleyConfigurator {
    //custom game logic
    private final Engine engine;
    private final AssetService assetService;
    private static final Vector2  DEFAULT_PHYSICS_SCALING = new Vector2(1f, 1f);

    private final World physicsWorld;
    private final Vector2 tmpVector;
    private final MapObjects tmpMapObjects;
    public TiledAshleyConfigurator(Engine engine, AssetService assetService, World physicsWorld) {
        this.engine = engine;
        this.assetService = assetService;
        this.physicsWorld = physicsWorld;
        tmpVector = new Vector2();
        this.tmpMapObjects = new MapObjects();
    }

    public void onLoadObject(TiledMapTileMapObject tileMapObject){
        Entity entity = this.engine.createEntity();
        TiledMapTile tile = tileMapObject.getTile();
        TextureRegion textureRegion = getTextureRegion(tile);
        int z = tile.getProperties().get("z", 1, Integer.class);
        BodyDef.BodyType bodyType = getObjectBodyType(tile);
        entity.add(new Graphic(Color.WHITE.cpy(), textureRegion));
        entity.add(new Transform(
           new Vector2(tileMapObject.getX(), tileMapObject.getY()),
           z,
           new Vector2(textureRegion.getRegionWidth(), textureRegion.getRegionHeight()),
           new Vector2(1f, 1f),
           0f
        ));
        addEntityTransform(tileMapObject.getX(), tileMapObject.getY(), z,
            textureRegion.getRegionWidth(), textureRegion.getRegionHeight(),
            tileMapObject.getScaleX(), tileMapObject.getScaleY(),
            entity);
        addEntityController(tileMapObject, entity);
        addEntityMove(tile, entity);
        addEntityAnimation(tile, entity);
        addEntityPhysic(tile.getObjects(), bodyType, Vector2.Zero, entity);
        addEntityCamerFollow(tileMapObject, entity);
        addEntityAttack(tile, entity);
        addEntityPlayer(tileMapObject, entity);
        entity.add(new Facing(Facing.FacingDirection.DOWN));
        entity.add(new Fsm(entity));
        entity.add(new Tiled(tileMapObject));
        //add components to entity
        this.engine.addEntity(entity);
    }

    private void addEntityPlayer(TiledMapTileMapObject tileMapObject, Entity entity) {
        if("Player".equals(tileMapObject.getName())){
            entity.add(new Player());
        }
    }

    private void addEntityAttack(TiledMapTile tile, Entity entity) {
        float damage = tile.getProperties().get("damage", 0f, Float.class);
        if(damage == 0f) return;

        float damageDelay = tile.getProperties().get("damageDelay", 0f, Float.class);
        String soundAsst = tile.getProperties().get("attackSound", "", String.class);

        SoundAsset soundAsset = null;
        if(!soundAsst.isEmpty()){
            soundAsset = SoundAsset.valueOf(soundAsst);
        }

        entity.add(new Attack(damage, damageDelay, soundAsset));
    }

    private void addEntityCamerFollow(TiledMapTileMapObject tileMapObject, Entity entity) {
        boolean camFollow = tileMapObject.getProperties().get("camFollow", false, Boolean.class);
        if(!camFollow) return;

        entity.add(new CameraFollow());
    }

    private BodyDef.BodyType getObjectBodyType(TiledMapTile tile) {
        String classType = tile.getProperties().get("type", "", String.class);
        if("Prop".equals(classType)){
            return BodyDef.BodyType.StaticBody;
        }

        return BodyDef.BodyType.DynamicBody;
    }

    private void addEntityPhysic(MapObjects objects,
                                 BodyDef.BodyType bodyType,
                                 Vector2 relativeTo,
                                 Entity entity) {
        if(objects.getCount() == 0){
            return;
        }
        Transform transform = Transform.MAPPER.get(entity);
        Body body = createBody(objects, transform.getPosition(), transform.getScaling(), bodyType, relativeTo, entity);
        entity.add(new Physic(body, transform.getPosition().cpy()));
    }

    private void addEntityAnimation(TiledMapTile tile, Entity entity) {
        String animationString = tile.getProperties().get("animation", "", String.class);
        if(animationString.isEmpty()) return;
        Animation2D.AnimationType animationType = Animation2D.AnimationType.valueOf(animationString);
        String atlasAssetStr = tile.getProperties().get("atlas", "OBJECTS", String.class);
        AtlasAsset atlasAsset = AtlasAsset.valueOf(atlasAssetStr);
        FileTextureData textureData = (FileTextureData) tile.getTextureRegion().getTexture().getTextureData();
        String atlasKey = textureData.getFileHandle().nameWithoutExtension();
        float speed = tile.getProperties().get("animationSpeed", 0f, Float.class);
        entity.add(new Animation2D(atlasAsset, atlasKey, animationType, Animation.PlayMode.LOOP, speed));
    }

    private void addEntityMove(TiledMapTile tile, Entity entity) {
        float speed = tile.getProperties().get("speed", 0f, Float.class);
        if(speed == 0f) return;
        entity.add(new Move(speed));
    }

    private void addEntityController(TiledMapTileMapObject tileMapObject, Entity entity) {
        Boolean controller = tileMapObject.getProperties().get("controller", false, Boolean.class);
        if(!controller) return;
        entity.add(new Controller());
    }

    private void addEntityTransform(float x, float y, int z, float w, float h, float scaleX, float scaleY, Entity entity) {
        Vector2 position = new Vector2(x, y);
        Vector2 size = new Vector2(w, h);
        Vector2 scale = new Vector2(scaleX, scaleY);

        position.scl(Main.UNIT_SCALE);
        size.scl(Main.UNIT_SCALE);
        entity.add(new Transform(position, z, size, scale, 0f));
    }

    private TextureRegion getTextureRegion(TiledMapTile tile) {
        String atlasAssetName = tile.getProperties().get("atlasAsset", AtlasAsset.OBJECTS.name(), String.class);
        AtlasAsset atlasAsset = AtlasAsset.valueOf(atlasAssetName);
        TextureAtlas textureAtlas = this.assetService.get(atlasAsset);
        FileTextureData textureData = (FileTextureData) tile.getTextureRegion().getTexture().getTextureData();
        String atlasKey =textureData.getFileHandle().nameWithoutExtension();
        TextureAtlas .AtlasRegion region = textureAtlas.findRegion(atlasKey + "/" + atlasKey);
        if(region != null){
            return region;
        }

        return tile.getTextureRegion();
    }

    public void onLoadTile(TiledMapTile tiledMapTile, float x, float y) {
        createBody(
            tiledMapTile.getObjects(),
            new Vector2(x, y),
            DEFAULT_PHYSICS_SCALING,
            BodyDef.BodyType.StaticBody,
            Vector2.Zero,
            "environment"
        );
    }

    private Body createBody(MapObjects mapObjects,
                            Vector2 position,
                            Vector2 scaling,
                            BodyDef.BodyType bodyType,
                            Vector2 relativeTo,
                            Object userData) {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = bodyType;
        bodyDef.position.set(position);
        bodyDef.fixedRotation = true;

        Body body = physicsWorld.createBody(bodyDef);
        body.setUserData(userData);
        mapObjects.forEach(object -> {
            FixtureDef fixtureDef = TiledPhysics.fixtureDefOf(object, scaling, relativeTo);
            Fixture fixture = body.createFixture(fixtureDef);
            fixture.setUserData(object.getName());
            fixtureDef.shape.dispose();
        });

        return body;
    }
    private void addEntityPhysic(MapObject mapObject, BodyDef.BodyType bodyType, Vector2 relativeTo, Entity entity){
        if(tmpMapObjects.getCount() > 0){
            tmpMapObjects.remove(0);
        }

        tmpMapObjects.add(mapObject);
        addEntityPhysic(tmpMapObjects, bodyType, relativeTo, entity);
    }

    public void onLoadTrigger(String triggerName, MapObject triggerMpObject) {
        if(triggerMpObject instanceof RectangleMapObject){
            RectangleMapObject rectMapObject = (RectangleMapObject) triggerMpObject;
            Entity entity = this.engine.createEntity();
            Rectangle rect = rectMapObject.getRectangle();
            addEntityTransform(
                rect.getX(), rect.getY(),0, rect.getWidth(), rect.getHeight(),
                1f, 1f, entity
            );
            addEntityPhysic(
                triggerMpObject,
                BodyDef.BodyType.StaticBody,
                tmpVector.set(rect.getX(), rect.getY()).scl(Main.UNIT_SCALE),
                entity
            );
            entity.add(new Trigger(triggerName));
            entity.add(new Tiled(rectMapObject));

            this.engine.addEntity(entity);
        }else{
            throw new GdxRuntimeException("Unsupported trigger object type: " + triggerMpObject.getClass().getSimpleName());
        }
    }
}
