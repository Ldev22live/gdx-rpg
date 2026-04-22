package io.github.ldev22.system;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.GdxRuntimeException;
import io.github.ldev22.asset.AssetService;
import io.github.ldev22.asset.AtlasAsset;
import io.github.ldev22.component.Animation2D;
import io.github.ldev22.component.Facing;
import io.github.ldev22.component.Facing.FacingDirection;
import io.github.ldev22.component.Graphic;

import java.util.HashMap;
import java.util.Map;

public class AnimationSystem extends IteratingSystem {
    private static final float FRAME_DURATION = 1/8f;
    private final AssetService assetService;
    private final Map<CacheKey, Animation<TextureRegion>> animationCache;
    public AnimationSystem(AssetService assetService) {
        //this are required properties for an animation
        //Animation2D, Graphic, Facing
        //Animation2D contains the animation type and the atlas key
        //Graphic contains the texture region
        //Facing contains the facing direction
        //Family is used to filter entities that have these components
        super(Family.all(Animation2D.class, Graphic.class, Facing.class).get());
        this.assetService = assetService;
        this.animationCache = new HashMap<>();
    }

    public static class CacheKey {
        private final AtlasAsset atlasAsset;
        private final String atlasKey;
        private final Animation2D.AnimationType type;
        private final FacingDirection facing;

        public CacheKey(AtlasAsset atlasAsset, String atlasKey, Animation2D.AnimationType type, FacingDirection facing) {
            this.atlasAsset = atlasAsset;
            this.atlasKey = atlasKey;
            this.type = type;
            this.facing = facing;
        }

        public AtlasAsset getAtlasAsset() {
            return atlasAsset;
        }

        public String getAtlasKey() {
            return atlasKey;
        }

        public Animation2D.AnimationType getType() {
            return type;
        }

        public Facing.FacingDirection getFacing() {
            return facing;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            CacheKey cacheKey = (CacheKey) o;
            return atlasAsset.equals(cacheKey.atlasAsset) &&
                    atlasKey.equals(cacheKey.atlasKey) &&
                    type.equals(cacheKey.type) &&
                    facing.equals(cacheKey.facing);
        }

        @Override
        public int hashCode() {
            int result = atlasAsset.hashCode();
            result = 31 * result + atlasKey.hashCode();
            result = 31 * result + type.hashCode();
            result = 31 * result + facing.hashCode();
            return result;
        }
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        Animation2D animation = Animation2D.MAPPER.get(entity);
        FacingDirection facingDirection = Facing.MAPPER.get(entity).getDirection();
        final float stateTime;
        if(animation.isDirty() || facingDirection != animation.getDirection()){
            stateTime = 0f;
            updateAnimation(animation, facingDirection);
        }else{
            stateTime = animation.incAndGetStateTime(deltaTime);
        }

        Animation<TextureRegion> animation1 = animation.getAnimation();
        animation1.setPlayMode(animation.getPlayMode());
        TextureRegion keyFrame = animation1.getKeyFrame(stateTime);
        Graphic.MAPPER.get(entity).setRegion(keyFrame);
    }

    private void updateAnimation(Animation2D animation, FacingDirection facingDirection) {
        AtlasAsset atlasAsset = animation.getAtlasAsset();
        String atlasKey = animation.getAtlasKey();
        Animation2D.AnimationType type = animation.getType();
        CacheKey cacheKey = new CacheKey(atlasAsset, atlasKey, type, facingDirection);
        Animation<TextureRegion> cachedAnimation = animationCache.computeIfAbsent(cacheKey, key -> {
            TextureAtlas textureAtlas = this.assetService.get(atlasAsset);

            String combinedKey = atlasKey + "/" + type.getAtlasKey() + "_" + facingDirection.getAtlasKey();
            Array<TextureAtlas.AtlasRegion> regions = textureAtlas.findRegions(combinedKey);
            if(regions.isEmpty()){
                throw new GdxRuntimeException("No regions found for key: " + combinedKey);
            }
            return new Animation<>(FRAME_DURATION, regions);
        });
        animation.setAnimation(cachedAnimation, facingDirection);
    }
}
