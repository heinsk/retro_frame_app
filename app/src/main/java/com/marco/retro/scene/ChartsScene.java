package com.marco.retro.scene;

/**
 * Business graphics program of an 80s computer: bars, a line and a pie chart that
 * draw themselves in the colors of the old video cards. With music the bars and
 * the exploded slice of the pie follow the beat.
 */
final class ChartsScene extends MonitorScene {
    private static final int BLACK = 0xFF000000, WHITE_ = 0xFFFFFFFF, CYAN_ = 0xFF55FFFF, MAGENTA = 0xFFFF55FF;
    private static final int YELLOW = 0xFFFFFF55, BLUE_ = 0xFF0000AA, GRID = 0xFF3A3A80;
    private static final float CYCLE = 14;
    private static final int BARS = 8, POINTS = 24, SLICES = 4, ARC = 16;
    private static final int[] PIE = {CYAN_, MAGENTA, YELLOW, WHITE_};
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
        box(X0, Y0, X1 - X0, Y1 - Y0, 0xFF0A0A66);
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
        box(100, 90, 760, 420, BLACK);
        box(100, 90, 760, 24, BLUE_);
        label("RETRO GRAPH 1.0", 110, 108, WHITE_, 18);
        label("[F10]", 780, 108, CYAN_, 18);
        box(100, 486, 760, 24, CYAN_);
        label("640K  OK" + ((int) (t * 2) % 2 == 0 ? " _" : ""), 110, 504, BLACK, 17);
        bars(local, beat);
        line(local);
        pie(t, local, beat);
        // The picture fades in when it starts and out before it starts over.
        float cover = 1 - Math.min(ease((local) / .5f), ease((CYCLE - local) / 1.1f));
        if (cover > 0) {
            box(100, 90, 760, 420, withAlpha(cover, BLACK));
        }
    }

    private void panel(float x, float y, float w, float h, String title) {
        seg(x, y, x + w, y, CYAN_, 2);
        seg(x, y + h, x + w, y + h, CYAN_, 2);
        seg(x, y, x, y + h, CYAN_, 2);
        seg(x + w, y, x + w, y + h, CYAN_, 2);
        box(x + 10, y - 9, title.length() * 10.5f + 8, 18, BLACK);
        label(title, x + 14, y + 5, YELLOW, 16);
    }

    private void bars(float local, float beat) {
        panel(112, 130, 360, 350, "BAR 01");
        for (int i = 0; i <= 4; i++) {
            seg(140, 450 - i * 67, 462, 450 - i * 67, GRID, 1);
        }
        seg(140, 160, 140, 450, WHITE_, 2);
        seg(140, 450, 462, 450, WHITE_, 2);
        for (int i = 0; i < BARS; i++) {
            float x = 156 + (i / 2) * 76 + (i % 2) * 32;
            float grow = ease((local - .4f - i * .13f) / 1.1f);
            float h = bars[i] * 255 * grow * (1 + .12f * beat * grow);
            int color = i % 2 == 0 ? CYAN_ : MAGENTA;
            box(x, 450 - h, 28, h, color);
            // Horizontal stripes imitate the patterns of the old graphics cards.
            for (float y = 454 - h; y < 448; y += 8) {
                seg(x, y, x + 28, y, BLACK, 2);
            }
            box(x, 450 - h, 28, 3, WHITE_);
        }
        for (int i = 0; i < 4; i++) {
            label(QUARTERS[i], 164 + i * 76, 470, WHITE_, 14);
        }
    }

    private void line(float local) {
        panel(484, 130, 364, 166, "LINE 02");
        for (int i = 0; i <= 3; i++) {
            seg(506, 154 + i * 38, 836, 154 + i * 38, GRID, 1);
        }
        seg(506, 154, 506, 268, WHITE_, 2);
        seg(506, 268, 836, 268, WHITE_, 2);
        int shown = (int) (ease((local - .6f) / 5.5f) * (POINTS - 1));
        float step = 330f / (POINTS - 1);
        for (int i = 0; i <= shown; i++) {
            float x = 506 + i * step, y = 268 - series[i] * 114;
            if (i > 0) {
                seg(506 + (i - 1) * step, 268 - series[i - 1] * 114, x, y, YELLOW, 3);
            }
            box(x - 3, y - 3, 6, 6, WHITE_);
        }
        float x = 506 + shown * step, y = 268 - series[shown] * 114;
        if ((int) (local * 4) % 2 == 0) {
            box(x - 6, y - 6, 12, 12, MAGENTA);
        }
    }

    private void pie(float t, float local, float beat) {
        panel(484, 310, 364, 170, "PIE 03");
        float total = ease((local - 1.2f) / 1.8f) * 2 * PI, angle = -PI / 2 + t * .2f;
        int hot = (int) (t / 2.5f) % SLICES;
        for (int k = 0; k < SLICES; k++) {
            float sweep = share[k] * total, middle = angle + sweep / 2;
            float push = k == hot ? 7 + 10 * beat : 0;
            float cx = 574 + cos(middle) * push, cy = 398 + sin(middle) * push;
            fan[0] = cx;
            fan[1] = cy;
            for (int i = 0; i <= ARC; i++) {
                float a = angle + sweep * i / ARC;
                fan[i * 2 + 2] = cx + cos(a) * 62;
                fan[i * 2 + 3] = cy + sin(a) * 62;
            }
            poly(PIE[k], fan);
            outline(BLACK, 2, fan);
            angle += sweep;
            box(668, 346 + k * 30, 16, 16, PIE[k]);
            label(percent[k], 694, 360 + k * 30, WHITE_, 18);
        }
    }
}
