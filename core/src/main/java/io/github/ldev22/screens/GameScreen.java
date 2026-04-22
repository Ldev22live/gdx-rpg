package io.github.ldev22.screens;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.Disposable;
import io.github.ldev22.Main;
import io.github.ldev22.asset.MapAsset;
import io.github.ldev22.audio.AudioService;
import io.github.ldev22.input.GameControllerState;
import io.github.ldev22.input.KeyboardController;
import io.github.ldev22.services.TiledAshleyConfigurator;
import io.github.ldev22.services.TiledService;
import io.github.ldev22.system.*;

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
    public GameScreen(Main game){
        this.game = game;

        // ✅ Create world FIRST
        this.physicsWorld = new World(Vector2.Zero, true);
        this.physicsWorld.setAutoClearForces(false);

        // ✅ Now pass the valid world
        this.tiledService = new TiledService(game.getAssetService(), physicsWorld);

        this.engine = new Engine();
        this.keyboardController = new KeyboardController(GameControllerState.class, this.engine);
        this.audioService = game.getAudioService();
        this.tiledAshleyConfigurator = new TiledAshleyConfigurator(
            this.engine,
            game.getAssetService(),
            this.physicsWorld
        );

        engine.addSystem(new ControllerSystem(game.getAudioService()));
        engine.addSystem(new FsmSystem());
        engine.addSystem(new FacingSystem());
        engine.addSystem(new PhysicsSystem(physicsWorld, 1/60f));
        engine.addSystem(new PhysicMoveSystem());
        engine.addSystem(new AnimationSystem(game.getAssetService()));
        engine.addSystem(new CameraSystem(game.getCamera()));
        engine.addSystem(new RenderSystem(game.getBatch(), game.getViewport(), game.getCamera()));
        engine.addSystem(new PhysicDebugRendererSystem(physicsWorld, game.getCamera()));

        //game.getCamera().zoom = 2f;
    }

    @Override
    public void hide() {
        engine.removeAllEntities();
    }

    @Override
    public void show() {
        game.setInputProcessors(keyboardController);
        keyboardController.setActiveState(GameControllerState.class);

        Consumer<TiledMap> renderConsumer = this.engine.getSystem(RenderSystem.class)::setMap;
        Consumer<TiledMap> cameraConsumer = this.engine.getSystem(CameraSystem.class)::setMap;
        Consumer<TiledMap> audioConsumer = audioService::setMap;
        this.tiledService.setMapChangeConsumer(renderConsumer.andThen(cameraConsumer).andThen(audioConsumer));
        this.tiledService.setLoadObjectConsumer(this.tiledAshleyConfigurator::onLoadObject);
        this.tiledService.setLoadTileConsumer(tiledAshleyConfigurator::onLoadTile);
        TiledMap tiledMap = this.tiledService.loadMap(MapAsset.MAIN);
        this.tiledService.setMap(tiledMap);
    }

    @Override
    public void render(float delta) {
        engine.update(delta);
    }

    @Override
    public void dispose() {
        for(EntitySystem system : engine.getSystems()){
            if(system instanceof Disposable){
                ((Disposable) system).dispose();
            }
        }
        this.physicsWorld.dispose();
    }
}
