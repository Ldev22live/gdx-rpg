package io.github.ldev22.ui.model;

import com.badlogic.gdx.math.Vector2;

import java.util.Map;

import io.github.ldev22.Main;

public class GameViewModel extends ViewModel{
    public static final String PLAYER_DAMAGE = "playerDamage";
    private Map.Entry<Vector2, Integer> playerDamage;
    private final Vector2 tmpVec2;
    public GameViewModel(Main game){
        super(game);
        tmpVec2 = new Vector2();
    }

    public void playerDamage(int amount, float x, float y){
        Vector2 position = new Vector2(x, y);
        playerDamage = Map.entry(position, amount);
        this.propertyChangeSupport.firePropertyChange(PLAYER_DAMAGE, null, this.playerDamage);
    }

    public Vector2 toScreenCoords(Vector2 gamePosition) {
        tmpVec2.set(gamePosition);
        game.getViewport().project(tmpVec2);
        return tmpVec2;
    }
}
