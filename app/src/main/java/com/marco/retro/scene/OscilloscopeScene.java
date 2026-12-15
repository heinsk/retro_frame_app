package com.marco.retro.scene;

import com.marco.retro.audio.ScopeTrace;

/**
 * Phosphor oscilloscope. It draws a Lissajous curve in silence; with music it
 * draws the wave that is playing and the curve pulses with it.
 */
final class OscilloscopeScene extends CanvasScene {
    private static final int POINTS = ScopeTrace.POINTS, TRAILS = 4;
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

    private void silent(float t) {
        for (int l = 5; l >= 0; l--) {
            curve(t - l * .09f, 1, rgb(l > 0 ? (110 - l * 18) / 255f : 1, 60, 255, 170), l > 0 ? 7 : 4);
        }
    }

    private void curve(float t, float size, int color, float width) {
        for (int i = 0; i <= 300; i++) {
            float a = i * PI * 2 / 300;
            v[i * 2] = 320 + sin(3 * a + t * .7f) * 235 * size;
            v[i * 2 + 1] = 200 + sin(4 * a + t * .4f) * 168 * size;
        }
        line(color, width, v);
    }

    private void music(float t, float level) {
        // Jumps up with every beat and falls slowly.
        pulse = Math.max(level * 3.2f, pulse * .86f);
        float beat = Math.min(1, pulse);
        curve(t, .45f + .5f * beat, rgb(.14f + .22f * beat, 60, 255, 170), 3);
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
