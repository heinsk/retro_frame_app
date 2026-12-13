package com.marco.retro.scene;

/** Decorative spectrum bars; it does not use the microphone. */
final class EqualizerScene extends CanvasScene {
    private final float[] bar = new float[24], peak = new float[24];
    @Override
    void render(float t) {
        box(0, 0, 640, 400, 0xFF000000);
        float w = 640 / 24f, b = 12.5f;
        for (int i = 0; i < 24; i++) {
            float x = Math.abs(sin(t * 2.1f + i * .5f) * sin(t * 3.3f + i * .23f));
            x = Math.min(1, x * .8f + random() * .25f);
            bar[i] += (x - bar[i]) * .3f;
            peak[i] = Math.max(bar[i], peak[i] - .012f);
            for (int k = 0; k < (int) (bar[i] * 28); k++)
                box(i * w + 3, 400 - (k + 1) * b + 3, w - 6, b - 3, k < 16 ? CYAN : k < 23 ? YEL : PINK);
            box(i * w + 3, 400 - ((int) (peak[i] * 28) + 1) * b, w - 6, 5, WHITE);
        }
    }
}
