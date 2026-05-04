package io.github.ldev22.system;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntityListener;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.Contact;
import com.badlogic.gdx.physics.box2d.ContactImpulse;
import com.badlogic.gdx.physics.box2d.ContactListener;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.Manifold;
import com.badlogic.gdx.physics.box2d.World;
import io.github.ldev22.component.Physic;
import io.github.ldev22.component.Player;
import io.github.ldev22.component.Transform;
import io.github.ldev22.component.Trigger;

public class PhysicsSystem extends IteratingSystem implements EntityListener, ContactListener {
    private final World world;
    private final float interval;
    private float accumulator;

    public PhysicsSystem(World world, float interval){
        super(Family.all(Physic.class, Transform.class).get());
        this.world = world;
        this.interval = interval;
        this.accumulator = 0f;
        world.setContactListener(this);
    }

    @Override
    public void addedToEngine(Engine engine) {
        super.addedToEngine(engine);
        engine.addEntityListener(getFamily(), this);
    }

    @Override
    public void removedFromEngine(Engine engine) {
        super.removedFromEngine(engine);
        engine.removeEntityListener(this);
    }

    @Override
    public void entityAdded(Entity entity) {
    }

    @Override
    public void entityRemoved(Entity entity) {
        Physic physic = Physic.MAPPER.get(entity);
        if (physic != null && physic.getBody() != null) {
            world.destroyBody(physic.getBody());
        }
    }

    @Override
    public void update(float deltaTime) {
        // Update previous positions before physics step
        for (int i = 0; i < getEntities().size(); i++){
            Entity entity = getEntities().get(i);
            Physic physic = Physic.MAPPER.get(entity);
            if (physic != null && physic.getBody() != null) {
                physic.getPreviousPosition().set(physic.getBody().getPosition());
            }
        }

        //collects the delta time and accumulates it
        //which is then used to determine how many times to step the physics world
        this.accumulator += deltaTime;
        while (this.accumulator >= this.interval) {
            //calculates physics like how many times per second
            //6 = velocity iterations, 2 = position iterations
            this.world.step(this.interval, 6, 2);
            this.accumulator -= this.interval;
        }
        world.clearForces();
        //interpolation
        //this technique allows smooth rendering of physics objects
        float alpha = this.accumulator / this.interval;
        for (int i = 0; i < getEntities().size(); i++){
            this.interpolateEntity(getEntities().get(i), alpha);
        }

    }

    private void interpolateEntity(Entity entity, float alpha) {
        Transform transform = Transform.MAPPER.get(entity);
        Physic physic = Physic.MAPPER.get(entity);
        //world.destroyBody(physic.getBody());
        transform.getPosition().set(
            MathUtils.lerp(physic.getPreviousPosition().x, physic.getBody().getPosition().x, alpha),
            MathUtils.lerp(physic.getPreviousPosition().y, physic.getBody().getPosition().y, alpha)
        );
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        // Empty - we handle entity processing in update() method
    }

    //we don't add physics bodies to the methods below
    //we only add the contact listener to the world
    //so we can handle collisions
    @Override
    public void beginContact(Contact contact) {
        Fixture fixtureA = contact.getFixtureA();
        Body bodyA = fixtureA.getBody();
        Object userDataA = bodyA.getUserData();

        Fixture fixtureB = contact.getFixtureB();
        Body bodyB = fixtureB.getBody();
        Object userDataB = bodyB.getUserData();
        Entity entityA = null;
        Entity entityB = null;
        if(!(userDataA instanceof Entity) || !(userDataB instanceof Entity)){
            entityA = (Entity) userDataA;
            entityB = (Entity) userDataB;
            return;
        }

        if(entityA != null && entityB != null){
            playerTriggerContact(entityA, fixtureA, entityB, fixtureB);
        }
    }

    private void playerTriggerContact(Entity entityA, Fixture fixtureA, Entity entityB, Fixture fixtureB) {
        Trigger trigger = Trigger.MAPPER.get(entityA);
        boolean isPlayer = Player.MAPPER.get(entityB) != null && !fixtureB.isSensor();
        if(trigger != null && isPlayer){
            trigger.setTriggeringEntity(entityB);
        }

        trigger = Trigger.MAPPER.get(entityB);
        isPlayer = Player.MAPPER.get(entityA) != null && !fixtureA.isSensor();
        if(trigger != null && isPlayer){
            trigger.setTriggeringEntity(entityA);
        }
    }

    @Override
    public void endContact(Contact contact) {
    }

    @Override
    public void preSolve(Contact contact, Manifold oldManifold) {
        //this method prepares collisions
        //we can use it to modify the collision response
        //for example, we can disable a collision
        //or change the friction or restitution
    }

    @Override
    public void postSolve(Contact contact, ContactImpulse impulse) {
        //after the collision
        //we can use it to modify the collision response
        //for example, we can disable a collision
        //or change the friction or restitution
    }
}
