package io.github.ldev22.asset;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.FileHandleResolver;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Disposable;
import com.github.tommyettinger.freetypist.FreeTypistSkinLoader;

public class AssetService implements Disposable {
    private final AssetManager assetManager;
    
    public AssetService(FileHandleResolver fileHandleResolver) {
        assetManager = new AssetManager(fileHandleResolver);
        assetManager.setLoader(TiledMap.class, new TmxMapLoader());
        assetManager.setLoader(Skin.class, new FreeTypistSkinLoader(fileHandleResolver));
    }

    public <T> T load(Asset<T> asset){
        assetManager.load(asset.getDescriptor());
        assetManager.finishLoading();
        return assetManager.get(asset.getDescriptor());
    }

    public <T> void queue(Asset<T> asset){
        assetManager.load(asset.getDescriptor());
    }

    public <T> T get(Asset<T> asset){
        return assetManager.get(asset.getDescriptor());
    }

    public boolean update(){
        return assetManager.update();
    }

    public void debugDiagnostics(){
        Gdx.app.debug("AssetService Debug", assetManager.getDiagnostics());
        Gdx.app.error("AssertService Error", assetManager.getDiagnostics());
    }

    @Override
    public void dispose() {
        assetManager.dispose();
    }
    //this method is used to unload assets from memory
    public <T> void unload(Asset<T> asset) {
        this.assetManager.unload(asset.getDescriptor().fileName);
    }
}
