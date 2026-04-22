package io.github.ldev22.system;

import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.physics.box2d.Box2DDebugRenderer;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.Disposable;

public class PhysicDebugRendererSystem extends EntitySystem implements Disposable {
    private final World physicsWorld;
    private final Box2DDebugRenderer box2DDebugRenderer;
    private final Camera camera;

    public PhysicDebugRendererSystem(World physicsWorld, Camera camera){
        this.box2DDebugRenderer = new Box2DDebugRenderer();
        this.physicsWorld = physicsWorld;
        this.camera = camera;
        //setProcessing(true);
    }

    @Override
    public void update(float deltaTime) {
        this.box2DDebugRenderer.render(physicsWorld, camera.combined);
    }

    @Override
    public void dispose() {
        this.box2DDebugRenderer.dispose();
    }
}
