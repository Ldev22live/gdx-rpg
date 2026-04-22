package io.github.ldev22.asset;

import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.maps.tiled.BaseTiledMapLoader;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapLoader;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;

import static com.badlogic.gdx.maps.tiled.TiledMapLoader.*;

public enum MapAsset implements Asset<TiledMap>{
    MAIN("mainmap");

    MapAsset(String mapName) {
        TmxMapLoader.Parameters parameters = new TmxMapLoader.Parameters();
        parameters.projectFilePath = "maps/mystic.tiled-project";

        this.assetDescriptor = new AssetDescriptor<>(
            "maps/" + mapName + ".tmx",
            TiledMap.class,
            parameters
        );
    }

    private final AssetDescriptor<TiledMap> assetDescriptor;

    @Override
    public AssetDescriptor<TiledMap> getDescriptor() {
        return assetDescriptor;
    }


}
