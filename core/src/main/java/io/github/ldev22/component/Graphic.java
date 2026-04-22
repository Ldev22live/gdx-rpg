package io.github.ldev22.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.gdx.Graphics;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class Graphic implements Component {
    //component mapper is used to access components in a fast way
    //it is a static final field that is initialized once and used throughout the application
    //it is an array of components that are used to access components in a fast way
    public static final ComponentMapper<Graphic> MAPPER = ComponentMapper.getFor(Graphic.class);
    private TextureRegion region;
    private final Color color;

    public Graphic(Color color, TextureRegion region){
        this.color = color;
        this.region = region;
    }

    public void setRegion(TextureRegion region) {
        this.region = region;
    }

    public TextureRegion getRegion() {
        return region;
    }

    public Color getColor() {
        return color;
    }
}
