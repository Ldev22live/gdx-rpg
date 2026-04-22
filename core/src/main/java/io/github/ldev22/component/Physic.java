package io.github.ldev22.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;

public class Physic implements Component {
    public static final ComponentMapper<Physic> MAPPER = ComponentMapper.getFor(Physic.class);

    private final Body body;
    private final Vector2 previousPosition;
    //private final Vector2 currentPosition;
    //private final Vector2 interpolationPosition;
    public Physic(Body body, Vector2 vector2){
        this.body = body;
        this.previousPosition = vector2;
    }

    public Body getBody() {
        return body;
    }

    public Vector2 getPreviousPosition() {
        return previousPosition;
    }
}
