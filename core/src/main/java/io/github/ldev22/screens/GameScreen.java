package io.github.ldev22.screens;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import io.github.ldev22.Main;
import io.github.ldev22.asset.MapAsset;
import io.github.ldev22.asset.SkinAsset;
import io.github.ldev22.audio.AudioService;
import io.github.ldev22.input.GameControllerState;
import io.github.ldev22.input.KeyboardController;
import io.github.ldev22.services.TiledAshleyConfigurator;
import io.github.ldev22.services.TiledService;
import io.github.ldev22.system.*;
import io.github.ldev22.ui.model.GameViewModel;
import io.github.ldev22.ui.view.GameView;

import java.util.function.Consumer;

/** First screen of the application. Displayed after the application is created. */
public class GameScreen extends ScreenAdapter {
    private final Engine engine;
    private TiledService tiledService;
    private TiledAshleyConfigurator tiledAshleyConfigurator;
    private final KeyboardController keyboardController;
    private final Main game;
    private World physicsWorld;
    private final AudioService audioService;
    private final Stage stage;
    private Viewport uiViewport;
    private final GameViewModel viewModel;
    private final Skin skin;
    public GameScreen(Main game){
        this.game = game;

        // ✅ Create world FIRST
        this.physicsWorld = new World(Vector2.Zero, true);
        this.physicsWorld.setAutoClearForces(false);
        this.uiViewport = new FitViewport(320f, 180f);
        // ✅ Now pass the valid world
        this.tiledService = new TiledService(game.getAssetService(), physicsWorld);
        this.stage = new Stage(uiViewport, game.getBatch());
        this.viewModel = new GameViewModel(game);
        this.skin = game.getAssetService().get(SkinAsset.DEFAULT);

        this.engine = new Engine();
        this.keyboardController = new KeyboardController(GameControllerState.class, this.engine);
        this.audioService = game.getAudioService();
        this.tiledAshleyConfigurator = new TiledAshleyConfigurator(
            this.engine,
            game.getAssetService(),
            this.physicsWorld
        );

        engine.addSystem(new ControllerSystem());
        engine.addSystem(new FsmSystem());
        engine.addSystem(new FacingSystem());
        engine.addSystem(new PhysicsSystem(physicsWorld, 1/60f));
        engine.addSystem(new PhysicMoveSystem());
        engine.addSystem(new AttackSystem(audioService, physicsWorld, viewModel));
        engine.addSystem(new AnimationSystem(game.getAssetService()));
        engine.addSystem(new TriggerSystem(game.getAudioService()));
        engine.addSystem(new CameraSystem(game.getCamera()));
        engine.addSystem(new RenderSystem(game.getBatch(), game.getViewport(), game.getCamera()));
        engine.addSystem(new PhysicDebugRendererSystem(physicsWorld, game.getCamera()));

        //game.getCamera().zoom = 2f;
    }

    @Override
    public void hide() {
        engine.removeAllEntities();
        stage.clear();
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        uiViewport.update(width, height, true);
    }

    @Override
    public void show() {
        game.setInputProcessors(stage, keyboardController);
        keyboardController.setActiveState(GameControllerState.class);
        this.stage.addActor(new GameView(stage, skin, viewModel));
        Consumer<TiledMap> renderConsumer = this.engine.getSystem(RenderSystem.class)::setMap;
        Consumer<TiledMap> cameraConsumer = this.engine.getSystem(CameraSystem.class)::setMap;
        Consumer<TiledMap> audioConsumer = audioService::setMap;
        this.tiledService.setMapChangeConsumer(renderConsumer.andThen(cameraConsumer).andThen(audioConsumer));
        this.tiledService.setLoadObjectConsumer(this.tiledAshleyConfigurator::onLoadObject);
        this.tiledService.setLoadTileConsumer(tiledAshleyConfigurator::onLoadTile);
        this.tiledService.setLoadTriggerConsumer(this.tiledAshleyConfigurator::onLoadTrigger);

        TiledMap tiledMap = this.tiledService.loadMap(MapAsset.MAIN);
        this.tiledService.setMap(tiledMap);
    }

    @Override
    public void render(float delta) {
        delta = Math.min(delta, 1/60f);
        engine.update(delta);

        uiViewport.apply();
        stage.getBatch().setColor(Color.WHITE);
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void dispose() {
        for(EntitySystem system : engine.getSystems()){
            if(system instanceof Disposable){
                ((Disposable) system).dispose();
            }
        }
        this.physicsWorld.dispose();
        stage.dispose();
    }
}
