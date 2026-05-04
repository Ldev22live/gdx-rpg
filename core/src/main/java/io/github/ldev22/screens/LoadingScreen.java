package io.github.ldev22.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Sound;
import io.github.ldev22.Main;
import io.github.ldev22.asset.AssetService;
import io.github.ldev22.asset.AtlasAsset;
import io.github.ldev22.asset.SkinAsset;
import io.github.ldev22.asset.SoundAsset;

public class LoadingScreen extends ScreenAdapter {
    private final Main game;
    private final AssetService assetService;

    public LoadingScreen(Main game, AssetService service) {
        this.game = game;
        this.assetService = service;
    }

    @Override
    public void show() {
        for(AtlasAsset atlas : AtlasAsset.values()){
            assetService.queue(atlas);
        }

        for(SoundAsset sound : SoundAsset.values()){
            assetService.queue(sound);
        }
        assetService.queue(SkinAsset.DEFAULT);
    }

    @Override
    public void render(float delta) {
        if(this.assetService.update()){
            Gdx.app.debug("Loadscreen", "Finished loading");
            createScreen();
            this.game.removeScreen(this);
            this.dispose();
            this.game.setScreen(MainMenuScreen.class);
        }
    }

    private void createScreen() {
        this.game.addScreen(new MainMenuScreen(this.game));
        this.game.addScreen(new GameScreen(this.game));
    }
}
