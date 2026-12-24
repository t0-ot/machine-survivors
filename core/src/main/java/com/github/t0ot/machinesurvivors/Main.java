package com.github.t0ot.machinesurvivors;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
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
    private float rectX = 100f, rectY = 100f, rectW = 80f, rectH = 80f;
    private float dt = 0.0f, targetX, targetY;


    @Override
    public void create() {
        shapeRenderer = new ShapeRenderer();
        camera = new OrthographicCamera();
        viewport = new ExtendViewport(1280f,720f, camera);
    }
    //Player movement handler
     private void updatePlayerPos() {
        float dx = 0, dy = 0;
         if (dt > 0.05f)
             dt = 0.05f;
         
         if (Gdx.input.isKeyPressed(Input.Keys.W)) dy = 1;
         if (Gdx.input.isKeyPressed(Input.Keys.S)) dy = -1;
         if (Gdx.input.isKeyPressed(Input.Keys.A)) dx = -1;
         if (Gdx.input.isKeyPressed(Input.Keys.D)) dx = 1;
         
         if (dx == 0 && dy == 0)
             return;
         
         double len = Math.hypot(dx, dy);
         dx /= (float)len;
         dy /= (float)len;
         
         rectX += dx * 600 * dt;
         rectY += dy * 600 * dt;
     }
     
    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, false);
    }

    @Override
    public void render() {
        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);
        dt = Gdx.graphics.getDeltaTime();
        
        targetX = rectX + rectW * 0.5f;
        targetY = rectY + rectH * 0.5f;
        float followSpeed = 6f; // higher = snappier, lower = looser
        float alpha = 1f - (float) Math.exp(-followSpeed * dt);
        
        if (camera != null) {
            camera.update();
            camera.position.x += (targetX - camera.position.x) * alpha;
            camera.position.y += (targetY - camera.position.y) * alpha;
            updatePlayerPos();
            
            shapeRenderer.setProjectionMatrix(camera.combined);
        }
        
        // 1. Draw the grid using ShapeType.Line
        float worldWidth = viewport.getWorldWidth();
        float worldHeight = viewport.getWorldHeight();
        float gridSize = 64f; // Spacing between grid lines

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.DARK_GRAY);

        // Vertical lines (step by gridSize, NOT 1)
        for (float x = 0; x <= worldWidth; x += gridSize) {
            shapeRenderer.line(x, 0, x, worldHeight);
        }
        // Horizontal lines
        for (float y = 0; y <= worldHeight; y += gridSize) {
            shapeRenderer.line(0, y, worldWidth, y);
        }
        shapeRenderer.end();

        // 2. Draw the player using ShapeType.Filled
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
