package io.github.ldev22.system;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;
import io.github.ldev22.Main;
import io.github.ldev22.component.CameraFollow;
import io.github.ldev22.component.Transform;

public class CameraSystem extends IteratingSystem implements Disposable {

    public static final float CAM_OFFSET_Y = 1f;

    private final Camera camera;
    private float mapW;
    private float mapH;
    private final Vector2 targetPosition;
    private final float smoothingFactor;

    public CameraSystem(Camera camera) {
        super(Family.all(CameraFollow.class, Transform.class).get());
        this.camera = camera;
        this.targetPosition = new Vector2();
        this.smoothingFactor = 4f;
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        Transform transform = entity.getComponent(Transform.class);
        calculateTargetPosition(transform.getPosition());
        float progress = smoothingFactor * deltaTime;
        float smoothedX = MathUtils.lerp(camera.position.x, targetPosition.x, progress);
        float smoothedY = MathUtils.lerp(camera.position.y, targetPosition.y, progress);

        camera.position.set(smoothedX, smoothedY, 0);
        camera.update();
    }

    public void setMap(TiledMap tiledMap) {
        Integer width = tiledMap.getProperties().get("width", Integer.class);
        Integer tileW = tiledMap.getProperties().get("tilewidth", Integer.class);
        Integer height = tiledMap.getProperties().get("height", Integer.class);
        Integer tileH = tiledMap.getProperties().get("tileheight", Integer.class);

        // Use default values if properties are null
        if (width == null || tileW == null || height == null || tileH == null) {
            System.err.println("Warning: Map properties not found, using default values");
            mapW = 800 * Main.UNIT_SCALE;
            mapH = 600 * Main.UNIT_SCALE;
            return;
        }

        mapW = width * tileW * Main.UNIT_SCALE;
        mapH = height * tileH * Main.UNIT_SCALE;
        Entity camEntity = getEntities().first();
        if(camEntity == null){
            return;
        }
        processEntity(camEntity, 0f);
    }

    private void calculateTargetPosition(Vector2 entityPosition){
        float targetX = entityPosition.x;
        float targetY = entityPosition.y + CAM_OFFSET_Y;
        float camHalfWidth = camera.viewportWidth / 2f;
        float camHalfHeight = camera.viewportHeight / 2f;
        if(mapW > camHalfWidth){
            float min = Math.min(camHalfWidth, mapW - camHalfWidth);
            float max = Math.max(camHalfWidth, mapW - camHalfWidth);
            targetX = MathUtils.clamp(targetX, min, max);
        }
        if(mapH > camHalfHeight){
            float min = Math.min(camHalfHeight, mapH - camHalfHeight);
            float max = Math.max(camHalfHeight, mapH - camHalfHeight);
            targetY = MathUtils.clamp(targetY, min, max);
        }
        this.targetPosition.set(targetX, targetY);
    }

    @Override
    public void dispose() {

    }
}
