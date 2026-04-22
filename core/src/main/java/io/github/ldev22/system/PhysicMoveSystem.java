package io.github.ldev22.system;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import io.github.ldev22.component.Move;
import io.github.ldev22.component.Physic;
import io.github.ldev22.component.Transform;

public class PhysicMoveSystem extends IteratingSystem {
    private final Vector2 normalizedDirection = new Vector2();
    public PhysicMoveSystem() {
        super(Family.all(Physic.class, Move.class).get());
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        Move move = Move.MAPPER.get(entity);
        Body body = Physic.MAPPER.get(entity).getBody();
        if (move.isRooted() || move.getDirection().isZero()) {
            body.setLinearVelocity(0f,0f);
            return;
        }


        normalizedDirection.set(move.getDirection()).nor();

//        position.set(
//            position.x + normalizedDirection.x * move.getMaxSpeed() * deltaTime,
//            position.y + normalizedDirection.y * move.getMaxSpeed() * deltaTime
//        );
        body.setLinearVelocity(
            move.getMaxSpeed() * normalizedDirection.x,
            move.getMaxSpeed() * normalizedDirection.y
        );
    }
}
