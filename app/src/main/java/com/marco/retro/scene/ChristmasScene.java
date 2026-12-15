package com.marco.retro.scene;

import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.graphics.Typeface;
import com.marco.retro.R;
import java.util.Calendar;

/** Neon Christmas night: aurora, snowy village, a tree with garlands and Santa crossing the moon. */
final class ChristmasScene extends CanvasScene {
    private static final int FLAKES = 130, STARS = 80, PINES = 26, PINE_TIERS = 3, WAVE = 21;
    private static final int GREEN = 0xFF3CFF8F, RED = 0xFFFF2E5B, SNOW = 0xFFEAF6FF, DARK = 0xFF14082E;
    private static final int[] LIGHTS = {PINK, CYAN, YEL, VIO, RED};
    /** Back mountain ridge as x, y pairs; the snow caps are cut from these same points. */
    private static final float[] RIDGE = {0, 420, 90, 350, 150, 385, 300, 318, 420, 420, 520, 372, 650, 312, 770, 400,
            860, 352, 960, 396};
    /** Index of each snowy peak in {@link #RIDGE} and how far its snow reaches down. */
    private static final int[] PEAKS = {1, 3, 6, 8};
    private static final float[] SNOW_DEPTH = {32, 44, 48, 34};
    private static final float SNOW_REACH = 62;

    /** Random layout, created once. */
    private final float[] flakes = new float[FLAKES * 4], stars = new float[STARS * 2];
    /** The forest never moves, so its outlines are built once. */
    private final Path forest = new Path(), forestRim = new Path();
    /** Snow on each peak, built once from {@link #RIDGE}. */
    private final float[][] caps = new float[PEAKS.length][];
    /** Reused outline of one aurora ribbon. */
    private final float[] ribbon = new float[WAVE * 4];
    private final Typeface bold = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD);

    private final String greeting = string(R.string.christmas_greeting);
    /** Taken from the device clock each time the scene is created. */
    private final String year = "\u2605 " + Calendar.getInstance().get(Calendar.YEAR) + " \u2605";

    ChristmasScene() {
        super(1f);
        for (int i = 0; i < flakes.length; i += 4) {
            flakes[i] = random() * 960;
            flakes[i + 1] = random() * 600;
            flakes[i + 2] = 16 + random() * 40;
            flakes[i + 3] = i % 32 == 0 ? 3 + random() * 1.5f : .7f + random() * 1.5f;
        }
        for (int i = 0; i < stars.length; i += 2) {
            stars[i] = random() * 960;
            stars[i + 1] = random() * 320;
        }
        for (int i = 0; i < PEAKS.length; i++) caps[i] = snowCap(PEAKS[i], SNOW_DEPTH[i]);
        plantForest();
    }

    @Override
    void render(float t) {
        sky(t);
        aurora(t, 92, CYAN, 0f);
        aurora(t, 150, GREEN, 2.1f);
        moon();
        sleigh(t);
        mountains();
        forest();
        ground(t);
        house(46, 452, 150, 84, t);
        house(786, 466, 128, 72, t);
        snowman(268, 534, t);
        tree(590, 546, t);
        gifts();
        snow(t);
        title(t);
    }

    private Shader night() {
        return linear(0, 0, 0, 470, 0xFF03021A, 0xFF150A40, 0xFF3D1264, 0xFF8A2479);
    }

    private void sky(float t) {
        box(0, 0, 960, 600, night());
        for (int i = 0; i < STARS; i++) {
            float x = stars[i * 2], y = stars[i * 2 + 1];
            float twinkle = .25f + .75f * Math.abs(sin(t * 1.3f + i * 2.1f));
            box(x, y, 2, 2, withAlpha(twinkle, WHITE));
            if (i % 13 == 0) {
                seg(x - 4 * twinkle, y + 1, x + 2 + 4 * twinkle, y + 1, withAlpha(.6f, CYAN), 1);
                seg(x + 1, y - 4 * twinkle, x + 1, y + 2 + 4 * twinkle, withAlpha(.6f, CYAN), 1);
            }
        }
    }

    private void aurora(float t, float top, int color, float phase) {
        for (int i = 0; i < WAVE; i++) {
            float x = i * 48, wave = sin(i * .55f + t * .45f + phase) * 24 + sin(i * .23f - t * .3f) * 16;
            ribbon[i * 2] = x;
            ribbon[i * 2 + 1] = top + wave;
            int back = (WAVE * 2 - 1 - i) * 2;
            ribbon[back] = x;
            ribbon[back + 1] = top + wave + 80 + sin(i * .8f + t) * 14;
        }
        poly(linear(0, top - 35, 0, top + 115, withAlpha(0, color), withAlpha(.34f, color), withAlpha(0, color)),
                ribbon);
    }

    private void moon() {
        disc(236, 232, 190, radial(236, 232, 96, 190, 0x80FF6EC7, 0x00FF6EC7));
        disc(236, 232, 106, linear(0, 126, 0, 338, 0xFFFFF6C4, 0xFFFFC26B, 0xFFFF5C93, 0xFFD72E9C));
        // The classic sunset stripes, painted with the sky itself.
        for (int i = 0; i < 6; i++) box(122, 252 + i * 15, 228, 2 + i, night());
    }

    /** Santa and three reindeer as dark silhouettes with a neon rim. */
    private void sleigh(float t) {
        float x = (t * 62) % 1500 - 340, y = 222 + sin(t * 1.1f) * 22;
        for (int i = 0; i < 18; i++) {
            float a = 1 - i / 18f, sx = x - 18 - i * 15, sy = y + 16 + sin(t * 5 + i) * (3 + i * .5f);
            seg(sx - 4 * a, sy, sx + 4 * a, sy, withAlpha(a, i % 2 == 0 ? YEL : WHITE), 1.6f);
            seg(sx, sy - 4 * a, sx, sy + 4 * a, withAlpha(a, i % 2 == 0 ? YEL : WHITE), 1.6f);
        }
        g.save();
        g.translate(x, y);
        disc(14, -12, 17, DARK);
        ring(14, -12, 17, PINK, 2);
        poly(DARK, -8, -12, 0, 4, 14, 22, 62, 20, 74, -2, 62, 2, 56, 8, 30, 8, 16, -8);
        outline(PINK, 2.5f, -8, -12, 0, 4, 14, 22, 62, 20, 74, -2, 62, 2, 56, 8, 30, 8, 16, -8);
        line(YEL, 2.5f, 0, 32, 66, 32, 78, 24, 76, 18);
        seg(20, 22, 18, 32, YEL, 2);
        seg(52, 21, 54, 32, YEL, 2);
        disc(40, -6, 11, RED);
        disc(43, -20, 7, 0xFFFFD9C8);
        disc(45, -15, 6, WHITE);
        poly(RED, 35, -23, 51, -24, 28, -40);
        seg(35, -23, 51, -24, WHITE, 3);
        disc(28, -40, 3.5f, WHITE);
        for (int i = 0; i < 3; i++) {
            reindeer(108 + i * 70, -i * 6 + sin(t * 4.5f + i) * 4, sin(t * 8 + i * 1.7f) * 9, t);
        }
        line(withAlpha(.8f, YEL), 1.5f, 50, -4, 108, 8, 178, 2, 248, -4);
        disc(283, -34, 9, withAlpha(.35f, RED));
        disc(283, -34, 3.5f, RED);
        g.restore();
    }

    private void reindeer(float x, float y, float step, float t) {
        line(CYAN, 2.6f, x + 3, y + 8, x - 8 - step * .5f, y + 18, x - 12 - step, y + 30);
        line(CYAN, 2.6f, x + 26, y + 6, x + 38 + step * .5f, y + 15, x + 36 + step, y + 28);
        ellipseFill(x + 15, y + 4, 19, 9, -.1f, DARK);
        ellipseArc(x + 15, y + 4, 19, 9, -.1f, 0, 2 * PI, CYAN, 2);
        poly(DARK, x + 26, y, x + 36, y - 20, x + 48, y - 17, x + 46, y - 11, x + 39, y - 11, x + 34, y + 4);
        line(CYAN, 2, x + 26, y, x + 36, y - 20, x + 48, y - 17, x + 46, y - 11, x + 39, y - 11, x + 34, y + 4);
        line(VIO, 1.8f, x + 37, y - 19, x + 31, y - 32, x + 23, y - 36);
        line(VIO, 1.8f, x + 33, y - 28, x + 37, y - 36);
        line(VIO, 1.5f, x + 39, y - 20, x + 42, y - 30, x + 49, y - 34);
        seg(x - 2, y, x - 9, y - 5, CYAN, 2);
    }

    private void mountains() {
        poly(linear(0, 300, 0, 470, 0xFF4B2A8C, 0xFF1D0F4A),
                0, 420, 90, 350, 150, 385, 300, 318, 420, 420, 520, 372, 650, 312, 770, 400, 860, 352, 960, 396, 960, 480, 0, 480);
        for (float[] cap : caps) poly(0xFFD9D2FF, cap);
        line(VIO, 2, RIDGE);
        poly(linear(0, 390, 0, 480, 0xFF24135C, 0xFF0E0830),
                0, 446, 130, 405, 250, 450, 400, 418, 540, 456, 700, 410, 840, 452, 960, 424, 960, 480, 0, 480);
    }

    /**
     * Builds the snow of one peak. Both upper edges lie exactly on the mountain's slopes, so the
     * snow never sticks out or leaves a gap; only its lower border is jagged.
     */
    private static float[] snowCap(int peak, float depth) {
        int drips = 5;
        float[] cap = new float[(3 + drips) * 2];
        float px = RIDGE[peak * 2], py = RIDGE[peak * 2 + 1];
        float[] left = onSlope(peak, peak - 1, depth);
        float[] right = onSlope(peak, peak + 1, depth * .9f);
        cap[0] = px;
        cap[1] = py;
        cap[2] = right[0];
        cap[3] = right[1];
        for (int k = 1; k <= drips; k++) {
            float f = k / (drips + 1f);
            cap[(k + 1) * 2] = right[0] + (left[0] - right[0]) * f;
            cap[(k + 1) * 2 + 1] = right[1] + (left[1] - right[1]) * f + depth * (k % 2 == 1 ? .5f : .12f);
        }
        cap[(drips + 2) * 2] = left[0];
        cap[(drips + 2) * 2 + 1] = left[1];
        return cap;
    }

    /** Point on the slope that goes from a peak to a neighbour, about {@code drop} pixels lower. */
    private static float[] onSlope(int peak, int neighbour, float drop) {
        float px = RIDGE[peak * 2], py = RIDGE[peak * 2 + 1];
        float dx = RIDGE[neighbour * 2] - px, dy = RIDGE[neighbour * 2 + 1] - py;
        float u = Math.min(Math.min(drop / dy, SNOW_REACH / Math.abs(dx)), .9f);
        return new float[] {px + dx * u, py + dy * u};
    }

    private void plantForest() {
        float base = 474;
        for (int i = 0; i < PINES; i++) {
            float x = i * 38 + random() * 22, h = 40 + random() * 42;
            for (int k = 0; k < PINE_TIERS; k++) {
                float low = base - k * h * .24f, half = h * (.3f - k * .06f), tip = low - h * .5f;
                forest.moveTo(x - half, low);
                forest.lineTo(x, tip);
                forest.lineTo(x + half, low);
                forest.close();
                forestRim.moveTo(x, tip);
                forestRim.lineTo(x + half, low);
            }
        }
    }

    private void forest() {
        g.drawPath(forest, base(0xFF0A0A2C));
        g.drawPath(forestRim, stroke(base(0x8840D8E8), 1.2f));
    }

    private void ground(float t) {
        box(0, 468, 960, 132, linear(0, 468, 0, 600, 0xFF4B3C9E, 0xFF1B1456, 0xFF0A0828));
        seg(0, 469, 960, 469, CYAN, 2);
        for (int i = -9; i <= 9; i++) seg(480 + i * 34, 470, 480 + i * 150, 600, withAlpha(.3f, CYAN), 1.3f);
        for (int i = 0; i < 7; i++) {
            float z = (i + (t * .2f) % 1) / 7, y = 470 + 130 * z * z;
            seg(0, y, 960, y, withAlpha(.3f, CYAN), 1.3f);
        }
        ellipseFill(110, 560, 250, 34, 0, 0x55CFE4FF);
        ellipseFill(850, 566, 240, 36, 0, 0x55CFE4FF);
        ellipseFill(590, 550, 190, 26, 0, 0x33FFD23C);
        ellipseFill(590, 550, 110, 14, 0, 0x44FF9AD8);
    }

    private void house(float x, float y, float w, float h, float t) {
        float mid = x + w / 2, peak = y - 54;
        box(x + w * .72f, y - 50, 16, 34, 0xFF2A1450);
        box(x + w * .72f - 3, y - 54, 22, 6, SNOW);
        for (int i = 0; i < 4; i++) {
            float life = (t * .35f + i * .25f) % 1;
            disc(x + w * .72f + 8 + life * 26, y - 60 - life * 62, 4 + life * 11, withAlpha(.4f * (1 - life), SNOW));
        }
        ellipseFill(mid, y + h + 2, w * .72f, 10, 0, 0x66FFD23C);
        box(x, y, w, h, linear(0, y, 0, y + h, 0xFF3A1760, 0xFF12072C));
        poly(0xFF2A1450, x, y + 1, mid, peak + 8, x + w, y + 1);
        line(PINK, 2, x, y, x, y + h, x + w, y + h, x + w, y);
        poly(SNOW, x - 16, y + 6, mid, peak, x + w + 16, y + 6, x + w + 4, y + 9, mid, peak + 16, x - 4, y + 9);
        line(CYAN, 2, x - 16, y + 6, mid, peak, x + w + 16, y + 6);
        for (int i = 0; i < 9; i++) {
            float ix = x + 8 + i * (w - 16) / 8;
            poly(0xFFBFE8FF, ix - 3, y + 2, ix + 3, y + 2, ix, y + 9 + (i * 5) % 8);
            disc(ix, y + 1, 2.4f, LIGHTS[(i + (int) (t * 2)) % LIGHTS.length]);
        }
        window(x + 14, y + 26, t + x);
        window(x + w - 46, y + 26, t + x + 1);
        box(mid - 13, y + h - 44, 26, 44, 0xFF7A2A6E);
        g.drawRect(mid - 13, y + h - 44, mid + 13, y + h, stroke(base(VIO), 2));
        ring(mid, y + h - 29, 7, GREEN, 3.5f);
        disc(mid, y + h - 22, 2.5f, RED);
    }

    private void window(float x, float y, float t) {
        int glow = withAlpha(.85f + .15f * sin(t * 3), 0xFFFFC94A);
        box(x - 6, y - 6, 44, 38, 0x33FFC94A);
        box(x, y, 32, 26, glow);
        seg(x + 16, y, x + 16, y + 26, DARK, 2);
        seg(x, y + 13, x + 32, y + 13, DARK, 2);
        box(x - 2, y + 26, 36, 4, SNOW);
    }

    private void snowman(float x, float y, float t) {
        ellipseFill(x, y + 30, 46, 8, 0, 0x55000020);
        disc(x, y, 32, radial(x - 10, y - 12, 4, 48, WHITE, 0xFF8FA8E8));
        disc(x, y - 44, 22, radial(x - 7, y - 52, 3, 33, WHITE, 0xFF8FA8E8));
        ring(x, y, 32, CYAN, 1.5f);
        line(0xFF8A4A2A, 3, x - 27, y - 12, x - 52, y - 30, x - 60, y - 28);
        line(0xFF8A4A2A, 3, x + 27, y - 12, x + 50, y - 34 + sin(t * 3) * 5, x + 58, y - 44 + sin(t * 3) * 9);
        poly(PINK, x - 20, y - 31, x + 20, y - 31, x + 18, y - 23, x - 18, y - 23);
        poly(PINK, x + 7, y - 25, x + 19, y - 25, x + 24 + sin(t * 4) * 3, y + 2, x + 13 + sin(t * 4) * 3, y + 3);
        disc(x - 7, y - 49, 2.8f, DARK);
        disc(x + 8, y - 49, 2.8f, DARK);
        for (int i = 0; i < 4; i++) disc(x - 7 + i * 5, y - 37 + (i % 3 == 0 ? -1 : 1), 1.3f, DARK);
        poly(0xFFFF9A3C, x, y - 46, x + 24, y - 40, x, y - 39);
        disc(x, y - 8, 2.8f, DARK);
        disc(x, y + 5, 2.8f, DARK);
        box(x - 20, y - 65, 40, 6, DARK);
        box(x - 13, y - 90, 26, 26, DARK);
        box(x - 13, y - 72, 26, 6, RED);
        g.drawRect(x - 13, y - 90, x + 13, y - 64, stroke(base(VIO), 1.5f));
    }

    private void tree(float x, float base, float t) {
        box(x - 15, base - 34, 30, 34, linear(x - 15, 0, x + 15, 0, 0xFF9A5238, 0xFF3A1A14));
        for (int level = 0; level < 5; level++) {
            float half = 122 - level * 20, low = base - 30 - level * 50, high = low - 86 + level * 3;
            // Two shaded halves with a jagged lower edge.
            poly(linear(0, high, 0, low, 0xFF12A060, 0xFF063A2C), x, high, x, low - 2,
                    x - half * .2f, low - 14, x - half * .4f, low + 2, x - half * .6f, low - 13,
                    x - half * .8f, low + 4, x - half * .78f, low - 9, x - half, low + 2);
            poly(linear(0, high, 0, low, 0xFF0A6A48, 0xFF03201C), x, high, x, low - 2,
                    x + half * .2f, low - 14, x + half * .4f, low + 2, x + half * .6f, low - 13,
                    x + half * .8f, low + 4, x + half * .78f, low - 9, x + half, low + 2);
            line(GREEN, 2, x - half, low + 2, x, high, x + half, low + 2);
            line(SNOW, 3.5f, x - half, low + 1, x - half * .84f, low - 11);
            line(SNOW, 3.5f, x + half, low + 1, x + half * .84f, low - 11);
            garland(x, low - 26, half * .66f, level, t);
        }
        ornament(x - 52, base - 74, RED);
        ornament(x + 40, base - 118, CYAN);
        ornament(x - 24, base - 168, YEL);
        ornament(x + 20, base - 214, PINK);
        ornament(x + 68, base - 62, VIO);
        star(x, base - 318, t);
    }

    /** A sagging golden cord with blinking bulbs. */
    private void garland(float x, float y, float half, int level, float t) {
        float lx = x - half, ly = y - 4;
        for (int i = 1; i <= 8; i++) {
            float u = i / 8f, nx = x - half + 2 * half * u, ny = y - 4 - 12 * u + sin(u * PI) * 16;
            seg(lx, ly, nx, ny, 0xAAFFD23C, 1.5f);
            lx = nx;
            ly = ny;
            if (i % 2 == 0 && i < 8 || i == 1) {
                int color = LIGHTS[(i / 2 + level + (int) (t * 2.5f)) % LIGHTS.length];
                disc(nx, ny + 3, 10, withAlpha(.22f, color));
                disc(nx, ny + 3, 4, color);
                disc(nx - 1, ny + 2, 1.2f, WHITE);
            }
        }
    }

    private void ornament(float x, float y, int color) {
        disc(x, y, 8.5f, color);
        disc(x + 2, y + 2, 5.5f, 0x44000000);
        disc(x - 3, y - 3, 2.2f, WHITE);
        box(x - 2.5f, y - 13, 5, 5, YEL);
    }

    private void star(float x, float y, float t) {
        float pulse = 1 + .1f * sin(t * 4);
        disc(x, y, 58, radial(x, y, 6, 58, 0xAAFFD23C, 0x00FFD23C));
        for (int i = 0; i < 8; i++) {
            float a = t * .5f + i * PI / 4, len = i % 2 == 0 ? 52 : 36;
            seg(x + cos(a) * 24, y + sin(a) * 24, x + cos(a) * len * pulse, y + sin(a) * len * pulse, 0x99FFF3B0, 2);
        }
        pushOrigin(x, y);
        g.scale(pulse, pulse);
        poly(YEL, 0, -26, 7, -8, 26, -8, 11, 4, 16, 22, 0, 11, -16, 22, -11, 4, -26, -8, -7, -8);
        poly(0xFFFFF6C4, 0, -15, 4, -4, 0, 6, -4, -4);
        popOrigin();
    }

    private void gifts() {
        gift(466, 530, 46, 36, PINK, YEL);
        gift(520, 544, 32, 26, CYAN, PINK);
        gift(656, 534, 52, 38, VIO, CYAN);
        gift(716, 548, 30, 24, RED, WHITE);
    }

    private void gift(float x, float y, float w, float h, int paper, int ribbon) {
        ellipseFill(x + w / 2 + 4, y + h, w * .72f, 6, 0, 0x66000020);
        box(x, y, w, h, paper);
        box(x + w * .6f, y, w * .4f, h, 0x55000030);
        poly(paper, x, y, x + 9, y - 8, x + w + 9, y - 8, x + w, y);
        poly(0x66FFFFFF, x, y, x + 9, y - 8, x + w + 9, y - 8, x + w, y);
        poly(paper, x + w, y, x + w + 9, y - 8, x + w + 9, y + h - 8, x + w, y + h);
        poly(0x88000030, x + w, y, x + w + 9, y - 8, x + w + 9, y + h - 8, x + w, y + h);
        box(x + w / 2 - 3, y, 6, h, ribbon);
        seg(x + w / 2, y, x + w / 2 + 9, y - 8, ribbon, 5);
        ellipseArc(x + w / 2 - 4, y - 10, 9, 5, .4f, 0, 2 * PI, ribbon, 3);
        ellipseArc(x + w / 2 + 14, y - 10, 9, 5, -.4f, 0, 2 * PI, ribbon, 3);
    }

    private void snow(float t) {
        for (int i = 0; i < flakes.length; i += 4) {
            float r = flakes[i + 3];
            float y = (flakes[i + 1] + t * flakes[i + 2] * (r > 2.5f ? 1.8f : 1)) % 600;
            float x = flakes[i] + sin(t * .9f + i) * 14;
            if (r > 2.5f) disc(x, y, r * 2.2f, 0x30FFFFFF);
            disc(x, y, r, 0xCCFFFFFF);
        }
    }

    private void title(float t) {
        for (int i = 4; i > 0; i--) center(greeting, 480 + i, 76 + i, i > 2 ? 0x552DE2E6 : 0xFFB0136E, 66, bold);
        fill(linear(0, 26, 0, 78, 0xFFFFFFFF, 0xFF8FF3FF, 0xFF5B2AA8, 0xFFFFB3E6, 0xFFFFF3B0));
        paint.setTypeface(bold);
        paint.setTextSize(66);
        paint.setTextAlign(Paint.Align.CENTER);
        g.drawText(greeting, 480, 76, paint);
        paint.setTextAlign(Paint.Align.LEFT);
        seg(150, 97, 396, 97, 0xCCFF3FA4, 2);
        seg(564, 97, 810, 97, 0xCCFF3FA4, 2);
        center(year, 480, 105, withAlpha(.7f + .3f * sin(t * 2), YEL), 22, bold);
        float glint = (t * 190) % 1400;
        if (glint < 520) {
            float gx = 220 + glint, a = 1 - Math.abs(glint - 260) / 260;
            seg(gx - 14 * a, 36, gx + 14 * a, 36, withAlpha(a, WHITE), 2);
            seg(gx, 36 - 14 * a, gx, 36 + 14 * a, withAlpha(a, WHITE), 2);
        }
    }
}
