package progencel.save.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import progencel.save.EncryptHelper;
import progencel.save.HmacHelper;
import progencel.save.SavedDatas;

public class UIPanel {

    private final Skin skin;
    private final Stage stage;
    private final Button button;
    private final Table mainTable;
    private final TextArea textArea;
    private final Table inputTable;

    private String[] stringArr = new String[99];
    private SavedDatas savedDatas = new SavedDatas();

    public UIPanel(AssetManager assetManager) {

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

    private StringBuilder stringBuilder = new StringBuilder();

    private void setThings()
    {
        if(load().string != null)
        {
            stringBuilder.append(load().string);
        }
        button.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                stringBuilder.append(textArea.getText()).append("???");
                savedDatas.string = stringBuilder.toString();
                save(savedDatas);
            }
        });

        stringArr = load().string.split("\\?\\?\\?");

        for (String s : stringArr)
        {
            Label label = new Label(s + "_", skin);
            inputTable.add(label);
        }

    }

    public void save(SavedDatas savedDatas)
    {
        Json json = new Json();
        String jsonText = json.toJson(savedDatas);

        try {
            String encryptText = EncryptHelper.encrypt(jsonText);
            String hmac = HmacHelper.calculate(encryptText);
            String fileContent = encryptText + "::" + hmac;

            FileHandle file = Gdx.files.local("save.json");
            file.writeString(fileContent, false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public SavedDatas load()
    {
        FileHandle file = Gdx.files.local("save.json");
        if(!file.exists())
        {
            return new SavedDatas();
        }

        try {
            String fileContent = file.readString();
            String[] parts = fileContent.split("::");

            if(parts.length != 2)
            {
                Gdx.app.log("SAVE CLASS","Save file looking broken.");
                return new SavedDatas();
            }

            String encryptText = parts[0];
            String savedHmac = parts[1];

            if(!HmacHelper.verify(encryptText, savedHmac))
            {
                Gdx.app.log("SAVE CLASS","Save file was changed, rejected.");
                return new SavedDatas();
            }

            String jsonText = EncryptHelper.deEncrypt(encryptText);
            Json json = new Json();
            return json.fromJson(SavedDatas.class, jsonText);

        } catch (Exception e)
        {
            e.printStackTrace();
            return new SavedDatas();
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
