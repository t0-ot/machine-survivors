package com.github.t0ot.machinesurvivors;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

public class Main extends ApplicationAdapter {
    private ShapeRenderer shapeRenderer;
    private OrthographicCamera camera;
    private Viewport viewport;

    private final Vector3 pointerWorld = new Vector3();
    private float rectX = 100f, rectY = 100f, rectW = 80f, rectH = 80f;
    private float targetX, targetY;
    private final float orbitRadius = 80f;
    private final float tipLength = 25f;
    private final float triangleHalfWidth = 25f;
    private final Vector2 triangleTip = new Vector2(), triangleLeft = new Vector2(), triangleRight = new Vector2();

    private static final int MAX_BULLETS = 256;
    private final boolean[] bulletActive = new boolean[MAX_BULLETS];
    private final float[] bulletX = new float[MAX_BULLETS];
    private final float[] bulletY = new float[MAX_BULLETS];
    private final float[] bulletVx = new float[MAX_BULLETS];
    private final float[] bulletVy = new float[MAX_BULLETS];
    private final float[] bulletLife = new float[MAX_BULLETS];

    private final float bulletSpeed = 1100f;
    private final float fireCooldown = 0.14f;
    private final float bulletRadius = 8f;
    private float fireTimer = 0f;

    @Override
    public void create() {
        shapeRenderer = new ShapeRenderer();
        camera = new OrthographicCamera();
        viewport = new ExtendViewport(1280f, 720f, camera);
    }

    private void updatePlayerPos(float frameDt) {
        float dx = 0f, dy = 0f;

        if (Gdx.input.isKeyPressed(Input.Keys.W)) dy = 1f;
        if (Gdx.input.isKeyPressed(Input.Keys.S)) dy = -1f;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) dx = -1f;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) dx = 1f;

        if (dx == 0f && dy == 0f) return;

        double len = Math.hypot(dx, dy);
        dx /= (float) len;
        dy /= (float) len;

        rectX += dx * 600f * frameDt;
        rectY += dy * 600f * frameDt;
    }

    private void tryFireBullet(float spawnX, float spawnY, float dirX, float dirY) {
        if (fireTimer > 0f) return;

        for (int i = 0; i < MAX_BULLETS; i++) {
            if (!bulletActive[i]) {
                bulletActive[i] = true;
                bulletX[i] = spawnX;
                bulletY[i] = spawnY;
                bulletVx[i] = dirX * bulletSpeed;
                bulletVy[i] = dirY * bulletSpeed;
                bulletLife[i] = 1.5f;
                Rumble.rumble(4f, 1f);
                fireTimer = fireCooldown;
                return;
            }
        }
    }

    private void updateBullets(float frameDt) {
        if (fireTimer > 0f) {
            fireTimer -= frameDt;
        }

        for (int i = 0; i < MAX_BULLETS; i++) {
            if (!bulletActive[i]) continue;

            bulletX[i] += bulletVx[i] * frameDt;
            bulletY[i] += bulletVy[i] * frameDt;
            bulletLife[i] -= frameDt;

            if (bulletLife[i] <= 0f) {
                bulletActive[i] = false;
            }
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, false);
    }

    @Override
    public void render() {
        float frameDt = Math.min(Gdx.graphics.getDeltaTime(), 0.05f);
        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);

        updatePlayerPos(frameDt);
        updateBullets(frameDt);

        targetX = rectX + rectW * 0.5f;
        targetY = rectY + rectH * 0.5f;

        if (camera != null) {
            float followSpeed = 6f;
            float alpha = 1f - (float) Math.exp(-followSpeed * frameDt);
            camera.position.x += (targetX - camera.position.x) * alpha;
            camera.position.y += (targetY - camera.position.y) * alpha;
            camera.update();

            pointerWorld.set(Gdx.input.getX(), Gdx.input.getY(), 0f);
            viewport.unproject(pointerWorld);
        }

        float angle = (float) Math.atan2(pointerWorld.y - targetY, pointerWorld.x - targetX);
        float dirX = (float) Math.cos(angle);
        float dirY = (float) Math.sin(angle);
        float perpX = -dirY;
        float perpY = dirX;
        float baseX = targetX + dirX * orbitRadius;
        float baseY = targetY + dirY * orbitRadius;

        triangleTip.x = baseX + dirX * tipLength;
        triangleTip.y = baseY + dirY * tipLength;
        if (Gdx.input.isButtonPressed(Input.Buttons.LEFT)) {
            tryFireBullet(triangleTip.x, triangleTip.y, dirX, dirY);
        }

        // Apply temporary rumble offset only for rendering
        float baseCamX = camera.position.x;
        float baseCamY = camera.position.y;
        float baseCamZ = camera.position.z;

        if (Rumble.getRumbleTimeLeft() > 0f) {
            Vector3 shake = Rumble.tick(frameDt);
            camera.position.x += shake.x;
            camera.position.y += shake.y;
            camera.update();
        }

        shapeRenderer.setProjectionMatrix(camera.combined);

        // 1. Draw the grid using ShapeType.Line
        float worldWidth = viewport.getWorldWidth();
        float worldHeight = viewport.getWorldHeight();
        float gridSize = 64f;

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.DARK_GRAY);
        for (float x = 0; x <= worldWidth; x += gridSize) {
            shapeRenderer.line(x, 0, x, worldHeight);
        }
        for (float y = 0; y <= worldHeight; y += gridSize) {
            shapeRenderer.line(0, y, worldWidth, y);
        }
        shapeRenderer.end();

        // 2. Draw player, bullets, and aim triangle
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(Color.RED);
        shapeRenderer.rect(rectX, rectY, rectW, rectH);

        shapeRenderer.setColor(Color.YELLOW);
        for (int i = 0; i < MAX_BULLETS; i++) {
            if (bulletActive[i]) {
                shapeRenderer.circle(bulletX[i], bulletY[i], bulletRadius);
            }
        }

        triangleLeft.x = baseX + perpX * triangleHalfWidth;
        triangleLeft.y = baseY + perpY * triangleHalfWidth;
        triangleRight.x = baseX - perpX * triangleHalfWidth;
        triangleRight.y = baseY - perpY * triangleHalfWidth;
        shapeRenderer.triangle(
            triangleLeft.x, triangleLeft.y,
            triangleTip.x, triangleTip.y,
            triangleRight.x, triangleRight.y
        );
        shapeRenderer.end();

        // Restore clean camera anchor so lerp and aiming stay drift-free
        camera.position.set(baseCamX, baseCamY, baseCamZ);
        camera.update();
    }

    @Override
    public void dispose() {
        shapeRenderer.dispose();
    }
}