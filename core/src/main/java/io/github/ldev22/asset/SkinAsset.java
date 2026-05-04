package io.github.ldev22.asset;

import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;

public enum SkinAsset implements Asset<Skin>{
    DEFAULT("ui/skin.json");
    private final AssetDescriptor<Skin> descriptor;

    SkinAsset(String skinJsonFile){
        this.descriptor = new AssetDescriptor<>(skinJsonFile, Skin.class);
    }

    @Override
    public AssetDescriptor<Skin> getDescriptor() {
        return descriptor;
    }
}
