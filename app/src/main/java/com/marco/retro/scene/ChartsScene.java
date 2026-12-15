package com.marco.retro.scene;

/**
 * Business graphics program of an 80s computer: bars, a line and a pie chart that
 * draw themselves in the colors of the old video cards. With music the bars and
 * the exploded slice of the pie follow the beat.
 */
final class ChartsScene extends MonitorScene {
    // One green phosphor in several brightness levels, like a monochrome monitor.
    private static final int DARK = 0xFF040E07, PALE = 0xFFD2FFD9, BRIGHT = 0xFF3DFF62, MID = 0xFF179A33;
    private static final int LIGHT = 0xFF8CFF9E, DEEP = 0xFF0B4D1E, GRID = 0xFF0F4D22, DIM = 0xFF0F6B25;
    private static final float PANEL_X = 78, PANEL_W = 804;
    private static final float CYCLE = 14;
    private static final int BARS = 8, POINTS = 24, SLICES = 4, ARC = 16;
    private static final int[] PIE = {BRIGHT, MID, LIGHT, DIM};
    private static final String[] QUARTERS = {"Q1", "Q2", "Q3", "Q4"};

    private final float[] bars = new float[BARS], series = new float[POINTS], share = new float[SLICES];
    private final String[] percent = new String[SLICES];
    // Reused by every slice of the pie, so that nothing is allocated per frame.
    private final float[] fan = new float[(ARC + 2) * 2];
    private int built = -1;

    ChartsScene(SoundSource sound) {
        super(sound);
    }

    @Override
    void border(float t) {
        box(X0, Y0, X1 - X0, Y1 - Y0, 0xFF12401F);
    }

    /** New figures every time the program starts over. */
    private void rebuild(int cycle) {
        built = cycle;
        for (int i = 0; i < BARS; i++) {
            bars[i] = .25f + .75f * Math.abs(sin(cycle * 1.7f + i * 2.3f));
        }
        for (int i = 0; i < POINTS; i++) {
            float y = .5f + .32f * sin(i * .42f + cycle * 1.9f) + .14f * sin(i * 1.37f + cycle * 3.1f);
            series[i] = Math.max(.05f, Math.min(.95f, y));
        }
        float total = 0;
        for (int i = 0; i < SLICES; i++) {
            share[i] = .3f + .7f * Math.abs(sin(cycle * 1.1f + i * 1.9f));
            total += share[i];
        }
        int sum = 0;
        for (int i = 0; i < SLICES; i++) {
            share[i] /= total;
            int value = i == SLICES - 1 ? 100 - sum : Math.round(share[i] * 100);
            sum += value;
            percent[i] = (char) ('A' + i) + "  " + value + "%";
        }
    }

    private static float ease(float x) {
        float c = Math.max(0, Math.min(1, x));
        return c * c * (3 - 2 * c);
    }

    @Override
    void screen(float t) {
        float local = t % CYCLE;
        int cycle = (int) (t / CYCLE);
        if (cycle != built) {
            rebuild(cycle);
        }
        float beat = beat();
        box(PANEL_X, 90, PANEL_W, 420, DARK);
        // The lit phosphor makes the whole glass glow a little, strongest in the middle.
        box(PANEL_X, 90, PANEL_W, 420, radial(480, 300, 40, 490, 0x3800FF3C, 0x1000FF3C, 0x0000FF3C));
        box(PANEL_X, 90, PANEL_W, 24, DEEP);
        glowLabel("RETRO GRAPH 1.0", PANEL_X + 10, 108, PALE, 18);
        glowLabel("[F10]", PANEL_X + PANEL_W - 70, 108, BRIGHT, 18);
        box(PANEL_X, 486, PANEL_W, 24, BRIGHT);
        label("640K  OK" + ((int) (t * 2) % 2 == 0 ? " _" : ""), PANEL_X + 10, 504, DARK, 17);
        bars(local, beat);
        line(local);
        pie(t, local, beat);
        // The picture fades in when it starts and out before it starts over.
        float cover = 1 - Math.min(ease((local) / .5f), ease((CYCLE - local) / 1.1f));
        if (cover > 0) {
            box(PANEL_X, 90, PANEL_W, 420, withAlpha(cover, DARK));
        }
    }

    private void panel(float x, float y, float w, float h, String title) {
        seg(x, y, x + w, y, BRIGHT, 2);
        seg(x, y + h, x + w, y + h, BRIGHT, 2);
        seg(x, y, x, y + h, BRIGHT, 2);
        seg(x + w, y, x + w, y + h, BRIGHT, 2);
        box(x + 10, y - 9, title.length() * 10.5f + 8, 18, DARK);
        glowLabel(title, x + 14, y + 5, LIGHT, 16);
    }

    private void bars(float local, float beat) {
        panel(90, 130, 388, 350, "BAR 01");
        for (int i = 0; i <= 4; i++) {
            seg(118, 450 - i * 67, 466, 450 - i * 67, GRID, 1);
        }
        seg(118, 160, 118, 450, PALE, 2);
        seg(118, 450, 466, 450, PALE, 2);
        for (int i = 0; i < BARS; i++) {
            float x = 136 + (i / 2) * 84 + (i % 2) * 34;
            float grow = ease((local - .4f - i * .13f) / 1.1f);
            float h = bars[i] * 255 * grow * (1 + .12f * beat * grow);
            int color = i % 2 == 0 ? BRIGHT : MID;
            box(x, 450 - h, 28, h, color);
            // Horizontal stripes imitate the patterns of the old graphics cards.
            for (float y = 454 - h; y < 448; y += 8) {
                seg(x, y, x + 28, y, DARK, 2);
            }
            box(x, 450 - h, 28, 3, PALE);
        }
        for (int i = 0; i < 4; i++) {
            glowLabel(QUARTERS[i], 146 + i * 84, 470, PALE, 14);
        }
    }

    private void line(float local) {
        panel(490, 130, 380, 166, "LINE 02");
        for (int i = 0; i <= 3; i++) {
            seg(512, 154 + i * 38, 858, 154 + i * 38, GRID, 1);
        }
        seg(512, 154, 512, 268, PALE, 2);
        seg(512, 268, 858, 268, PALE, 2);
        int shown = (int) (ease((local - .6f) / 5.5f) * (POINTS - 1));
        float step = 346f / (POINTS - 1);
        for (int i = 0; i <= shown; i++) {
            float x = 512 + i * step, y = 268 - series[i] * 114;
            if (i > 0) {
                seg(512 + (i - 1) * step, 268 - series[i - 1] * 114, x, y, LIGHT, 3);
            }
            box(x - 3, y - 3, 6, 6, PALE);
        }
        float x = 512 + shown * step, y = 268 - series[shown] * 114;
        if ((int) (local * 4) % 2 == 0) {
            box(x - 6, y - 6, 12, 12, MID);
        }
    }

    private void pie(float t, float local, float beat) {
        panel(490, 310, 380, 170, "PIE 03");
        float total = ease((local - 1.2f) / 1.8f) * 2 * PI, angle = -PI / 2 + t * .2f;
        int hot = (int) (t / 2.5f) % SLICES;
        for (int k = 0; k < SLICES; k++) {
            float sweep = share[k] * total, middle = angle + sweep / 2;
            float push = k == hot ? 7 + 10 * beat : 0;
            float cx = 590 + cos(middle) * push, cy = 398 + sin(middle) * push;
            fan[0] = cx;
            fan[1] = cy;
            for (int i = 0; i <= ARC; i++) {
                float a = angle + sweep * i / ARC;
                fan[i * 2 + 2] = cx + cos(a) * 62;
                fan[i * 2 + 3] = cy + sin(a) * 62;
            }
            poly(PIE[k], fan);
            outline(DARK, 2, fan);
            angle += sweep;
            box(690, 346 + k * 30, 16, 16, PIE[k]);
            glowLabel(percent[k], 716, 360 + k * 30, PALE, 18);
        }
    }
}
