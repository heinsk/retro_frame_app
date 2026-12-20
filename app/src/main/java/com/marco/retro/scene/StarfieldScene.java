package com.marco.retro.scene;

/** Colored stars flying towards the viewer; the colors of their trails change every few seconds. */
final class StarfieldScene extends CanvasScene {
    /** Seconds each set of colors lasts, and the part of it spent fading from the previous set. */
    private static final float PERIOD = 7, FADE = 1.2f;
    /** Three trail colors per set; the stars take them in turn. */
    private static final int[][] PALETTES = {
        {WHITE, 0xFF00F0FF, 0xFFFF2BB4},
        {0xFFFFE100, 0xFFFF7A00, 0xFFFF2D2D},
        {0xFF39FF14, 0xFF00F0FF, 0xFFB6FF00},
        {0xFFB04DFF, 0xFFFF2BD6, WHITE},
        {0xFF2D6BFF, 0xFF00E5FF, WHITE},
    };

    private float[][] st;
    private final int[] col = new int[3];

    private float[] star(boolean any) { return floats(random() * 2 - 1, random() * 2 - 1, any ? .05f + random() * .95f : 1); }

    /** Fills {@link #col} with the colors of the moment, blending from the previous set at the start of each period. */
    private void colors(float t) {
        int period = (int) Math.floor(t / PERIOD);
        float f = Math.min(1, (t - period * PERIOD) / FADE);
        int[] now = PALETTES[mod(period, PALETTES.length)], before = PALETTES[mod(period - 1, PALETTES.length)];
        for (int i = 0; i < 3; i++) {
            col[i] = mix(before[i], now[i], f * f * (3 - 2 * f));
        }
    }

    private static int mix(int a, int b, float f) {
        return rgb(1, (int) (((a >> 16) & 255) * (1 - f) + ((b >> 16) & 255) * f),
                (int) (((a >> 8) & 255) * (1 - f) + ((b >> 8) & 255) * f), (int) ((a & 255) * (1 - f) + (b & 255) * f));
    }

    /** Non-negative remainder (Math.floorMod needs Android 7). */
    private static int mod(int a, int b) {
        int r = a % b;
        return r < 0 ? r + b : r;
    }

    @Override
    void render(float t) {
        if (st == null) { st = new float[260][]; for (int i = 0; i < 260; i++) st[i] = star(true); }
        box(0, 0, 640, 400, 0xFF000000);
        colors(t);
        for (int i = 0; i < st.length; i++) {
            float[] s = st[i];
            float o = s[2];
            s[2] -= .012f;
            float x = 320 + s[0] / s[2] * 160, y = 200 + s[1] / s[2] * 100;
            if (s[2] <= .02f || x < 0 || x > 640 || y < 0 || y > 400) { st[i] = star(false); continue; }
            float x0 = 320 + s[0] / o * 160, y0 = 200 + s[1] / o * 100, w = 1.4f + (1 - s[2]) * 4.5f;
            seg(x0, y0, x, y, withAlpha(.3f, col[i % 3]), w + 3.5f);               // glow
            seg(x0, y0, x, y, col[i % 3], w);
        }
    }
}
