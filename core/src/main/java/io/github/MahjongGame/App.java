package io.github.MahjongGame;

import java.util.Arrays;
import java.util.function.Supplier;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class App implements ApplicationListener {
    private SpriteBatch batch;

    private Sprite bucketSprite;

    private FitViewport viewport;

    private Texture bucketTexture;
    private Texture boardTexture;

    private int bucketX;
    private int bucketY;

    private Vector2 touchPos;

    private float worldWidth;
    private float worldHeight;

    // divide world width and height by number of squares (8)
    private float squareUnitW;
    private float squareUnitH;

    private float bucketXRounded;
    private float bucketYRounded;

    @Override
    public void create() {
        viewport = new FitViewport(5, 5);

        boardTexture = new Texture("board.png");
        bucketTexture = new Texture("bucket.png");

        bucketSprite = new Sprite(bucketTexture);
        bucketSprite.setSize(squareUnitW, squareUnitH);

        // get world scale
        worldWidth = viewport.getWorldWidth();
        worldHeight = viewport.getWorldHeight();

        bucketXRounded = MathUtils.roundPositive(bucketSprite.getX() / squareUnitW) * squareUnitW;
        bucketYRounded = MathUtils.roundPositive(bucketSprite.getY() / squareUnitH) * squareUnitH;
    
        // divide world width and height by number of squares (8)
        squareUnitW = worldWidth / 8f;
        squareUnitH = worldHeight / 8f;

        batch = new SpriteBatch();

        touchPos = new Vector2();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void render() {
        input();
        logic();
        draw();
    }

    private void input() {
        if (Gdx.input.isTouched()) {
            touchPos.set(Gdx.input.getX(), Gdx.input.getY());
            viewport.unproject(touchPos); // Convert the units to the world units of the viewport
            bucketSprite.setCenterX(touchPos.x);
            bucketSprite.setCenterY(touchPos.y);
        } else {
            bucketSprite.setX(bucketXRounded);
            bucketSprite.setY(bucketYRounded);
        }
    }

    private void logic() {
        // Clamp x to values between 0 and worldWidth
        bucketSprite.setX(MathUtils.clamp(bucketSprite.getX(), 0, worldWidth - bucketSprite.getWidth()));
        bucketSprite.setY(MathUtils.clamp(bucketSprite.getY(), 0, worldHeight - bucketSprite.getHeight()));
    }

    private void clamp(Sprite[] sprite) {
        Arrays.stream(sprite).forEach(a -> {
            a.setX(MathUtils.clamp(a.getX(), 0, viewport.getWorldWidth() - a.getWidth()));
            a.setY(MathUtils.clamp(a.getX(), 0, viewport.getWorldWidth() - a.getHeight()));
        });
    }

    private void draw() {
        ScreenUtils.clear(Color.BLACK);
        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();

        float worldWidth = viewport.getWorldWidth();
        float worldHeight = viewport.getWorldHeight();

        batch.draw(boardTexture, 0, 0, worldWidth, worldHeight);
        bucketSprite.draw(batch);

        batch.end();
    }


    @Override
    public void dispose() {
        batch.dispose();
    }

    @Override
    public void pause() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'pause'");
    }

    @Override
    public void resume() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'resume'");
    }
}
