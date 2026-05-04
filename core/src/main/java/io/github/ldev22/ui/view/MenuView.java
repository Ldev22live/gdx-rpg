package io.github.ldev22.ui.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ProgressBar;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import io.github.ldev22.ui.model.MenuViewModel;

public class MenuView extends View<MenuViewModel>{
    private final Image selectionImage;
    private Group selectedItem;

    public MenuView(Stage stage, Skin skin, MenuViewModel viewModel){
        super(stage, skin, viewModel);

        this.selectionImage = new Image(skin, "selection");
        this.selectionImage.setTouchable(Touchable.disabled);

        this.selectedItem = findActor(MenuOptions.START_GAME.name());
        selectMenuItem(this.selectedItem);
        stage.setDebugAll(true);
    }

    private void selectMenuItem(Group menuItem) {
        if(selectionImage.getParent() != null){
            selectionImage.getParent().removeActor(selectionImage);
        }

        this.selectedItem = menuItem;
        float extraSize = 7f;
        float halfExtraSize = extraSize / 2f;
        float resizeTime = 0.2f;
        menuItem.addActor(selectionImage);
        selectionImage.setPosition(-halfExtraSize, -halfExtraSize);
        selectionImage.setSize(menuItem.getWidth() + extraSize, menuItem.getHeight() + extraSize);
        selectionImage.clearActions();
        selectionImage.addAction(Actions.forever(Actions.sequence(
            Actions.parallel(
                Actions.sizeBy(extraSize, extraSize, resizeTime, Interpolation.linear),
                Actions.moveBy(-halfExtraSize, -halfExtraSize, resizeTime, Interpolation.linear)
            ),
            Actions.parallel(
                Actions.sizeBy(-extraSize, -extraSize, resizeTime, Interpolation.linear),
                Actions.moveBy(halfExtraSize, halfExtraSize, resizeTime, Interpolation.linear)
            )
        )));
    }

    @Override
    protected void setupUI() {
        setFillParent(true);

        Image image = new Image(skin, "banner");
        add(image).row();

        Table contentTable = new Table();
        contentTable.setBackground(skin.getDrawable("frame"));
        contentTable.padLeft(40.0f);
        contentTable.padRight(40.0f);
        contentTable.padTop(25.0f);
        contentTable.padBottom(20.0f);

        TextButton textButton = new TextButton("Start Game", skin);
        textButton.setName(MenuOptions.START_GAME.name());
        onClick(textButton, viewModel::startGame);
        onEnter(textButton, this::selectMenuItem);
        contentTable.add(textButton);

        contentTable.row();

        Slider musicSlider = setupVolumeSlider(contentTable, "Music Volume", MenuOptions.MUSIC_VOLUME);
        onChange(musicSlider, slider -> viewModel.setMusicVolume(slider.getValue()));
        musicSlider.setValue(viewModel.getMusicVolume());

        Slider soundSlider = setupVolumeSlider(contentTable, "Sound Volume", MenuOptions.SOUND_VOLUME);
        onChange(soundSlider, slider -> viewModel.setSoundVolume(slider.getValue()));
        soundSlider.setValue(viewModel.getSoundVolume());
        textButton = new TextButton("Quit Game", skin);
        textButton.setName(MenuOptions.QUIT_GAME.name());
        onEnter(textButton, this::selectMenuItem);
        onClick(textButton, viewModel::quitGame);
        contentTable.add(textButton).padTop(10.0f);
        add(contentTable).row();


    }

    private Slider setupVolumeSlider(Table contentTable, String title, MenuOptions menuOptions) {
        Table table = new Table();
        table.setName(menuOptions.name());
        Label label = new Label(title, skin);
        label.setColor(skin.getColor("sand"));
        table.add(label).row();

        Slider slider = new Slider(0, 1f, 0.05f, false, skin);
        table.add(slider);
        contentTable.add(table).padTop(10.0f).row();
        onEnter(slider, enteredSlider -> selectMenuItem(table));
        return slider;
    }

    private enum MenuOptions{
        START_GAME,
        MUSIC_VOLUME,
        SOUND_VOLUME,
        QUIT_GAME
    }
}
