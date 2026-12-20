package com.marco.retro.scene;

/**
 * An 80s video arcade at night seen from its aisle. The camera drifts forward and sways between
 * two rows of cabinets whose screens run tiny original games (a shooter, falling blocks, a snake
 * and a bat-and-ball game). The carpet has a neon pattern and a sign blinks at the end of the aisle.
 *
 * <p>Light on memory: no bitmaps and no per-frame allocations. Everything is a flat quad that is
 * projected from 3D with a single scratch array; far cabinets are drawn as glowing rectangles and
 * only the near ones draw their game.
 */
final class ArcadeNightScene extends CanvasScene {
    private static final int GREEN = 0xFF3DFF62, NIGHT = 0xFF05020F, CARPET = 0xFF0C0722, BODY = 0xFF160B34;
    private static final int[] GLOW = {CYAN, PINK, GREEN, YEL};

    // ---- the camera and the room, in arbitrary units ----
    private static final float FOCAL = 250, HORIZON_Y = 182, NEAR = 10, FAR = 640;
    private static final float AISLE = 60, FLOOR = 50, CEILING = -82, SPEED = 26;
    private static final float PITCH = 60, CABINET_W = 54, TOP = -55, HEIGHT = 105;
    private static final float GAME_NEAR = 300;

    // ---- where the parts live on the face of a cabinet (0..1 from its top) ----
    private static final float MARQUEE_END = .15f, SCREEN_START = .2f, SCREEN_END = .6f, PANEL_END = .74f;

    private final float[] quad = new float[8];
    private float camX, camY, camZ, time;
    private float px, py;

    @Override
    void render(float t) {
        time = t;
        camZ = t * SPEED;
        camX = 26 * sin(t * .33f);
        camY = 1.5f * sin(t * 2.1f);
        backdrop();
        floor();
        ceiling();
        int first = (int) Math.floor(camZ / PITCH);
        int count = (int) (FAR / PITCH) + 2;
        for (int i = count; i >= 0; i--) {                    // from far to near
            int index = first + i;
            float z = index * PITCH - camZ;
            if (z + CABINET_W < NEAR) {
                continue;
            }
            cabinet(-1, index, z);
            cabinet(1, index, z);
        }
        sign(t);
        box(0, 0, 640, 400, radial(320, 200, 150, 460, 0, withAlpha(.55f, NIGHT)));      // vignette
    }

    // ---- projection ----

    private void project(float x, float y, float z) {
        float k = FOCAL / z;
        px = 320 + (x - camX) * k;
        py = HORIZON_Y + (y - camY) * k;
    }

    private void corner(int i, float x, float y, float z) {
        project(x, y, z);
        quad[i * 2] = px;
        quad[i * 2 + 1] = py;
    }

    /** A rectangle of the face of a cabinet, given in its own (u along the aisle, v from the top) units. */
    private void faceCorners(int side, float z0, float u0, float u1, float v0, float v1) {
        float x = side * AISLE, za = z0 + u0 * CABINET_W, zb = z0 + u1 * CABINET_W;
        corner(0, x, TOP + v0 * HEIGHT, Math.max(NEAR, za));
        corner(1, x, TOP + v0 * HEIGHT, Math.max(NEAR, zb));
        corner(2, x, TOP + v1 * HEIGHT, Math.max(NEAR, zb));
        corner(3, x, TOP + v1 * HEIGHT, Math.max(NEAR, za));
    }

    private void face(int color, int side, float z0, float u0, float u1, float v0, float v1) {
        faceCorners(side, z0, u0, u1, v0, v1);
        poly(color, quad);
    }

    private void faceEdge(int color, float width, int side, float z0, float u0, float u1, float v0, float v1) {
        faceCorners(side, z0, u0, u1, v0, v1);
        outline(color, width, quad);
    }

    private void floorQuad(int color, float x0, float x1, float z0, float z1) {
        corner(0, x0, FLOOR, Math.max(NEAR, z0));
        corner(1, x1, FLOOR, Math.max(NEAR, z0));
        corner(2, x1, FLOOR, Math.max(NEAR, z1));
        corner(3, x0, FLOOR, Math.max(NEAR, z1));
        poly(color, quad);
    }

    private static float fog(float z) {
        float f = 1 - z / FAR;
        return f <= 0 ? 0 : f * f;
    }

    // ---- the room ----

    private void backdrop() {
        box(0, 0, 640, HORIZON_Y, linear(0, 0, 0, HORIZON_Y, NIGHT, 0xFF1B0A3F));
        box(0, HORIZON_Y, 640, 400 - HORIZON_Y, linear(0, HORIZON_Y, 0, 400, 0xFF1B0A3F, CARPET));
        box(0, 0, 640, 400, radial(320, HORIZON_Y, 0, 210, withAlpha(.55f, PINK), 0));    // glow at the end of the aisle
    }

    /** Carpet: neon edge strips, a grid and confetti, all scrolling with the camera. */
    private void floor() {
        float start = (float) Math.floor(camZ / 40) * 40;
        int first = (int) (start / 40);
        for (int j = 14; j >= 0; j--) {
            float z0 = start + j * 40 - camZ, z1 = z0 + 40;
            if (z1 < NEAR) {
                continue;
            }
            float a = fog(z0);
            for (int c = -2; c < 2; c++) {                                   // confetti on some tiles
                float h = hash(first + j, c);
                if (h > .5f) {
                    float x = c * 30 + 6 + 18 * (h - .5f) * 2 * .5f;
                    floorQuad(withAlpha(.75f * a, GLOW[(int) (h * 40) & 3]), x, x + 6, z0 + 8, z0 + 14);
                }
            }
            for (int k = -2; k <= 2; k++) {                                  // lines along the aisle
                int color = Math.abs(k) == 2 ? PINK : CYAN;
                float alpha = Math.abs(k) == 2 ? .8f : .25f;
                corner(0, k * 30, FLOOR, Math.max(NEAR, z0));
                corner(1, k * 30, FLOOR, Math.max(NEAR, z1));
                seg(quad[0], quad[1], quad[2], quad[3], withAlpha(alpha * a, color), Math.max(.7f, 60 / Math.max(z0, 30)));
            }
            corner(0, -AISLE, FLOOR, Math.max(NEAR, z0));                    // line across the aisle
            corner(1, AISLE, FLOOR, Math.max(NEAR, z0));
            seg(quad[0], quad[1], quad[2], quad[3], withAlpha(.3f * a, CYAN), Math.max(.6f, 40 / Math.max(z0, 30)));
        }
    }

    /** Ceiling lights: four tubes along the aisle and a bar across it every cabinet. */
    private void ceiling() {
        float start = (float) Math.floor(camZ / PITCH) * PITCH;
        int first = (int) (start / PITCH);
        for (int j = 11; j >= 0; j--) {
            float z0 = start + j * PITCH - camZ;
            if (z0 < NEAR * 4) {
                continue;
            }
            float a = fog(z0);
            int color = (first + j) % 2 == 0 ? PINK : CYAN;
            corner(0, -AISLE, CEILING, z0);
            corner(1, AISLE, CEILING, z0);
            seg(quad[0], quad[1], quad[2], quad[3], withAlpha(.3f * a, color), Math.max(4, 190 / z0));      // bar
            seg(quad[0], quad[1], quad[2], quad[3], withAlpha(a, WHITE), Math.max(.9f, 45 / z0));
            corner(0, -AISLE, CEILING, z0 + 8);                                                          // light on the wall side
            corner(1, AISLE, CEILING, z0 + 8);
            seg(quad[0], quad[1], quad[2], quad[3], withAlpha(.12f * a, color), Math.max(8, 360 / z0));
            for (int s = -1; s <= 1; s += 2) {                                                          // lamps over each row
                corner(0, s * 45, CEILING, z0);
                corner(1, s * 45, CEILING, z0 + 22);
                seg(quad[0], quad[1], quad[2], quad[3], withAlpha(.9f * a, YEL), Math.max(1.2f, 70 / z0));
            }
        }
        for (int k = -1; k <= 1; k += 2) {
            for (int s = 1; s <= 2; s++) {
                int color = s == 1 ? VIO : CYAN;
                corner(0, k * s * 22, CEILING, NEAR * 4);
                corner(1, k * s * 22, CEILING, FAR);
                seg(quad[0], quad[1], quad[2], quad[3], withAlpha(.45f, color), 1.1f);
            }
        }
    }

    private void sign(float t) {
        boolean on = (t * 1.2f) % 2 < 1.4f;
        float a = on ? .95f + .05f * sin(t * 30) : .12f;
        android.graphics.Typeface face = android.graphics.Typeface.MONOSPACE;
        box(205, 125, 230, 34, radial(320, 142, 0, 120, withAlpha(.4f * a, YEL), 0));
        for (int k = 0; k < 4; k++) {                                       // halo
            center("INSERT COIN", 320 + (k % 2 == 0 ? -1.6f : 1.6f), 146 + (k < 2 ? -1.6f : 1.6f), withAlpha(.3f * a, YEL), 20, face);
        }
        center("INSERT COIN", 320, 146, withAlpha(a, YEL), 20, face);
    }

    // ---- cabinets ----

    private void cabinet(int side, int index, float z0) {
        float a = fog(z0);
        float lit = Math.max(.3f, a);
        int tint = GLOW[mod(index * 3 + (side + 1), 4)];
        float flicker = .88f + .12f * sin(time * 9 + index * 2.3f + side);
        // Light spilled on the carpet.
        floorQuad(withAlpha(.16f * lit * flicker, tint), side * AISLE, side * (AISLE - 38), z0 + 4, z0 + CABINET_W - 4);
        face(withAlpha(.97f, BODY), side, z0, 0, 1, 0, 1);
        faceEdge(withAlpha(.85f * lit, tint), Math.max(.8f, 55 / Math.max(z0, 20)), side, z0, 0, 1, 0, 1);
        face(withAlpha(.9f * lit * flicker, tint), side, z0, .08f, .92f, .02f, MARQUEE_END);     // marquee
        face(withAlpha(.65f * lit, 0xFF060312), side, z0, .14f, .86f, .045f, MARQUEE_END - .025f);
        faceCorners(side, z0, .08f, .92f, SCREEN_START, SCREEN_END);                              // bezel and screen
        outline(withAlpha(.9f * lit, 0xFF02010A), Math.max(2, 140 / Math.max(z0, 20)), quad);
        face(withAlpha(.92f, tintDark(tint)), side, z0, .08f, .92f, SCREEN_START, SCREEN_END);
        if (z0 < GAME_NEAR) {
            game(mod(index * 5 + side, 4), side, z0, tint, time + index * 1.7f, flicker, index * 2 + side);
        } else {
            face(withAlpha(.35f * lit * flicker, tint), side, z0, .2f, .8f, .3f, .5f);
        }
        face(withAlpha(.9f, 0xFF0B0620), side, z0, .04f, .96f, SCREEN_END + .02f, PANEL_END);     // control panel
        if (z0 < GAME_NEAR) {
            face(withAlpha(.95f, 0xFFFF3B3B), side, z0, .62f, .7f, .65f, .69f);
            face(withAlpha(.95f, YEL), side, z0, .74f, .82f, .65f, .69f);
            face(withAlpha(.95f, WHITE), side, z0, .2f, .26f, .64f, .70f);
        }
        face(withAlpha(.55f * lit, tint), side, z0, .06f, .94f, .94f, .96f);                      // neon at the foot
    }

    /** Non-negative remainder (Math.floorMod needs Android 7). */
    private static int mod(int a, int b) {
        int r = a % b;
        return r < 0 ? r + b : r;
    }

    private static int tintDark(int c) {
        return 0xFF000000 | ((c >> 16 & 0xFF) / 8) << 16 | ((c >> 8 & 0xFF) / 8) << 8 | (c & 0xFF) / 8;
    }

    // ---- games: all drawn in the coordinates (u, v) of the screen, with u in 0..1 and v in 0..1 ----

    private void cell(int side, float z0, float u, float v, float du, float dv, int color) {
        float a = SCREEN_END - SCREEN_START;
        face(color, side, z0, .08f + .84f * u, .08f + .84f * (u + du), SCREEN_START + a * v, SCREEN_START + a * (v + dv));
    }

    private void game(int kind, int side, float z0, int tint, float tt, float flicker, int seed) {
        float a = flicker * Math.min(1, (GAME_NEAR - z0) / 120 + .3f);
        int bright = withAlpha(a, tint), white = withAlpha(a, WHITE);
        switch (kind) {
            case 0:                                                // shooter
                float shift = .06f * sin(tt * 1.3f);
                for (int r = 0; r < 3; r++) {
                    for (int c = 0; c < 6; c++) {
                        cell(side, z0, .12f + c * .13f + shift, .1f + r * .14f, .08f, .09f, (r + c) % 2 == 0 ? bright : white);
                    }
                }
                float ship = .45f + .3f * sin(tt * .9f);
                cell(side, z0, ship - .05f, .86f, .12f, .08f, withAlpha(a, GREEN));
                cell(side, z0, ship - .01f, .8f, .04f, .07f, withAlpha(a, GREEN));
                cell(side, z0, ship - .01f, .8f - ((tt * 1.4f) % 1) * .6f, .03f, .08f, withAlpha(a, YEL));
                break;
            case 1:                                                // falling blocks
                for (int c = 0; c < 8; c++) {
                    int height = 1 + (int) (hash(c, seed) * 4);
                    for (int r = 0; r < height; r++) {
                        cell(side, z0, .1f + c * .1f, .9f - (r + 1) * .1f, .09f, .09f, r % 2 == 0 ? bright : withAlpha(a * .6f, tint));
                    }
                }
                int row = (int) (((tt * .5f) % 1) * 5), col = 2 + (int) (tt * .5f) % 4;
                for (int k = 0; k < 4; k++) {
                    int dr = k == 3 ? 1 : k, dc = k == 3 ? 1 : 0;
                    cell(side, z0, .1f + (col + dc) * .1f, .06f + (row + dr) * .1f, .09f, .09f, white);
                }
                break;
            case 2:                                                // snake
                for (int k = 0; k < 10; k++) {
                    float s = tt * .8f - k * .09f;
                    cell(side, z0, .5f + .38f * sin(s) - .03f, .45f + .33f * sin(2 * s) - .04f, .07f, .09f, k == 0 ? white : bright);
                }
                cell(side, z0, .2f, .2f, .06f, .08f, withAlpha(a, PINK));
                break;
            default:                                               // bat and ball
                float bat = .4f + .25f * sin(tt * 1.1f), bat2 = .4f + .25f * sin(tt * 1.1f + 1.5f);
                cell(side, z0, .06f, bat - .12f, .04f, .26f, bright);
                cell(side, z0, .9f, bat2 - .12f, .04f, .26f, bright);
                float x = tri(tt * .5f), y = tri(tt * .83f);
                cell(side, z0, .5f + .38f * x - .03f, .46f + .38f * y - .04f, .06f, .08f, white);
                for (int d = 0; d < 6; d++) {
                    cell(side, z0, .49f, .04f + d * .17f, .02f, .08f, withAlpha(a * .5f, tint));
                }
        }
    }

    /** Triangle wave between -1 and 1. */
    private static float tri(float x) {
        float f = x - (float) Math.floor(x);
        return 4 * Math.abs(f - .5f) - 1;
    }

    private static float hash(int a, int b) {
        int h = a * 374761393 + b * 668265263;
        h = (h ^ (h >>> 13)) * 1274126177;
        return ((h ^ (h >>> 16)) & 0xFFFF) / 65535f;
    }
}
