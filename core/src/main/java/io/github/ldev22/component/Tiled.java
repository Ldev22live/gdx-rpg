package io.github.ldev22.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.gdx.maps.MapObject;

public class Tiled implements Component {
    public static final ComponentMapper<Tiled> MAPPER = ComponentMapper.getFor(Tiled.class);

    private final int id;
    private MapObject mapObject;

    public Tiled(MapObject mapObject) {
        this.id = mapObject.getProperties().get("id", -1, Integer.class);
        this.mapObject = mapObject;
    }

    public int getId() {
        return id;
    }

    public MapObject getMapObject() {
        return mapObject;
    }
}
