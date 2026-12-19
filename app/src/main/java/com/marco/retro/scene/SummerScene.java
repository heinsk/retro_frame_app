package com.marco.retro.scene;

import android.graphics.Paint;
import android.graphics.Typeface;
import com.marco.retro.R;
import com.marco.retro.audio.SoundTrace;

/**
 * Synth wave summer: a sun with a palm tree, a chrome title and wire frame
 * mountains coming towards the viewer. With music the sun and the grid pulse.
 */
final class SummerScene extends CanvasScene {
    private static final int ROWS = 14, COLUMNS = 29, PERIOD = 16, HORIZON = 342;
    private static final int STARS = 60, FRONDS = 7, LEAF = 9;
    /** Seconds of the shine: crossing the title, crossing the script word, then a pause. */
    private static final float SHINE_TITLE = 1.3f, SHINE_SCRIPT = 1f, SHINE_CYCLE = 3.6f;
    /** Tilt of the light band, in degrees. */
    private static final float SHINE_SLANT = 20;

    private final SoundSource sound;
    private final String word = "RETRO";
    private final String season = string(R.string.summer_word);
    private final Typeface chrome = Typeface.create("sans-serif", Typeface.BOLD_ITALIC);
    private final Typeface script = Typeface.create("cursive", Typeface.BOLD);
    /** Terrain heights repeat every {@link #PERIOD} rows, so they are computed once. */
    private final float[] heights = new float[PERIOD * COLUMNS];
    private final float[] stars = new float[STARS * 2];
    // Reused per frame.
    private final float[] row = new float[COLUMNS * 2 + 4], ridge = new float[COLUMNS * 2];
    private final float[] behind = new float[COLUMNS * 2];
    private final float[] frond = new float[LEAF * 4];
    private final float[] wave = new float[SoundTrace.POINTS];
    private float pulse;

    SummerScene(SoundSource sound) {
        super(1f);
        this.sound = sound;
        for (int r = 0; r < PERIOD; r++) {
            for (int c = 0; c < COLUMNS; c++) {
                // A flat valley in the middle and mountains towards the sides.
                float side = Math.min(1, Math.max(0, Math.abs(c - COLUMNS / 2) - 2) / 5f);
                heights[r * COLUMNS + c] = side * (20 + random() * 110) + random() * 6;
            }
        }
        for (int i = 0; i < stars.length; i += 2) {
            stars[i] = random() * 960;
            stars[i + 1] = random() * 260;
        }
    }

    @Override
    void render(float t) {
        float level = sound.read(wave);
        pulse = Math.max(Math.max(0, level) * 3.2f - .2f, pulse * .85f);
        float beat = Math.min(1, pulse);
        sky(t);
        sun(beat);
        palm(t);
        terrain(t, beat);
        title(t, beat);
    }

    private void sky(float t) {
        box(0, 0, 960, 600, linear(0, 0, 0, HORIZON, 0xFF0C0222, 0xFF2D0650, 0xFF8A0F6E));
        for (int x = 0; x <= 960; x += 60) seg(x, 0, x, HORIZON, 0x22FF3FD0, 1);
        for (int y = 42; y < HORIZON; y += 60) seg(0, y, 960, y, 0x22FF3FD0, 1);
        for (int i = 0; i < STARS; i++) {
            float shine = .2f + .8f * Math.abs(sin(t * 1.2f + i * 2.3f));
            box(stars[i * 2], stars[i * 2 + 1], 2, 2, withAlpha(shine, WHITE));
        }
    }

    private void sun(float beat) {
        float glow = 250 + 40 * beat;
        disc(480, 205, 290, radial(480, 205, 150, 290, 0x99FF2E97, 0x00FF2E97));
        ring(480, 205, glow * .72f, withAlpha(.35f * beat, YEL), 4);
        disc(480, 205, 168, linear(0, 37, 0, 373, 0xFFFFF35C, 0xFFFFC21F, 0xFFFF6A3D, 0xFFFF2E97));
        for (int i = 0; i < 6; i++) {
            box(300, 236 + i * 19, 360, 2 + i * 1.6f, 0xFF7C0D6A);
        }
    }

    private void palm(float t) {
        float sway = sin(t * .9f) * 5;
        float x = 462 + sway, y = 108;
        poly(0xFF17269A, 494, 300, 484, 232, 472, 172, x - 4, y, x + 6, y, 488, 170, 503, 232, 516, 300);
        for (int i = 0; i < 6; i++) seg(477 + i * 4, 150 + i * 27, 490 + i * 5, 146 + i * 27, 0xFF2DE2E6, 1.5f);
        for (int i = 0; i < FRONDS; i++) {
            float angle = -PI + i * PI / (FRONDS - 1) + sin(t * 1.4f + i) * .05f;
            leaf(x, y, angle, i % 2 == 0 ? 112 : 92, i % 2 == 0 ? 0xFF1B2FB4 : 0xFF1593C9);
        }
        disc(x - 6, y + 8, 8, 0xFF17269A);
        disc(x + 9, y + 9, 8, 0xFF17269A);
    }

    /** One drooping leaf with a jagged lower edge. */
    private void leaf(float x, float y, float angle, float length, int color) {
        float dx = cos(angle) * length, dy = sin(angle) * length * .55f;
        for (int i = 0; i < LEAF; i++) {
            float u = i / (LEAF - 1f);
            float px = x + dx * u, py = y + dy * u - sin(u * PI) * 26 + u * u * 46;
            float width = sin(u * PI) * 19 * (i % 2 == 0 ? .45f : 1);
            frond[i * 2] = px;
            frond[i * 2 + 1] = py - sin(u * PI) * 4;
            int back = (LEAF * 2 - 1 - i) * 2;
            frond[back] = px;
            frond[back + 1] = py + width;
        }
        poly(color, frond);
    }

    private void terrain(float t, float beat) {
        box(0, HORIZON, 960, 600 - HORIZON, 0xFF16022E);
        float moving = t * 1.6f;
        int first = (int) moving;
        float part = moving - first;
        int edge = withAlpha(.75f + .25f * beat, 0xFFFF2ECF);
        seg(0, HORIZON, 960, HORIZON, edge, 3);
        for (int r = 0; r < ROWS; r++) {
            float near = (r + part) / ROWS, scale = near * near;
            float floor = HORIZON + 330 * scale;
            int source = ((first - r) % PERIOD + PERIOD) % PERIOD;
            for (int c = 0; c < COLUMNS; c++) {
                float x = 480 + (c - COLUMNS / 2) * (36 + 46 * scale);
                float y = floor - heights[source * COLUMNS + c] * (.5f + scale * 1.1f);
                ridge[c * 2] = x;
                ridge[c * 2 + 1] = y;
                row[c * 2] = x;
                row[c * 2 + 1] = y;
            }
            row[COLUMNS * 2] = ridge[COLUMNS * 2 - 2];
            row[COLUMNS * 2 + 1] = 640;
            row[COLUMNS * 2 + 2] = ridge[0];
            row[COLUMNS * 2 + 3] = 640;
            // The dark fill hides the lines of the mountains behind.
            poly(0xF0190230, row);
            if (r > 0) {
                for (int c = 0; c < COLUMNS; c++) {
                    seg(behind[c * 2], behind[c * 2 + 1], ridge[c * 2], ridge[c * 2 + 1], withAlpha(.45f, edge), 1.2f);
                }
            }
            line(withAlpha(.35f + .65f * near, edge), 1 + near * 1.6f, ridge);
            System.arraycopy(ridge, 0, behind, 0, ridge.length);
        }
    }

    private void title(float t, float beat) {
        paint.setTypeface(chrome);
        paint.setTextSize(176);
        // Depth first, then a bright rim and the chrome face.
        fill(linear(0, 0, 0, 600, 0xFF3A0560, 0xFF3A0560));
        for (int i = 9; i > 0; i -= 3) write(word, 480 + i, 340 + i);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(9);
        write(word, 480, 340);
        fill(linear(0, 214, 0, 340, 0xFFFFFFFF, 0xFFB9F4FF, 0xFF5A2FD0, 0xFF2A0660, 0xFFFF3FA4, 0xFFFFC14D,
                0xFFFFF6C4));
        write(word, 480, 340);
        paint.setTypeface(script);
        paint.setTextSize(112);
        fill(linear(0, 330, 0, 430, 0xFFFFF9B0, 0xFFFFD21F, 0xFFFF4FB0));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(12);
        paint.setShader(null);
        paint.setColor(0xFF2A0450);
        write(season, 530, 405);
        paint.setStrokeWidth(4);
        paint.setColor(withAlpha(.6f + .4f * beat, PINK));
        write(season, 530, 405);
        fill(linear(0, 330, 0, 430, 0xFFFFF9B0, 0xFFFFD21F, 0xFFFF4FB0));
        write(season, 530, 405);
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setStyle(Paint.Style.FILL);
        shine(t);
    }

    /**
     * A slanted band of light that crosses the big title and then the script word. It is made
     * by redrawing the letters in white inside a rotated clip, so it only lights the letters
     * and needs no gradients.
     */
    private void shine(float t) {
        float cycle = t % SHINE_CYCLE;
        if (cycle < SHINE_TITLE) {
            sweep(word, 480, 340, chrome, 176, 150 + 660 * ease(cycle / SHINE_TITLE));
        } else if (cycle < SHINE_TITLE + SHINE_SCRIPT) {
            sweep(season, 530, 405, script, 112, 340 + 400 * ease((cycle - SHINE_TITLE) / SHINE_SCRIPT));
        }
    }

    /** Smooth start and end, so the light speeds up in the middle. */
    private static float ease(float x) {
        return x * x * (3 - 2 * x);
    }

    private void sweep(String text, float x, float y, Typeface face, float size, float center) {
        // Wide soft halo, then a brighter core and a white heart.
        band(text, x, y, face, size, center, 150, withAlpha(.4f, 0xFF7FE9FF));
        band(text, x, y, face, size, center, 80, withAlpha(.75f, 0xFFE6FBFF));
        band(text, x, y, face, size, center, 30, WHITE);
    }

    private void band(String text, float x, float y, Typeface face, float size, float center, float width, int color) {
        g.save();
        g.translate(center, y - 90);
        g.rotate(SHINE_SLANT);
        g.clipRect(-width / 2, -400, width / 2, 400);
        g.rotate(-SHINE_SLANT);
        g.translate(-center, -(y - 90));
        base(color);
        paint.setTypeface(face);
        paint.setTextSize(size);
        write(text, x, y);
        paint.setTextAlign(Paint.Align.LEFT);
        g.restore();
    }

    /** Draws a text centered at x. */
    private void write(String text, float x, float y) {
        paint.setTextAlign(Paint.Align.CENTER);
        g.drawText(text, x, y, paint);
    }
}
