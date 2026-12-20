package com.marco.retro.scene;

/**
 * An 80s record player. A glossy vinyl seen at an angle spins under a tonearm whose needle slowly
 * travels toward the label. Behind it there is a night sky over a neon grid, stars and floating
 * triangles; the record has a pulsing halo, notes glow as they rise and a small equalizer dances.
 * The composition and all the shapes are original.
 *
 * <p>Light on memory: no bitmaps and no per-frame allocations. Every shape is a polygon or an
 * arc drawn with scratch arrays that are reused.
 */
final class VinylScene extends CanvasScene {
    private static final int NEON_C = 0xFF2DE2E6, NEON_Y = 0xFFFFD23C, NEON_P = 0xFFFF3FA4, ICE = 0xFFE8F6FF,
            INK = 0xFF0A0420, VINYL = 0xFF0B0814, PLINTH = 0xFF2B1255, VIOLET = 0xFF7A3CFF;
    /** Sky colors from the top to the horizon. */
    private static final int SKY_TOP = 0xFF05020F, SKY_MID = 0xFF2A0A55, SKY_LOW = 0xFFB0237A;
    private static final float HORIZON = 262;
    private static final int STARS = 22, BARS = 9;

    // ---- the record: an ellipse, because it is seen at an angle ----
    private static final float CX = 250, CY = 218, RX = 188, RY = 80;
    private static final float PIVOT_X = 548, PIVOT_Y = 104;
    /** Seconds the needle takes to cross the grooves before starting again. */
    private static final float SONG = 70;
    private static final float TURN = 2.6f;

    private final float[] tri = new float[6];

    private static float hash(int a, int b) {
        int h = a * 374761393 + b * 668265263;
        h = (h ^ (h >>> 13)) * 1274126177;
        return ((h ^ (h >>> 16)) & 0xFFFF) / 65535f;
    }
    private final float[] fan = new float[8];

    @Override
    void render(float t) {
        float beat = .5f + .5f * sin(t * 4.2f);
        sunburst(t, beat);
        shadow(beat);
        record(t);
        float groove = .93f - .42f * ((t % SONG) / SONG);
        tonearm(t, groove, .5f + .5f * sin(t * 4.2f));
        notes(t, groove);
        box(0, 0, 640, 400, radial(320, 200, 190, 480, 0, withAlpha(.45f, INK)));            // vignette
    }

    private static float ex(float angle, float radius) {
        return CX + RX * radius * cos(angle);
    }

    private static float ey(float angle, float radius) {
        return CY + RY * radius * sin(angle);
    }

    private static int mix(int a, int b, float f) {
        return rgb(1, (int) (((a >> 16) & 255) * (1 - f) + ((b >> 16) & 255) * f),
                (int) (((a >> 8) & 255) * (1 - f) + ((b >> 8) & 255) * f), (int) ((a & 255) * (1 - f) + (b & 255) * f));
    }

    /** Night sky with stars and drifting triangles, over a neon grid that moves toward us. */
    private void sunburst(float t, float beat) {
        box(0, 0, 640, HORIZON, linear(0, 0, 0, HORIZON, SKY_TOP, SKY_MID, SKY_LOW));
        for (int i = 0; i < STARS; i++) {
            float a = .35f + .65f * (.5f + .5f * sin(t * 2.2f + i * 1.7f));
            float x = hash(i, 1) * 640, y = hash(i, 2) * 200;
            disc(x, y, 1.1f + (i % 3 == 0 ? .6f : 0), withAlpha(a, ICE));
            if (i % 5 == 0) {
                seg(x - 4, y, x + 4, y, withAlpha(a * .6f, ICE), .8f);
                seg(x, y - 4, x, y + 4, withAlpha(a * .6f, ICE), .8f);
            }
        }
        for (int i = 0; i < 3; i++) {                                       // triangles drifting in the sky
            float p = (t * .04f + i * .33f) % 1, x = 60 + p * 540, y = 60 + 36 * sin(t * .5f + i * 2) + i * 22, r = 12 + i * 4;
            float spin = t * (.5f + i * .2f);
            for (int k = 0; k < 3; k++) {
                tri[k * 2] = x + cos(spin + k * 2.094f) * r;
                tri[k * 2 + 1] = y + sin(spin + k * 2.094f) * r;
            }
            outline(withAlpha(.7f, i % 2 == 0 ? NEON_C : NEON_Y), 1.5f, tri);
        }
        box(0, HORIZON, 640, 400 - HORIZON, linear(0, HORIZON, 0, 400, 0xFF2A0A55, 0xFF0A0420));
        seg(0, HORIZON, 640, HORIZON, withAlpha(.9f, NEON_C), 1.6f);
        perspectiveGrid(t * .7f, 12, 34, HORIZON, .5f, 1.1f);
        for (int i = 0; i < BARS; i++) {                                    // a small equalizer
            float h = 5 + 34 * (.5f + .5f * sin(t * 3.4f + i * 1.3f)) * (.6f + .4f * beat);
            box(470 + i * 14, 372 - h, 9, h, withAlpha(.9f, mix(NEON_P, NEON_C, i / (BARS - 1f))));
        }
    }

    private void shadow(float beat) {
        ellipseFill(CX, CY + 20, RX + 18, RY + 10, 0, withAlpha(.2f + .1f * beat, NEON_P));
        ellipseFill(CX, CY + 10, RX + 7, RY + 3, 0, PLINTH);                         // the platter
        ellipseFill(CX, CY + 7, RX + 4, RY + 1, 0, withAlpha(.95f, INK));
        ellipseArc(CX, CY + 5, RX + 12 + 6 * beat, RY + 6 + 3 * beat, 0, 0, 2 * PI, withAlpha(.55f, NEON_P), 3);   // halo
        ellipseArc(CX, CY + 5, RX + 26 + 8 * beat, RY + 13 + 4 * beat, 0, 0, 2 * PI, withAlpha(.3f, NEON_C), 2);
    }

    private void record(float t) {
        float rot = t * TURN;
        ellipseFill(CX, CY, RX, RY, 0, VINYL);
        ellipseArc(CX, CY, RX - 1, RY - 1, 0, 0, 2 * PI, withAlpha(.9f, NEON_C), 1.4f);
        for (int k = 0; k < 17; k++) {                                              // grooves
            float r = .95f - k * .03f;
            ellipseArc(CX, CY, RX * r, RY * r, 0, 0, 2 * PI, withAlpha(k % 4 == 0 ? .22f : .1f, k % 2 == 0 ? NEON_C : VIOLET), .9f);
        }
        for (int k = 0; k < 3; k++) {                                               // the smooth gaps between songs
            float r = .87f - k * .13f;
            ellipseArc(CX, CY, RX * r, RY * r, 0, 0, 2 * PI, withAlpha(.5f, 0xFF050407), 4.2f);
        }
        for (int k = 0; k < 5; k++) {                                               // marks that show the turn
            float r = .5f + k * .11f, a = rot * (1 - k * .0f) + k * 1.9f;
            ellipseArc(CX, CY, RX * r, RY * r, 0, a, a + .35f + k * .05f, withAlpha(.75f, k % 2 == 0 ? NEON_P : NEON_C), 1.8f);
        }
        sheen(205, 232, NEON_C);
        sheen(25, 52, NEON_P);
        // The label.
        ellipseFill(CX, CY, RX * .33f, RY * .33f, 0, NEON_P);
        ellipseFill(CX, CY, RX * .24f, RY * .24f, 0, withAlpha(.55f, VIOLET));
        ellipseArc(CX, CY, RX * .3f, RY * .3f, 0, 0, 2 * PI, withAlpha(.9f, ICE), 1.4f);
        for (int k = 0; k < 3; k++) {
            float a = rot * 1.0f + k * 2.1f;
            ellipseArc(CX, CY, RX * .22f, RY * .22f, 0, a, a + .9f, withAlpha(.95f, NEON_C), 2.2f);
        }
        ellipseFill(CX, CY, RX * .04f, RY * .04f, 0, ICE);
    }

    /** A fixed band of light on the vinyl, between two angles in degrees. */
    private void sheen(float from, float to, int color) {
        float a0 = from * PI / 180, a1 = to * PI / 180, mid = (a0 + a1) / 2;
        fan[0] = CX;
        fan[1] = CY;
        fan[2] = ex(a0, .96f);
        fan[3] = ey(a0, .96f);
        fan[4] = ex(mid, .96f);
        fan[5] = ey(mid, .96f);
        fan[6] = ex(a1, .96f);
        fan[7] = ey(a1, .96f);
        poly(withAlpha(.16f, color), fan);
    }

    /** A tube of the arm: a dark edge, the body and a thin highlight. */
    private void tube(float x0, float y0, float x1, float y1, float width, int body) {
        seg(x0, y0, x1, y1, withAlpha(.2f, NEON_C), width + 8);
        seg(x0, y0, x1, y1, INK, width + 2.6f);
        seg(x0, y0, x1, y1, body, width);
        seg(x0 - .8f, y0 - .8f, x1 - .8f, y1 - .8f, withAlpha(.7f, WHITE), Math.max(.8f, width * .25f));
    }

    /** The tonearm: counterweight, gimbal, a bent tube and a headshell with cartridge and stylus. */
    private void tonearm(float t, float groove, float beat) {
        float angle = -.38f + .03f * sin(t * .7f);                                  // the needle sits on the upper right
        float hx = ex(angle, groove), hy = ey(angle, groove);
        float dx = hx - PIVOT_X, dy = hy - PIVOT_Y, len = (float) Math.sqrt(dx * dx + dy * dy);
        dx /= len;
        dy /= len;
        float nx = -dy, ny = dx;                                                    // perpendicular to the arm
        float lift = 9, buzz = .35f * sin(t * 41);
        float px = PIVOT_X, py = PIVOT_Y - lift;
        float ex = hx - dx * 46 + nx * 9, ey = hy - dy * 46 + ny * 9 - lift;        // where the tube bends
        float ax = hx - dx * 20, ay = hy - dy * 20 - lift + buzz;                    // where the headshell starts
        // Shadow of the whole arm on the record and the table.
        seg(px - dx * 30 + 6, py + lift - dy * 30 + 10, ex + 6, ey + lift + 10, withAlpha(.22f, INK), 8);
        seg(ex + 6, ey + lift + 10, ax + 6, ay + lift + 10, withAlpha(.22f, INK), 6);
        // The base: a plinth, a ring and the gimbal.
        roundRect(PIVOT_X - 32, PIVOT_Y - 24, 64, 60, 14, base(PLINTH));
        roundRect(PIVOT_X - 32, PIVOT_Y - 24, 64, 54, 14, base(0xFF3E1C7A));
        disc(PIVOT_X, PIVOT_Y - 2, 25, INK);
        disc(PIVOT_X, PIVOT_Y - 2, 21, 0xFF5F5A8A);
        disc(PIVOT_X, PIVOT_Y - 2, 15, ICE);
        // Counterweight behind the pivot.
        float cx0 = px - dx * 14, cy0 = py - dy * 14, cx1 = px - dx * 40, cy1 = py - dy * 40;
        tube(px, py, cx0, cy0, 6, ICE);
        tube(cx0, cy0, cx1, cy1, 19, NEON_P);
        for (int k = 1; k < 4; k++) {
            seg(cx0 - dx * k * 7 + nx * 8, cy0 - dy * k * 7 + ny * 8, cx0 - dx * k * 7 - nx * 8, cy0 - dy * k * 7 - ny * 8, withAlpha(.35f, INK), 1.2f);
        }
        // The arm and its joint.
        tube(px, py, ex, ey, 6, ICE);
        tube(ex, ey, ax, ay, 5, ICE);
        disc(ex, ey, 5.2f, INK);
        disc(ex, ey, 3.6f, NEON_Y);
        disc(px, py, 8, INK);
        disc(px, py, 5.5f, NEON_P);
        disc(px - 1.5f, py - 1.5f, 1.8f, withAlpha(.8f, WHITE));
        // The lever that lifts the arm.
        seg(PIVOT_X + 24, PIVOT_Y + 4, PIVOT_X + 24, PIVOT_Y + 30, INK, 5);
        disc(PIVOT_X + 24, PIVOT_Y + 31, 4.5f, NEON_Y);
        // Headshell, cartridge and stylus.
        float sx = dx * cos(.3f) - dy * sin(.3f), sy = dx * sin(.3f) + dy * cos(.3f);   // slightly turned, as it really is
        float tx = -sy, ty = sx;
        float mx = ax + sx * 14, my = ay + sy * 14;
        quad(mx, my, sx, sy, tx, ty, 17, 6.5f, INK);
        quad(mx, my, sx, sy, tx, ty, 15.2f, 4.7f, ICE);
        quad(mx + sx * 3, my + sy * 3 + 4, sx, sy, tx, ty, 10, 5, INK);                 // the cartridge hangs under the shell
        quad(mx + sx * 3, my + sy * 3 + 3, sx, sy, tx, ty, 8.4f, 3.7f, NEON_P);
        seg(mx - sx * 14, my - sy * 14, mx - sx * 20 - tx * 4, my - sy * 20 - ty * 4, INK, 2);   // finger lift
        seg(hx + sx * 2, hy - 5, hx, hy, INK, 1.8f);                                    // the stylus touches the groove
        float glow = .35f + .25f * beat;
        disc(hx, hy, 4.6f + 2 * beat, withAlpha(glow * .5f, WHITE));
        disc(hx, hy, 1.7f, withAlpha(.95f, WHITE));
        seg(hx - 7 - 3 * beat, hy, hx + 7 + 3 * beat, hy, withAlpha(.6f * glow, NEON_C), 1);      // spark of the needle
        seg(hx, hy - 6 - 3 * beat, hx, hy + 6 + 3 * beat, withAlpha(.6f * glow, NEON_P), 1);
    }

    /** A rotated rectangle centered at (x, y) with half sizes along (ux, uy) and (vx, vy). */
    private void quad(float x, float y, float ux, float uy, float vx, float vy, float hu, float hv, int color) {
        fan[0] = x - ux * hu - vx * hv;
        fan[1] = y - uy * hu - vy * hv;
        fan[2] = x + ux * hu - vx * hv;
        fan[3] = y + uy * hu - vy * hv;
        fan[4] = x + ux * hu + vx * hv;
        fan[5] = y + uy * hu + vy * hv;
        fan[6] = x - ux * hu + vx * hv;
        fan[7] = y - uy * hu + vy * hv;
        poly(color, fan);
    }

    /** Notes that rise from the needle, drift to the right and fade. */
    private void notes(float t, float groove) {
        float hx = ex(-.38f, groove), hy = ey(-.38f, groove);
        for (int i = 0; i < 5; i++) {
            float p = (t * .22f + i * .2f) % 1;
            float x = hx - 40 - p * 120 + 18 * sin(p * 8 + i * 2), y = hy - 14 - p * 190;
            float a = sin(p * PI);
            int color = withAlpha(a, i % 3 == 0 ? NEON_Y : i % 3 == 1 ? NEON_C : NEON_P);
            disc(x, y, 11, withAlpha(a * .22f, color | 0xFF000000));
            disc(x, y, 5.2f, color);
            seg(x + 4.6f, y, x + 4.6f, y - 20, color, 2);
            if (i % 2 == 0) {
                seg(x + 4.6f, y - 20, x + 13, y - 12, color, 2.4f);
            } else {
                seg(x + 4.6f, y - 20, x + 15, y - 20, color, 3);
            }
        }
    }
}
