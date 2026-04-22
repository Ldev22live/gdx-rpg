package io.github.ldev22.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.gdx.math.Vector2;

public class Transform implements Component, Comparable<Transform> {
    //component mapper is used to access components in a fast way
    //it is a static final field that is initialized once and used throughout the application
    //it is an array of components that are used to access components in a fast way
    public static final ComponentMapper<Transform> MAPPER = ComponentMapper.getFor(Transform.class);

    private final Vector2 position;
    private final int z;
    private final Vector2 size;
    private final Vector2 scaling;
    private float rotationDeg;

    public Transform(
        Vector2 position,
        int z,
        Vector2 size,
        Vector2 scaling,
        float rotationDeg
    ){
        this.position = position;
        this.z = z;
        this.size = size;
        this.scaling = scaling;
        this.rotationDeg = rotationDeg;
    }


    @Override
    public int compareTo(Transform o) {
        if(this.z != o.z){
            return Float.compare(this.z, o.z);
        }
        if(this.position.y != o.position.y){
            return Float.compare(o.position.y, this.position.y);
        }
        return Float.compare(this.position.x, o.position.x);
    }

    public float getRotationDeg() {
        return rotationDeg;
    }

    public int getZ() {
        return z;
    }

    public Vector2 getPosition() {
        return position;
    }

    public Vector2 getScaling() {
        return scaling;
    }

    public Vector2 getSize() {
        return size;
    }
}
