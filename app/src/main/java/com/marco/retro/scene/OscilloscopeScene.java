package com.marco.retro.scene;

import com.marco.retro.audio.SoundTrace;

/**
 * Phosphor oscilloscope. It draws a Lissajous curve in silence; with music it
 * draws the wave that is playing and the curve pulses with it.
 */
final class OscilloscopeScene extends CanvasScene {
    private static final int POINTS = SoundTrace.POINTS, TRAILS = 4, BEAM_TAIL = 14;
    /** Frequency ratios of the idle figures and how long each one stays. */
    private static final int[][] FIGURES = {{3, 4}, {2, 3}, {5, 4}, {3, 2}, {5, 6}};
    private static final float FIGURE_SECONDS = 9;
    private final SoundSource sound;
    private final float[] v = new float[602];
    private final float[] wave = new float[POINTS];
    /** Last drawn waves, oldest ones fading like phosphor. */
    private final float[][] trails = new float[TRAILS][POINTS * 2];
    private int newest;
    private float pulse;

    OscilloscopeScene(SoundSource sound) {
        this.sound = sound;
        for (float[] trail : trails) {
            for (int i = 0; i < POINTS; i++) {
                trail[i * 2] = i * 640f / (POINTS - 1);
                trail[i * 2 + 1] = 200;
            }
        }
    }

    @Override
    void render(float t) {
        box(0, 0, 640, 400, 0xFF000000);
        for (int x = 40; x < 640; x += 42) seg(x, 0, x, 400, 0xFF00372D, 2);
        for (int y = 32; y < 400; y += 42) seg(0, y, 640, y, 0xFF00372D, 2);
        float level = sound.read(wave);
        if (level < 0) {
            silent(t);
        } else {
            music(t, level);
        }
    }

    /**
     * Idle display: a Lissajous figure that slowly turns into the next one, drawn with the
     * phosphor afterglow, a bright beam head running along it and the usual instrument readout.
     */
    private void silent(float t) {
        float turn = t / FIGURE_SECONDS;
        int figure = (int) turn;
        // The figure holds still most of the time and blends into the next one at the end.
        float blend = Math.max(0, (turn - figure - .75f) * 4);
        int now = figure % FIGURES.length, next = (figure + 1) % FIGURES.length;
        crosshair();
        for (int l = 5; l >= 0; l--) {
            float age = t - l * .09f;
            int glow = rgb(l > 0 ? (110 - l * 18) / 255f : 1, 60, 255, 170);
            figure(age, FIGURES[now], 1 - blend, 1, glow, l > 0 ? 7 : 4);
            if (blend > 0) figure(age, FIGURES[next], blend, 1, glow, l > 0 ? 7 : 4);
        }
        beam(t, FIGURES[now], 1 - blend);
        if (blend > 0) beam(t, FIGURES[next], blend);
        readout(t, now);
    }

    /** Center axes with small ticks, like the graticule of a real instrument. */
    private void crosshair() {
        seg(0, 200, 640, 200, 0xFF006652, 2);
        seg(320, 0, 320, 400, 0xFF006652, 2);
        for (int i = 0; i < 640; i += 8) seg(i, 197, i, 203, 0xFF00A07F, 1);
        for (int i = 0; i < 400; i += 8) seg(317, i, 323, i, 0xFF00A07F, 1);
    }

    /** Short comet that runs along the figure, as the electron beam would. */
    private void beam(float t, int[] f, float strength) {
        float head = t * 1.7f;
        for (int i = 0; i < BEAM_TAIL; i++) {
            float a = head - i * .035f;
            float fade = (1 - i / (float) BEAM_TAIL) * strength;
            float x = 320 + sin(f[0] * a + t * .7f) * 235, y = 200 + sin(f[1] * a + t * .4f) * 168;
            disc(x, y, 3 + 7 * fade, rgb(.22f * fade, 124, 255, 203));
            if (i == 0) disc(x, y, 3.5f, withAlpha(strength, WHITE));
        }
    }

    /** Instrument labels. They are universal symbols, so they need no translation. */
    private void readout(float t, int figure) {
        int dim = 0xFF00A07F;
        text("CH1  2V/DIV", 14, 22, dim, 13);
        text("CH2  1V/DIV", 14, 40, dim, 13);
        text("X-Y  " + FIGURES[figure][0] + ":" + FIGURES[figure][1], 520, 22, dim, 13);
        text("TRIG", 576, 40, dim, 13);
        if (((int) (t * 2)) % 2 == 0) disc(564, 36, 4, PINK);
    }

    /** Lissajous figure x = sin(a * angle + phase), y = sin(b * angle + phase). */
    private void figure(float t, int[] f, float strength, float size, int color, float width) {
        if (strength <= 0) return;
        for (int i = 0; i <= 300; i++) {
            float a = i * PI * 2 / 300;
            v[i * 2] = 320 + sin(f[0] * a + t * .7f) * 235 * size;
            v[i * 2 + 1] = 200 + sin(f[1] * a + t * .4f) * 168 * size;
        }
        line(withAlpha(strength * ((color >>> 24) / 255f), color), width, v);
    }

    private void music(float t, float level) {
        // Jumps up with every beat and falls slowly.
        pulse = Math.max(level * 3.2f, pulse * .86f);
        float beat = Math.min(1, pulse);
        figure(t, FIGURES[0], 1, .45f + .5f * beat, rgb(.14f + .22f * beat, 60, 255, 170), 3);
        newest = (newest + 1) % TRAILS;
        for (int i = 0; i < POINTS; i++) {
            trails[newest][i * 2 + 1] = 200 - wave[i] * 170;
        }
        for (int age = TRAILS - 1; age > 0; age--) {
            line(rgb((TRAILS - age) * .11f, 45, 226, 230), 3, trails[(newest + TRAILS - age) % TRAILS]);
        }
        line(rgb(.28f, 60, 255, 170), 11, trails[newest]);
        line(0xFF7CFFCB, 3.5f, trails[newest]);
        for (int i = 0; i < 16; i++) {
            box(16 + i * 9, 374, 6, 12, i < beat * 16 ? (i > 12 ? PINK : 0xFF3CFFAA) : 0xFF00372D);
        }
    }
}
