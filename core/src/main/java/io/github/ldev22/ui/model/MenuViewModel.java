package io.github.ldev22.ui.model;

import com.badlogic.gdx.Gdx;

import io.github.ldev22.Main;
import io.github.ldev22.audio.AudioService;
import io.github.ldev22.screens.GameScreen;

public class MenuViewModel extends ViewModel{
    private final AudioService audioService;

    public MenuViewModel(Main game, AudioService audioService){
        super(game);
        this.audioService = game.getAudioService();
    }

    public float getMusicVolume(){
        return this.audioService.getMusicVolume();
    }

    public float getSoundVolume(){
        return this.audioService.getSoundVolume();
    }

    public void setMusicVolume(float volume){
        this.audioService.setMusicVolume(volume);
    }

    public void setSoundVolume(float volume){
        this.audioService.setSoundVolume(volume);
    }

    public void startGame(){
        this.game.setScreen(GameScreen.class);
    }

    public void quitGame(){
        Gdx.app.exit();
    }
}
