package com.github.t0ot.machinesurvivors;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;


/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {
    private ShapeRenderer shapeRenderer;
    private OrthographicCamera camera;
    private Viewport viewport;
    
    private final Vector3 pointerWorld = new Vector3();
    private Vector2 rectangleCoords;
    private float rectX = 100f, rectY = 100f, rectW = 80f, rectH = 80f;
    private float dt = 0.0f;

    @Override
    public void create() {
        shapeRenderer = new ShapeRenderer();
        camera = new OrthographicCamera();
        viewport = new ExtendViewport(1280f,720f, camera);
    }
     private void updatePlayerPos() {
         if (dt > 0.05f)
             dt = 0.05f;
         
         if (Gdx.input.isKeyPressed(Input.Keys.W)) {
             rectY += 10;
         }
         if (Gdx.input.isKeyPressed(Input.Keys.S)) {
             rectY -= 10;
         }
         if (Gdx.input.isKeyPressed(Input.Keys.A)) {
             rectX -= 10;
         }
         if (Gdx.input.isKeyPressed(Input.Keys.D)) {
             rectX += 10;
         }
     }
     
    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void render() {
        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);
        dt = Gdx.graphics.getDeltaTime();

        if (camera != null) {
            camera.update();
            updatePlayerPos();
            shapeRenderer.setProjectionMatrix(camera.combined);
        }

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(Color.RED);
        shapeRenderer.rect(rectX, rectY, rectW, rectH);
        shapeRenderer.end();
    }
    
    @Override
    public void dispose() {
        shapeRenderer.dispose();
    }
}
