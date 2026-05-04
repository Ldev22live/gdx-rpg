package io.github.ldev22.ui.view;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.github.tommyettinger.textra.TypingLabel;

import java.util.Map;

import io.github.ldev22.ui.model.GameViewModel;

public class GameView extends View<GameViewModel> {
    public GameView(Stage stage, Skin skin, GameViewModel viewModel){
        super(stage, skin, viewModel);
    }

    @Override
    protected void setupUI() {

    }

    @Override
    protected void setPropertyChanges() {
        viewModel.onPropertyChange(GameViewModel.PLAYER_DAMAGE, Map.Entry.class, this::showDamage);
    }

    private void showDamage(Map.Entry<Vector2, Integer> damAndPos){
        final Vector2 position = damAndPos.getKey();
        int damage = damAndPos.getValue();

        TypingLabel typingLabel = new TypingLabel("" + damage, skin, "small");
        stage.addActor(typingLabel);
        typingLabel.addAction(
            Actions.parallel(
                Actions.sequence(Actions.delay(1.25f), Actions.removeActor()),
                Actions.forever(Actions.run(() ->{
                    Vector2 stageCoords = toStageCoords(position);
                    typingLabel.setPosition(stageCoords.x, stageCoords.y);
        })
            )
        ));
    }

    private Vector2 toStageCoords(Vector2 gamePosition) {
        Vector2 resultPosition = viewModel.toScreenCoords(gamePosition);
        stage.getViewport().unproject(resultPosition);
        resultPosition.y = stage.getViewport().getWorldHeight() - resultPosition.y;

        return resultPosition;
    }
}
