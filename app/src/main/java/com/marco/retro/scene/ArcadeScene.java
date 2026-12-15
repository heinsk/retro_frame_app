package com.marco.retro.scene;

import com.marco.retro.R;
/** A space arcade game that plays itself. All sprites are original designs. */
final class ArcadeScene extends CanvasScene {
    private final String scoreLabel = string(R.string.score);
    private static final int COLUMNS = 8;
    private static final int ROWS = 3;
    private static final int FOES = COLUMNS * ROWS;
    private static final int STARS = 70;
    private static final int PARTICLES = 14;
    private static final float PARTICLE_LIFE = .5f;
    private static final int BACKGROUND = 0xFF0A0320;
    private static final int HULL = 0xFF1B0B3A;
    private static final int SHIP_HULL = 0xFF14224A;
    private static final int[] ROW_COLORS = {PINK, YEL, CYAN};

    private final float[][] stars = new float[STARS][3];
    private final boolean[] alive = new boolean[FOES];
    // Reused outlines, so that no arrays are allocated per frame.
    private final float[] body = new float[10];
    private final float[] wing = new float[6];
    private final float[] ship = new float[14];
    private float shipX = 320;
    private float shotX, shotY = -1;
    private float bombX, bombY = -1;
    private float cooldown;
    private float burstX, burstY, burstTime;
    private int burstColor;
    private float last = -1;
    private int target = -1;
    private int left;
    private int score;
    private String scoreText = scoreLabel + " 00000";

    ArcadeScene() {
        for (float[] star : stars) {
            star[0] = random() * 640;
            star[1] = random() * 400;
            star[2] = random();
        }
        newWave();
    }

    private void newWave() {
        for (int i = 0; i < FOES; i++) {
            alive[i] = true;
        }
        left = FOES;
        target = -1;
    }

    private float foeX(int i, float t) {
        return 138 + (i % COLUMNS) * 52 + sin(t * .8f) * 70;
    }

    private float foeY(int i, float t) {
        return 70 + (i / COLUMNS) * 42 + sin(t * 3 + (i % COLUMNS) * .7f) * 4;
    }

    @Override
    void render(float t) {
        float dt = last < 0 || t < last ? .04f : Math.min(.1f, t - last);
        last = t;
        backdrop(t, dt);
        play(t, dt);
        for (int i = 0; i < FOES; i++) {
            if (alive[i]) {
                foe(foeX(i, t), foeY(i, t), ROW_COLORS[i / COLUMNS], sin(t * 5 + i % COLUMNS) > 0 ? 5 : 0);
            }
        }
        burst(dt);
        player();
        text(scoreText, 16, 44, CYAN, 16);
    }

    private void backdrop(float t, float dt) {
        box(0, 0, 640, 400, BACKGROUND);
        for (float[] star : stars) {
            star[1] = (star[1] + dt * (12 + star[2] * 40)) % 400;
            box(star[0], star[1], 2, 2, star[2] > .6f ? 0xFFDDFFFF : 0xFF5A4A8A);
        }
        for (int i = -8; i <= 8; i++) {
            seg(320 + i * 40, 340, 320 + i * 110, 400, withAlpha(.35f, PINK), 1);
        }
        for (int i = 0; i < 5; i++) {
            float z = (i + (t * .6f) % 1) / 5, y = 340 + 60 * z * z;
            seg(0, y, 640, y, withAlpha(.35f, PINK), 1);
        }
    }

    /** Moves the ship and the shots and resolves hits. */
    private void play(float t, float dt) {
        if (left == 0) {
            newWave();
        }
        if (target < 0 || !alive[target]) {
            target = rnd.nextInt(FOES);
            while (!alive[target]) {
                target = (target + 1) % FOES;
            }
        }
        float wanted = foeX(target, t) + cos(t * .8f) * 14;
        shipX += Math.max(-190 * dt, Math.min(190 * dt, wanted - shipX));
        cooldown -= dt;
        if (shotY < 0 && cooldown <= 0 && Math.abs(shipX - wanted) < 12) {
            shotX = shipX;
            shotY = 335;
            cooldown = .35f;
        }
        if (shotY >= 0) {
            shotY -= 430 * dt;
            box(shotX - 2, shotY, 4, 14, WHITE);
            hit(t);
        }
        if (bombY < 0 && random() < dt * 1.2f) {
            int i = rnd.nextInt(FOES);
            if (alive[i]) {
                bombX = foeX(i, t);
                bombY = foeY(i, t) + 14;
            }
        }
        if (bombY >= 0) {
            bombY += 170 * dt;
            box(bombX - 2, bombY, 4, 10, PINK);
            if (bombY > 400 || (bombY > 336 && Math.abs(bombX - shipX) < 24)) {
                bombY = -1;
            }
        }
    }

    private void hit(float t) {
        for (int i = 0; i < FOES; i++) {
            if (alive[i] && Math.abs(shotX - foeX(i, t)) < 17 && Math.abs(shotY - foeY(i, t)) < 14) {
                alive[i] = false;
                left--;
                score = (score + 10 * (ROWS - i / COLUMNS)) % 100000;
                scoreText = scoreLabel + " " + String.valueOf(100000 + score).substring(1);
                burstX = foeX(i, t);
                burstY = foeY(i, t);
                burstColor = ROW_COLORS[i / COLUMNS];
                burstTime = PARTICLE_LIFE;
                shotY = -1;
                return;
            }
        }
    }

    private void foe(float x, float y, int color, float flap) {
        set(body, x, y - 13, x + 15, y - 3, x + 9, y + 9, x - 9, y + 9, x - 15, y - 3);
        poly(HULL, body);
        outline(color, 2, body);
        set(wing, x - 9, y + 9, x - 13 - flap, y + 17, x - 4, y + 9);
        poly(color, wing);
        set(wing, x + 9, y + 9, x + 13 + flap, y + 17, x + 4, y + 9);
        poly(color, wing);
        box(x - 6, y - 3, 12, 4, color);
    }

    private void burst(float dt) {
        if (burstTime <= 0) {
            return;
        }
        float spread = (PARTICLE_LIFE - burstTime) * 90;
        for (int i = 0; i < PARTICLES; i++) {
            box(burstX + cos(i * .45f) * spread, burstY + sin(i * .45f) * spread, 3, 3, burstColor);
        }
        burstTime -= dt;
    }

    private void player() {
        set(ship, shipX, 330, shipX + 10, 350, shipX + 26, 366, shipX + 8, 362, shipX - 8, 362,
                shipX - 26, 366, shipX - 10, 350);
        poly(SHIP_HULL, ship);
        outline(CYAN, 2, ship);
        box(shipX - 3, 344, 6, 9, YEL);
        box(shipX - 6, 364, 12, 4 + random() * 7, 0xFFFF8A3C);
    }

    /** Copies the coordinates into a reused outline. Fixed arguments avoid a temporary array. */
    private static void set(float[] v, float a, float b, float c, float d, float e, float f) {
        v[0] = a; v[1] = b; v[2] = c; v[3] = d; v[4] = e; v[5] = f;
    }

    private static void set(float[] v, float a, float b, float c, float d, float e, float f,
            float g, float h, float i, float j) {
        set(v, a, b, c, d, e, f);
        v[6] = g; v[7] = h; v[8] = i; v[9] = j;
    }

    private static void set(float[] v, float a, float b, float c, float d, float e, float f,
            float g, float h, float i, float j, float k, float l, float m, float n) {
        set(v, a, b, c, d, e, f, g, h, i, j);
        v[10] = k; v[11] = l; v[12] = m; v[13] = n;
    }
}
