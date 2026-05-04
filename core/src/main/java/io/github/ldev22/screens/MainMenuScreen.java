package io.github.ldev22.screens;

import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import io.github.ldev22.Main;
import io.github.ldev22.asset.MusicAsset;
import io.github.ldev22.asset.SkinAsset;
import io.github.ldev22.ui.model.MenuViewModel;
import io.github.ldev22.ui.view.MenuView;

public class MainMenuScreen extends ScreenAdapter {
    private final Main game;
    private final Stage stage;
    private final Skin skin;
    private final Viewport uiViewport;
    public MainMenuScreen(Main game){
        this.game = game;
        this.uiViewport = new FitViewport(800f, 450f);
        this.stage = new Stage(uiViewport, game.getBatch());
        this.skin = game.getAssetService().get(SkinAsset.DEFAULT);
    }

    @Override
    public void resize(int width, int height) {
        uiViewport.update(width, height, true);
    }

    @Override
    public void show() {
        this.game.setInputProcessors(stage);
        this.stage.addActor(new MenuView(stage, skin, new MenuViewModel(game, game.getAudioService())));
        this.game.getAudioService().playMusic(MusicAsset.TOWN);
    }

    @Override
    public void hide() {
        this.stage.clear();
    }

    @Override
    public void render(float delta) {
        uiViewport.apply();
        stage.getBatch().setColor(Color.WHITE);
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void dispose() {
        super.dispose();
    }
}
