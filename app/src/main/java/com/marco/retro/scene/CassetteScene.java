package com.marco.retro.scene;

import com.marco.retro.R;
import android.graphics.Typeface;

/** Spinning cassette tape with VU meters. */
final class CassetteScene extends CanvasScene {
    private final String sideA = string(R.string.cassette_side);
    private final String tape = string(R.string.cassette_tape);
    private final String mixtape = string(R.string.cassette_mixtape);
    private final String leftChannel = string(R.string.cassette_left);
    private final String rightChannel = string(R.string.cassette_right);
    private void screw(float x, float y) {
        disc(x, y, 7, radial(x - 2, y - 2, 1, 9, 0xFFEEEEFF, 0xFF777777, 0xFF222222));
        seg(x - 4, y - 2, x + 4, y + 2, 0xFF222222, 1.5f);
        seg(x - 2, y + 4, x + 2, y - 4, 0xFF222222, 1.5f);
    }
    @Override
    void render(float t) {
        box(0, 0, 640, 400, linear(0, 0, 0, 400, 0xFF0D0524, 0xFF3A0F5E, 0xFF12001F));
        perspectiveGrid(t, 8, 24, 300, .45f, 1);
        for (int i = 0; i < 32; i++) {
            int h = 1 + (int) (Math.abs(sin(t * 3 + i * .7f) * sin(t * 1.7f + i * .3f)) * 18);
            for (int k = 0; k < h; k++)
                box(i * 20 + 3, 292 - k * 11, 14, 8, k < 9 ? withAlpha(.35f, CYAN) : k < 14 ? withAlpha(.4f, YEL) : withAlpha(.45f, PINK));
        }
        int[] nc = ints(CYAN, PINK, YEL);
        for (int i = 0; i < 8; i++) {
            float x = 30 + (i * 83) % 590 + sin(t * 2 + i) * 10, y = 420 - ((t * 38 + i * 62) % 460);
            g.save();
            g.translate(x, y);
            g.rotate(sin(t + i) * .25f * 180 / PI);
            disc(0, 0, 7, nc[i % 3]);
            box(4, -30, 3, 30, nc[i % 3]);
            line(nc[i % 3], 4, 6, -29, 17, -22, 16, -12);
            g.restore();
        }
        g.save();
        g.translate(320, 200 + sin(t * 1.4f) * 5);
        g.rotate(sin(t * .7f) * .015f * 180 / PI);
        g.translate(-320, -200);
        roundRect(122, 84, 412, 262, 18, base(withAlpha(.45f, 0xFF000000)));
        roundRect(114, 72, 412, 262, 18, fill(linear(114, 72, 526, 334, 0xFF5A5A6E, 0xFF23232E, 0xFF111118, 0xFF34343F)));
        roundRect(114, 72, 412, 262, 18, stroke(base(0xFF8A8AA0), 2));
        roundRect(122, 80, 396, 246, 13, stroke(base(withAlpha(.12f, WHITE)), 1));
        roundRect(142, 92, 356, 172, 9, fill(linear(0, 92, 0, 264, 0xFFFFF8E6, 0xFFE8DCC0)));
        roundRect(142, 92, 356, 26, 9, base(0xFF23232E));
        text(sideA, 156, 110, YEL, 14);
        text(tape, 396, 110, CYAN, 13);
        for (int i = 0; i < 3; i++) seg(158, 134 + i * 11, 482, 134 + i * 11, rgb(.25f, 60, 60, 90), 1);
        center(mixtape, 320, 142, 0xFF2B1D6E, 21, Typeface.create("cursive", Typeface.BOLD_ITALIC));
        int[] stripes = ints(PINK, 0xFFFF7A3C, YEL, CYAN);
        for (int i = 0; i < 4; i++) box(142, 218 + i * 11, 356, 11, stripes[i]);
        roundRect(186, 163, 268, 80, 40, base(0xFF111118));
        roundRect(186, 163, 268, 80, 40, stroke(base(0xFF555555), 3));
        float q = (t % 90) / 90;
        g.save();
        g.clipRect(188, 165, 452, 241);
        float[][] reels = {{232, 38 - q * 14}, {408, 24 + q * 14}};
        for (float[] d : reels) {
            pushOrigin(d[0], 203);
            disc(0, 0, d[1], radial(0, 0, 8, snap(d[1], 2), 0xFF2A170E, 0xFF6B3F28, 0xFF2A170E));
            popOrigin();
            for (int rad = 20; rad < d[1]; rad += 4) ring(d[0], 203, rad, rgb(.12f, 255, 200, 150), 1);
        }
        roundRect(284, 184, 72, 38, 4, base(rgb(.35f, 120, 80, 60)));
        roundRect(284, 184, 72, 38, 4, stroke(base(0xFF777777), 1));
        for (int i = 0; i < 9; i++) seg(290 + i * 7.5f, 186, 290 + i * 7.5f, i % 4 > 0 ? 192 : 198, 0xFFDDDDDD, 1);
        g.restore();
        for (int n = 0; n < 2; n++) {
            float x = n == 0 ? 232 : 408;
            disc(x, 203, 21, radial(x - 6, 197, 2, 30, WHITE, 0xFFC8C8D4, 0xFF777777));
            disc(x, 203, 12, 0xFF14141C);
            for (int i = 0; i < 6; i++) {
                float a = t * 3 + i * 1.047f;
                seg(x + cos(a) * 12, 203 + sin(a) * 12, x + cos(a) * 6, 203 + sin(a) * 6, 0xFFEEEEEE, 4);
            }
        }
        float[] mouth = floats(186, 334, 210, 278, 430, 278, 454, 334);
        poly(linear(0, 278, 0, 334, 0xFF484858, 0xFF1C1C26), mouth);
        outline(0xFF777777, 1.5f, mouth);
        line(0xFF6B3F28, 3, 196, 318, 250, 308, 390, 308, 444, 318);
        disc(236, 312, 10, 0xFF08080C);
        disc(404, 312, 10, 0xFF08080C);
        for (int x = 280; x <= 360; x += 80) { disc(x, 306, 6, 0xFF08080C); ring(x, 306, 7, 0xFF888888, 1); }
        roundRect(304, 296, 32, 20, 3, base(0xFFB98A4A));
        screw(134, 92); screw(506, 92); screw(134, 314); screw(506, 314); screw(320, 268);
        poly(withAlpha(.07f, WHITE), 150, 74, 250, 74, 170, 332, 116, 332, 116, 200);
        g.restore();
        for (int n = 0; n < 2; n++) {
            float x = n == 0 ? 20 : 520;
            int off = n * 2;
            roundRect(x, 20, 100, 48, 6, base(0xFF14101F));
            roundRect(x, 20, 100, 48, 6, stroke(base(0xFF8A8AA0), 1));
            float v = Math.abs(sin(t * 3.1f + off) * sin(t * 1.3f + off)), a = PI * 1.2f + v * PI * .6f;
            arc(x + 50, 66, 34, YEL, 2, PI * 1.2f, PI * 1.6f);
            arc(x + 50, 66, 34, PINK, 3, PI * 1.6f, PI * 1.8f);
            seg(x + 50, 66, x + 50 + cos(a) * 36, 66 + sin(a) * 36, WHITE, 2);
            text(n == 0 ? leftChannel : rightChannel, x + 6, 32, CYAN, 10);
        }
        text("PLAY ▶", 286, 40, (int) (t * 2) % 2 > 0 ? 0xFF39FF14 : 0xFF1A6B10, 18);
    }
}
