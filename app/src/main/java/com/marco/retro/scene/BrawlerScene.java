package com.marco.retro.scene;

import com.marco.retro.R;
import android.graphics.Bitmap;
import java.util.Locale;

/**
 * Side-scrolling fighting game that plays itself, in the pixel style of 80s
 * arcades. It is drawn on a 160x100 grid, so each pixel covers 6x6 on screen.
 */
final class BrawlerScene extends CanvasScene {
    private final String title = string(R.string.scene_brawler).toUpperCase(Locale.getDefault());
    private final String advance = string(R.string.brawler_advance);
    private final String scoreLabel = string(R.string.score);
    private static final int WALK = 0, HIT = 1, WAIT = 2, FALL = 3;
    private static final int SPARKS = 8;
    private static final float SPARK_LIFE = .3f;
    private static final int LIVES = 8;

    private float last = -1;
    private float clock, elapsed, scroll, sparkTime, hurt;
    private int mode = WALK;
    private float foeX = 176;
    private int foeLife = 3, foeKind, defeated;
    private boolean landed;
    private int health = LIVES, score;
    private String scoreText = scoreLabel + " 000000";

    BrawlerScene() {
        super(6f);
    }

    @Override
    void render(float t) {
        float dt = last < 0 || t < last ? .04f : Math.min(.1f, t - last);
        last = t;
        update(dt);
        sky();
        ruins();
        floor();
        guard();
        golem();
        sparks(dt);
        hud();
    }

    /** Advances the game: walk, exchange blows, defeat the golem and repeat. */
    private void update(float dt) {
        elapsed += dt;
        clock += dt;
        hurt -= dt;
        if (mode == WALK) {
            scroll += 24 * dt;
            foeX -= 38 * dt;
            if (foeX <= 72) {
                enter(HIT);
            }
        } else if (mode == HIT) {
            if (elapsed > .18f && !landed) {
                strike();
            }
            if (elapsed > .45f) {
                enter(foeLife <= 0 ? FALL : WAIT);
            }
        } else if (mode == WAIT) {
            if (elapsed > .3f) {
                enter(HIT);
                if (random() < .3f) {
                    health = health <= 1 ? LIVES : health - 1;
                }
            }
        } else if (elapsed > .6f) {
            defeated++;
            foeKind = defeated % 3;
            foeLife = 3;
            foeX = 176;
            enter(WALK);
        }
    }

    private void enter(int next) {
        mode = next;
        elapsed = 0;
        landed = false;
    }

    private void strike() {
        landed = true;
        foeLife--;
        hurt = .12f;
        sparkTime = SPARK_LIFE;
        score = (score + (foeLife <= 0 ? 250 : 50)) % 1000000;
        scoreText = scoreLabel + " " + String.valueOf(1000000 + score).substring(1);
    }

    /** Rectangle snapped to the pixel grid. */
    private void pixels(float x, float y, float w, float h, int color) {
        box(Math.round(x), Math.round(y), w, h, color);
    }

    private void sky() {
        box(0, 0, 160, 30, 0xFF160430);
        box(0, 30, 160, 14, 0xFF2B0A4E);
        box(0, 44, 160, 14, 0xFF4A1266);
        for (int i = 0; i < 30; i++) {
            box((i * 47) % 160, (i * 29) % 34, 1, 1, 0xFFCFD8FF);
        }
        for (int y = -11; y <= 11; y++) {
            int half = (int) Math.sqrt(121 - y * y);
            if (y <= 2 || y % 3 != 0) {
                box(122 - half, 22 + y, half * 2, 1, y < 0 ? YEL : 0xFFFF8A3C);
            }
        }
    }

    private void ruins() {
        for (int i = 0; i < 5; i++) {
            float x = ((i * 44 - scroll * .35f) % 220 + 220) % 220 - 30;
            int height = 18 + (i * 13) % 14;
            pixels(x, 58 - height, 10, height, 0xFF24104A);
            pixels(x - 2, 58 - height, 14, 3, 0xFF6B47B5);
            for (int y = 58 - height + 6; y < 56; y += 6) {
                pixels(x + 4, y, 2, 3, YEL);
            }
        }
    }

    private void floor() {
        box(0, 58, 160, 42, 0xFF3A1A5C);
        box(0, 58, 160, 1, PINK);
        for (int row = 0; row < 5; row++) {
            int y = 60 + row * 8;
            box(0, y + 7, 160, 1, 0xFF1D0B36);
            for (int i = 0; i < 10; i++) {
                pixels(((i * 20 + row % 2 * 10 - scroll) % 200 + 200) % 200 - 20, y, 1, 7, 0xFF1D0B36);
            }
        }
    }

    private void guard() {
        boolean swinging = mode == HIT && elapsed < .3f;
        int step = mode == WALK ? (int) (clock * 7) % 2 : 0;
        int x = swinging ? 51 : 48, y = 62;
        box(x + 1, y + 20, 14, 2, 0x73000000);
        sprite(BrawlerSprites.guard()[step], x, y - step);
        // The baton: stretched forward while striking, resting upwards otherwise.
        if (swinging) {
            box(x + 14, y + 12, 18, 2, 0xFF52607A);
            box(x + 29, y + 11, 4, 4, WHITE);
            box(x + 26, y + 6, 6, 1, CYAN);
            box(x + 31, y + 7, 3, 2, CYAN);
            box(x + 34, y + 9, 2, 3, CYAN);
            box(x + 33, y + 15, 2, 3, CYAN);
        } else {
            for (int i = 0; i < 11; i++) {
                pixels(x + 14 + i * .5f, y + 13 - i - step, 2, 1, 0xFF8C95AB);
            }
        }
    }

    private void golem() {
        boolean falling = mode == FALL;
        // A defeated golem blinks while it sinks.
        if (falling && (int) (elapsed * 16) % 2 == 1) {
            return;
        }
        int step = mode == WALK ? (int) (clock * 5) % 2 : 0;
        box(Math.round(foeX) + 2, 81, 13, 2, 0x73000000);
        sprite(BrawlerSprites.golems()[foeKind][step], Math.round(foeX) + (hurt > 0 ? 2 : 0),
                66 + (falling ? Math.round(elapsed * 14) : 0));
    }

    /** Draws a sprite without smoothing, one sprite pixel per grid pixel. */
    private void sprite(Bitmap image, int x, int y) {
        oval.set(x, y, x + image.getWidth(), y + image.getHeight());
        g.drawBitmap(image, null, oval, base(WHITE));
    }

    private void sparks(float dt) {
        if (sparkTime <= 0) {
            return;
        }
        float spread = (SPARK_LIFE - sparkTime) * 40;
        for (int i = 0; i < SPARKS; i++) {
            pixels(foeX + 2 + cos(i * .785f) * spread, 70 + sin(i * .785f) * spread, 2, 2,
                    sparkTime > .15f ? WHITE : YEL);
        }
        sparkTime -= dt;
    }

    private void hud() {
        text(title, 4, 7, CYAN, 4.5f);
        for (int i = 0; i < LIVES; i++) {
            box(4 + i * 5, 9, 4, 5, i < health ? PINK : 0xFF3A1650);
        }
        text(scoreText, 62, 7, YEL, 4.5f);
        if (mode == WALK && clock % .8f < .5f) {
            text(advance, 132, 48, WHITE, 4.5f);
        }
    }
}
