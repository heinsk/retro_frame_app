package com.marco.retro.scene;

/** Colored stars flying towards the viewer. */
final class StarfieldScene extends CanvasScene {
    private float[][] st;
    private float[] star(boolean any) { return floats(random() * 2 - 1, random() * 2 - 1, any ? .05f + random() * .95f : 1); }
    @Override
    void render(float t) {
        if (st == null) { st = new float[260][]; for (int i = 0; i < 260; i++) st[i] = star(true); }
        box(0, 0, 640, 400, 0xFF000000);
        int[] col = ints(WHITE, CYAN, PINK);
        for (int i = 0; i < st.length; i++) {
            float[] s = st[i];
            float o = s[2];
            s[2] -= .012f;
            float x = 320 + s[0] / s[2] * 160, y = 200 + s[1] / s[2] * 100;
            if (s[2] <= .02f || x < 0 || x > 640 || y < 0 || y > 400) { st[i] = star(false); continue; }
            seg(320 + s[0] / o * 160, 200 + s[1] / o * 100, x, y, col[i % 3], 1 + (1 - s[2]) * 4);
        }
    }
}
