package progencel.save;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.ScreenUtils;
import progencel.save.ui.UIPanel;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends Game {

    private AssetManager assetManager;
    private UIPanel uiPanel;

    @Override
    public void create() {
        assetManager = new AssetManager();
        loadAssets();
        uiPanel = new UIPanel(assetManager);
        Gdx.input.setInputProcessor(uiPanel.getStage());

    }

    private void loadAssets()
    {
        assetManager.load("ui/quantum-horizon-ui.json", Skin.class);
        assetManager.finishLoading();
    }

    @Override
    public void render()
    {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        uiPanel.render();
    }

    @Override
    public void resize(int width, int height)
    {
        uiPanel.resize(width, height);
    }

    @Override
    public void dispose()
    {
        uiPanel.dispose();
    }
}
