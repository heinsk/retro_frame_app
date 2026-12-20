package com.marco.retro.scene;

import com.marco.retro.R;
import android.graphics.Bitmap;
import java.util.Locale;

/**
 * Fighting game that plays itself, in the pixel style of 80s arcades. The guard and the golems
 * walk to the left, to the right and across the depth of the floor, and always face each other.
 * It is drawn on a 160x100 grid, so each pixel covers 6x6 on screen.
 */
final class BrawlerScene extends CanvasScene {
    private final String title = string(R.string.scene_brawler).toUpperCase(Locale.getDefault());
    private final String advance = string(R.string.brawler_advance);
    private final String advanceBack = string(R.string.brawler_advance_back);
    private final String scoreLabel = string(R.string.score);
    private static final int WALK = 0, HIT = 1, WAIT = 2, FALL = 3, TRAVEL = 4;
    /** Both fighters are 16 pixels wide; a golem must be this close, in x, to be hit. */
    private static final int SPRITE_W = 16, REACH = 24;
    /** Feet of the fighters can stand on any line of the floor between these two rows. */
    private static final float LANE_MIN = 76, LANE_MAX = 92;
    private static final float GUARD_SPEED = 26, FOE_SPEED = 30, LANE_SPEED = 12, TRAVEL_TIME = 2.4f;
    private static final int SPARKS = 8;
    private static final float SPARK_LIFE = .3f;
    private static final int LIVES = 8;

    private float last = -1;
    private float clock, elapsed, scroll, sparkTime, hurt;
    private int mode = WALK;
    private float foeX = 176, foeLane = 82, guardX = 48, guardLane = 82, laneTarget = 82;
    /** Where each one looks: 1 to the right, -1 to the left; and the direction of the walk through the level. */
    private int guardDir = 1, foeDir = -1, travelDir = 1;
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
        if (foeLane < guardLane && mode != TRAVEL) {                       // the one farther from us is drawn first
            golem();
            guard();
        } else {
            guard();
            golem();
        }
        sparks(dt);
        hud();
    }

    /** Advances the game: walk, meet a golem from any side, exchange blows, defeat it and walk on. */
    private void update(float dt) {
        elapsed += dt;
        clock += dt;
        hurt -= dt;
        if (mode == TRAVEL) {
            scroll += travelDir * 24 * dt;
            guardDir = travelDir;
            guardX += approach(guardX, travelDir > 0 ? 40 : 104, GUARD_SPEED * .8f * dt);
            guardLane += approach(guardLane, laneTarget, LANE_SPEED * dt);
            if (elapsed > TRAVEL_TIME) {
                spawnFoe();
                enter(WALK);
            }
        } else if (mode == WALK) {
            float dx = foeX - guardX;
            foeDir = dx > 0 ? -1 : 1;
            guardDir = dx > 0 ? 1 : -1;
            foeX += foeDir * FOE_SPEED * dt;
            foeLane += approach(foeLane, guardLane, LANE_SPEED * dt);
            if (Math.abs(dx) > REACH) {
                guardX = Math.max(8, Math.min(128, guardX + guardDir * GUARD_SPEED * dt));
            }
            guardLane += approach(guardLane, foeLane, LANE_SPEED * .6f * dt);
            if (Math.abs(foeX - guardX) <= REACH && Math.abs(foeLane - guardLane) <= 3) {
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
            travelDir = random() < .5f ? 1 : -1;
            laneTarget = LANE_MIN + random() * (LANE_MAX - LANE_MIN);
            enter(TRAVEL);
        }
    }

    /** The step, no longer than {@code max}, that moves a value toward its target. */
    private static float approach(float value, float target, float max) {
        float d = target - value;
        return d > max ? max : d < -max ? -max : d;
    }

    /** A golem enters from the side the guard is walking to, or from behind, on any line of the floor. */
    private void spawnFoe() {
        int side = random() < .7f ? travelDir : -travelDir;
        foeX = side > 0 ? 176 : -20;
        foeLane = LANE_MIN + random() * (LANE_MAX - LANE_MIN);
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

    /** Left edge of something drawn at {@code offset} pixels from the front of the guard, mirrored if it looks left. */
    private float front(int x, float offset, float width) {
        return guardDir > 0 ? x + offset : x + SPRITE_W - offset - width;
    }

    private void guard() {
        boolean swinging = mode == HIT && elapsed < .3f;
        boolean walking = mode == TRAVEL || mode == WALK && Math.abs(foeX - guardX) > REACH;
        int step = walking ? (int) (clock * 7) % 2 : 0;
        int x = Math.round(guardX) + (swinging ? 3 * guardDir : 0), y = Math.round(guardLane) - 20;
        box(x + 1, y + 20, 14, 2, 0x73000000);
        sprite(BrawlerSprites.guard()[step], x, y - step, guardDir < 0);
        // The baton: stretched forward while striking, resting upwards otherwise.
        if (swinging) {
            box(front(x, 14, 18), y + 12, 18, 2, 0xFF52607A);
            box(front(x, 29, 4), y + 11, 4, 4, WHITE);
            box(front(x, 26, 6), y + 6, 6, 1, CYAN);
            box(front(x, 31, 3), y + 7, 3, 2, CYAN);
            box(front(x, 34, 2), y + 9, 2, 3, CYAN);
            box(front(x, 33, 2), y + 15, 2, 3, CYAN);
        } else {
            for (int i = 0; i < 11; i++) {
                pixels(front(x, 14 + i * .5f, 2), y + 13 - i - step, 2, 1, 0xFF8C95AB);
            }
        }
    }

    private void golem() {
        if (mode == TRAVEL) {
            return;
        }
        boolean falling = mode == FALL;
        // A defeated golem blinks while it sinks.
        if (falling && (int) (elapsed * 16) % 2 == 1) {
            return;
        }
        int step = mode == WALK ? (int) (clock * 5) % 2 : 0;
        int x = Math.round(foeX) + (hurt > 0 ? -2 * foeDir : 0), top = Math.round(foeLane) - 16;
        box(Math.round(foeX) + 2, top + 15, 13, 2, 0x73000000);
        sprite(BrawlerSprites.golems()[foeKind][step], x, top + (falling ? Math.round(elapsed * 14) : 0), foeDir > 0);
    }

    /** Draws a sprite without smoothing, one sprite pixel per grid pixel. */
    private void sprite(Bitmap image, int x, int y, boolean mirrored) {
        g.save();
        g.translate(x, y);
        if (mirrored) {
            g.translate(image.getWidth(), 0);
            g.scale(-1, 1);
        }
        oval.set(0, 0, image.getWidth(), image.getHeight());
        g.drawBitmap(image, null, oval, base(WHITE));
        g.restore();
    }

    private void sparks(float dt) {
        if (sparkTime <= 0) {
            return;
        }
        float spread = (SPARK_LIFE - sparkTime) * 40;
        for (int i = 0; i < SPARKS; i++) {
            pixels(foeX + 2 + cos(i * .785f) * spread, foeLane - 12 + sin(i * .785f) * spread, 2, 2,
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
        if (mode == TRAVEL && clock % .8f < .5f) {
            if (travelDir > 0) {
                text(advance, 132, 48, WHITE, 4.5f);
            } else {
                text(advanceBack, 4, 48, WHITE, 4.5f);
            }
        }
    }
}
