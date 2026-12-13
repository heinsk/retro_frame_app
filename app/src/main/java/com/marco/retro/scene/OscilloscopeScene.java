package com.marco.retro.scene;

/** Lissajous curve on a phosphor oscilloscope. */
final class OscilloscopeScene extends CanvasScene {
    private final float[] v = new float[602];

    @Override
    void render(float t) {
        box(0, 0, 640, 400, 0xFF000000);
        for (int x = 40; x < 640; x += 42) seg(x, 0, x, 400, 0xFF00372D, 2);
        for (int y = 32; y < 400; y += 42) seg(0, y, 640, y, 0xFF00372D, 2);
        for (int l = 5; l >= 0; l--) {
            float lt = t - l * .09f;
            for (int i = 0; i <= 300; i++) {
                float a = i * PI * 2 / 300;
                v[i * 2] = 320 + sin(3 * a + lt * .7f) * 235;
                v[i * 2 + 1] = 200 + sin(4 * a + lt * .4f) * 168;
            }
            line(rgb(l > 0 ? (110 - l * 18) / 255f : 1, 60, 255, 170), l > 0 ? 7 : 4, v);
        }
    }
}
