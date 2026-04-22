package io.github.ldev22;

import com.badlogic.gdx.*;
import com.badlogic.gdx.assets.loaders.resolvers.InternalFileHandleResolver;
import com.badlogic.gdx.graphics.FPSLogger;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.profiling.GLProfiler;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.ldev22.asset.AssetService;
import io.github.ldev22.audio.AudioService;
import io.github.ldev22.screens.GameScreen;
import io.github.ldev22.screens.LoadingScreen;

import java.util.HashMap;
import java.util.Map;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends Game {
    public static final float WORLD_WIDTH = 16f;
    public static final float WORLD_HEIGHT = 9f;

    //define unit scale constant for tile size
    public static final float UNIT_SCALE = 1f / 16f;
    private Batch batch;
    private OrthographicCamera camera;
    //the view port is the area that is visible to the user
    //it defines the coordinate system and the size of the screen
    //it also handles the aspect ratio of the screen
    //rendering is done in screen coordinates
    //viewport helps maintain consistent scaling across different screen sizes
    private Viewport viewport;
    private AssetService assetService;
    //add glprofiler for debugging gpu calls and memory usage
    private GLProfiler glProfiler;
    private FPSLogger fpsLogger;
    private InputMultiplexer inputMultiplexer;
    //screen cache system which allows screen management and cycling of screen
    //this is useful for switching between screens without having to create new instances
    private final Map<Class<? extends Screen>, Screen> screenCache = new HashMap<>();
    private AudioService audioService;
    @Override
    public void create() {
        Gdx.app.setLogLevel(Application.LOG_DEBUG);
        this.inputMultiplexer = new InputMultiplexer();
        Gdx.input.setInputProcessor(this.inputMultiplexer);
        //allows you to batch together multiple sprites into a single draw call
        //draw call = a call to the GPU to draw something
        this.batch = new SpriteBatch();
        this.camera = new OrthographicCamera();
        this.viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);

        //initialize glprofiler
        this.glProfiler = new GLProfiler(Gdx.graphics);
        this.glProfiler.enable();

        this.fpsLogger = new FPSLogger();
        assetService = new AssetService(new InternalFileHandleResolver());
        this.audioService = new AudioService(assetService);
        addScreen(new LoadingScreen(this, assetService));
        setScreen(LoadingScreen.class);
    }

    @Override
    public void render() {
        glProfiler.reset();
        //clear screen
        Gdx.gl.glClearColor(1,1,1,1);
        //clear color buffer
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        super.render();

        Gdx.graphics.setTitle("GDX RPG " + glProfiler.getDrawCalls());
        fpsLogger.log();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        super.resize(width, height);
    }

    public void addScreen(Screen screen){
        screenCache.put(screen.getClass(), screen);
    }

    public void setScreen(Class<? extends Screen> screenClass){
        Screen screen = screenCache.get(screenClass);
        if(screen == null){
            throw new GdxRuntimeException("No screen with class " + screenClass + " found in the screen cache");
        }
        super.setScreen(screen);
    }

    @Override
    public void dispose() {
        batch.dispose();
        screenCache.values().forEach(Screen::dispose);
        screenCache.clear();
        assetService.dispose();
        assetService.debugDiagnostics();
        super.dispose();
    }

    public Batch getBatch() {
        return batch;
    }

    public AssetService getAssetService() {
        return assetService;
    }

    public Viewport getViewport() {
        return viewport;
    }

    public OrthographicCamera getCamera() {
        return camera;
    }

    public void setInputProcessors(InputProcessor ... processors) {
        this.inputMultiplexer.clear();
        if(processors == null) return;
        for (InputProcessor processor : processors) {
            this.inputMultiplexer.addProcessor(processor);
        }
    }
    public AudioService getAudioService() {
        return audioService;
    }

    public void removeScreen(Screen loadingScreen) {
        screenCache.remove(loadingScreen.getClass());
    }
}
