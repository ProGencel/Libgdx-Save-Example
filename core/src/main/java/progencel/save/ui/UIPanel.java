package progencel.save.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class UIPanel {

    private final Skin skin;
    private final Stage stage;
    private final Button button;
    private final Table mainTable;
    private final TextArea textArea;
    private Preferences prefs;
    private final Table inputTable;

    private String[] stringArr = new String[99];

    public UIPanel(AssetManager assetManager) {
        prefs = Gdx.app.getPreferences("labels");

        this.skin = assetManager.get("ui/quantum-horizon-ui.json");
        stage = new Stage(new ExtendViewport(800,400));
        button = new TextButton("Save",skin);
        textArea = new TextArea("",skin);
        mainTable = new Table();
        inputTable = new Table();
        mainTable.setFillParent(true);
        mainTable.add(button);
        mainTable.add(textArea).height(40);

        inputTable.setFillParent(true);
        inputTable.align(Align.topLeft);
        stage.addActor(mainTable);
        stage.addActor(inputTable);

        setThings();
        //stage.setDebugAll(true);
    }

    private void setThings()
    {
        button.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                prefs.putString("label", prefs.getString("label") + textArea.getText() + "???");
                prefs.flush();
            }
        });

        stringArr = prefs.getString("label").split("\\?\\?\\?");

        for (String s : stringArr)
        {
            Label label = new Label(s + "_", skin);
            inputTable.add(label);
        }

    }

    public void render()
    {
        stage.act();
        stage.draw();
    }

    public void resize(int width, int height)
    {
        stage.getViewport().update(width, height,true);
    }

    public void dispose()
    {
        stage.dispose();
    }

    public Stage getStage() {
        return stage;
    }
}
