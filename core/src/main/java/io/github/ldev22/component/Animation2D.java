package io.github.ldev22.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import io.github.ldev22.asset.AtlasAsset;
import io.github.ldev22.component.Facing.FacingDirection;
import com.badlogic.gdx.graphics.g2d.Animation.PlayMode;

public class Animation2D implements Component {
    public static final ComponentMapper<Animation2D> MAPPER = ComponentMapper.getFor(Animation2D.class);

    private final AtlasAsset atlasAsset;
    private final String atlasKey;
    private AnimationType type;
    private FacingDirection direction;
    private PlayMode playMode;
    private float speed;
    private float stateTime;
    //using TextureRegion for better performance
    private Animation<TextureRegion> animation;
    //dirty flag to know if we need to update the animation
    private boolean dirty;

    public Animation2D(AtlasAsset atlasAsset,
                       String atlasKey,
                       AnimationType type,
                       PlayMode playMode,
                       float speed
                       ) {
        this.atlasAsset = atlasAsset;
        this.atlasKey = atlasKey;
        this.type = type;
        this.direction = null;
        this.speed = speed;
        this.stateTime = 0f;
        this.playMode = playMode;
        this.dirty = true;
    }

    public enum AnimationType {
        IDLE("idle"),
        WALK("walk"),
        ATTACK("attack"),
        HURT("hurt"),
        DEATH("death");

        private final String atlasKey;

        AnimationType(String atlasKey) {
            this.atlasKey = name().toLowerCase();
        }

        public String getAtlasKey() {
            return atlasKey;
        }
    }

    public void setAnimation(Animation<TextureRegion> animation, FacingDirection direction){
        this.animation = animation;
        this.direction = direction;
        this.dirty = false;
        this.stateTime = 0f;
    }

    public FacingDirection getDirection() {
        return direction;
    }

    public Animation<TextureRegion> getAnimation() {
        return animation;
    }

    public AtlasAsset getAtlasAsset() {
        return atlasAsset;
    }

    public String getAtlasKey() {
        return atlasKey;
    }

    public void setType(AnimationType type) {
        this.type = type;
        this.dirty = true;
    }

    public AnimationType getType() {
        return type;
    }

    public PlayMode getPlayMode() {
        return playMode;
    }

    public void setSpeed(float speed) {
        this.speed = speed;
    }

    public void setPlayMode(PlayMode playMode) {
        this.playMode = playMode;
    }

    public boolean isDirty() {
        return dirty;
    }

    public boolean isFinished() {
        return animation.isAnimationFinished(stateTime);
    }

    public float incAndGetStateTime(float delta) {
        this.stateTime += delta * speed;
        return this.stateTime;
    }
}
