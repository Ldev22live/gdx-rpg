package io.github.ldev22.system;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.SortedIteratingSystem;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.maps.tiled.tiles.AnimatedTiledMapTile;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.Viewport;

import io.github.ldev22.Main;
import io.github.ldev22.asset.AssetService;
import io.github.ldev22.component.Graphic;
import io.github.ldev22.component.Transform;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class RenderSystem extends SortedIteratingSystem implements Disposable{

    private final OrthogonalTiledMapRenderer mapRenderer;
    private Batch batch;
    private Viewport viewport;
    private AssetService assetService;
    private OrthographicCamera camera;
    private final List<MapLayer> foregroundLayers;
    private final List<MapLayer> backgroundLayers;

    public RenderSystem(Batch batch, Viewport viewport, OrthographicCamera camera){
        //family is a collection of components that define what entities are processed by the system
        //comparator is used to sort entities based on their z-order
        super(Family.all(Transform.class, Graphic.class).get(), Comparator.comparing(Transform.MAPPER::get));
        this.batch = batch;
        this.viewport = viewport;
        this.assetService = assetService;
        this.camera = camera;
        //unitscale,
        mapRenderer = new OrthogonalTiledMapRenderer(null, Main.UNIT_SCALE, batch);
        this.foregroundLayers = new ArrayList<>();
        this.backgroundLayers = new ArrayList<>();
    }

    @Override
    public void update(float deltaTime) {
        AnimatedTiledMapTile.updateAnimationBaseTime();
        this.viewport.apply();

        batch.begin();
        this.batch.setColor(Color.WHITE);
        this.mapRenderer.setView(this.camera);
        backgroundLayers.forEach(mapRenderer::renderMapLayer);

        forceSort();
        batch.setProjectionMatrix(camera.combined);
        super.update(deltaTime);
        this.batch.setColor(Color.WHITE);
        foregroundLayers.forEach(mapRenderer::renderMapLayer);
        batch.end();
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        Transform transform = Transform.MAPPER.get(entity);
        Graphic graphic = Graphic.MAPPER.get(entity);
        if(graphic.getRegion() == null){
            return;
        }

        Vector2 position = transform.getPosition();
        Vector2 scaling = transform.getScaling();
        Vector2 size = transform.getSize();
        this.batch.setColor(graphic.getColor());
        //we are telling batch to draw the region with the following parameters:
        //it starts at 0,0 bottom of screen the gpu draws across the region provided
        this.batch.draw(
            graphic.getRegion(),
            position.x - (1f - scaling.x) * size.x * 0.5f,
            position.y - (1f - scaling.y) * size.y * 0.5f,
            size.x * 0.5f, size.y * 0.5f,
            size.x, size.y,
            scaling.x, scaling.y,
            transform.getRotationDeg()
        );
        this.batch.setColor(Color.WHITE);
    }

    public void setMap(TiledMap tiledMap){
        this.mapRenderer.setMap(tiledMap);
        this.foregroundLayers.clear();
        this.backgroundLayers.clear();
        List<MapLayer> currentLayers = backgroundLayers;
        for(MapLayer layer : tiledMap.getLayers()){
            if("objects".equals(layer.getName())){
                currentLayers = foregroundLayers;
                continue;
            }
            if(layer.getClass().equals(MapLayer.class)){
                continue;
            }

            currentLayers.add(layer);
        }
    }

    @Override
    public void dispose() {
        this.mapRenderer.dispose();
    }

}

