package com.marco.retro.scene;

import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import java.util.ArrayList;
import java.util.List;

/** Night city, elevated train and an original sports car. */
final class CityScene extends CanvasScene {
    CityScene() {
        super(1f);
    }

    private List<int[]> far, near;
    private List<int[]> block(int limit, int minW, int extraW, int minH, int extraH, int gap) {
        List<int[]> out = new ArrayList<int[]>();
        for (int x = 0; x < limit; ) {
            int w = minW + rnd.nextInt(extraW);
            out.add(new int[]{x, w, minH + rnd.nextInt(extraH), rnd.nextInt(4)});
            x += w + gap;
        }
        return out;
    }
    private void towers(List<int[]> list, float span, float off, boolean isNear, float t) {
        int[] neon = ints(CYAN, PINK, VIO, YEL);
        String[] signs = {"NEON", "1985", "ARCADE", "CAFE"};
        for (int i = 0; i < list.size(); i++) {
            int[] o = list.get(i);
            float w = o[1], h = o[2];
            int k = o[3];
            float px = ((o[0] - off) % span + span) % span - 160, top = 470 - h;
            if (px > 960 || px + w < 0) continue;
            // Each tower is drawn from its own origin so its gradient is constant.
            pushOrigin(px, 0);
            Paint q = isNear ? fill(linear(0, 0, w, 0, 0xFF16264F, 0xFF0A1330, 0xFF060B1E)) : base(0xFF1C2259);
            if (k == 1) g.drawPath(closed(0, 470, 0, top + 34, w, top, w, 470), q);
            else if (k == 2) {
                g.drawRect(0, top + 40, w, 470, q);
                g.drawRect(w * .18f, top, w * .82f, top + 41, q);
            } else if (k == 3) g.drawPath(closed(0, 470, w * .1f, top + 26, w / 2, top, w * .9f, top + 26, w, 470), q);
            else g.drawRect(0, top, w, 470, q);
            popOrigin();
            for (float y = top + 48; y < 458; y += 12) {
                box(px + w * .12f, y, w * .76f, 4, isNear ? 0xFF1B335C : 0xFF262F6C);
                for (int s = 0; s < 5; s++)
                    if ((i * 13 + s * 7 + (int) y) % 11 < 3)
                        box(px + w * .12f + s * w * .155f, y, w * .11f, 4,
                                isNear ? ((i + s) % 5 > 0 ? 0xFFBFE9FF : 0xFFFFD98A) : 0xFF6F7EC8);
            }
            if (isNear) {
                box(px + w * .05f, top + 46, 3, h - 46, neon[i % 3]);
                if (i % 3 == 0) {
                    int c = neon[(i + 1) % 4];
                    box(px + w * .2f, top + 70, w * .6f, 24, 0xFF0A0620);
                    g.drawRect(px + w * .2f, top + 70, px + w * .8f, top + 94, stroke(base(c), 2));
                    center(signs[i % 4], px + w / 2, top + 87, c, 13, Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
                }
            }
        }
    }
    private void wheel(float x, float y, float rad, float t) {
        disc(x, y, rad + 6, 0xFF05040C);
        disc(x, y, rad, 0xFF14141C);
        disc(x, y, rad - 7, 0xFFCFD8EA);
        disc(x, y, rad - 10, 0xFF1C2034);
        for (int i = 0; i < 5; i++) {
            float a = t * 16 + i * 1.2566f;
            seg(x, y, x + cos(a - .12f) * (rad - 8), y + sin(a - .12f) * (rad - 8), 0xFFEEF2FB, 3);
            seg(x, y, x + cos(a + .12f) * (rad - 8), y + sin(a + .12f) * (rad - 8), 0xFF9AA6C0, 3);
        }
        disc(x, y, 5, YEL);
    }
    private void car(float t) {
        g.save();
        g.translate(130, 484 + sin(t * 13) * .8f);
        poly(linear(316, 0, 830, 0, rgb(.55f, 255, 248, 200), rgb(.18f, 255, 248, 200), rgb(0, 255, 248, 200)),
                312, 42, 830, 2, 830, 100, 312, 50);
        poly(linear(316, 0, 700, 0, rgb(.65f, 255, 255, 230), rgb(0, 255, 255, 230)), 312, 43, 700, 34, 700, 68, 312, 49);
        ellipseFill(540, 82, 250, 10, 0, rgb(.14f, 255, 240, 180));
        ellipseFill(160, 82, 180, 8, 0, withAlpha(.38f, PINK));
        float f = snap(34 + random() * 30, 5);
        poly(linear(-f, 0, 0, 0, rgb(0, 45, 110, 255), 0xFF7FE9FF, WHITE), 2, 50, -f, 55, 2, 60);
        float[] body = floats(0, 58, 2, 30, 34, 27, 92, 20, 136, 4, 176, 3, 222, 26, 288, 36, 322, 49, 318, 60, 296, 64, 14, 64);
        poly(linear(0, 2, 0, 64, 0xFFFF9A8A, 0xFFFF2448, 0xFFB80A3C, 0xFF4A0220), body);
        outline(0xFFFFC2C2, 1.3f, body);
        poly(linear(110, 4, 200, 26, 0xFF050A18, 0xFF4A86B8, 0xFF060D20), 108, 22, 139, 8, 174, 7, 212, 27);
        seg(161, 6, 166, 26, 0xFFB80A3C, 5);
        seg(150, 11, 190, 24, rgb(.5f, 255, 255, 255), 2);
        poly(0xFFE01840, -8, 6, 46, 4, 50, 12, -6, 14);
        seg(-8, 6, 46, 4, 0xFFFFC2C2, 1.5f);
        poly(0xFF8A0830, 10, 13, 18, 13, 28, 28, 20, 29);
        for (int i = 0; i < 4; i++) poly(0xFF2A0414, 76 + i * 11, 34, 83 + i * 11, 34, 74 + i * 11, 48, 67 + i * 11, 48);
        line(rgb(.8f, 60, 0, 20), 1.5f, 128, 40, 216, 42, 208, 60);
        poly(WHITE, 6, 52, 300, 49, 303, 52, 6, 56);
        poly(0xFF12061A, 20, 62, 300, 60, 318, 60, 314, 68, 24, 70);
        seg(96, 69, 232, 68, CYAN, 3);
        box(1, 32, 16, 9, 0xFFFF5A3C);
        poly(0xFFF4FDFF, 292, 39, 318, 48, 294, 47);
        disc(312, 46, 4, 0xFFFFFCE0);
        wheel(60, 62, 24, t);
        wheel(258, 62, 24, t);
        g.restore();
    }
    @Override
    void render(float t) {
        if (far == null) {
            far = block(1200, 40, 50, 150, 200, 4);
            near = block(1300, 80, 60, 160, 230, 28);
        }
        box(0, 0, 960, 600, linear(0, 0, 0, 470, 0xFF03071A, 0xFF1A1250, 0xFF4A1D70, 0xFFA0307A));
        for (int i = 0; i < 80; i++) box((i * 97) % 960, (i * 53) % 170, 2, 2, WHITE);
        disc(800, 90, 34, 0xFFFFE9C0);
        towers(far, 1200, t * 16, false, t);
        towers(near, 1300, t * 48, true, t);
        box(0, 416, 960, 8, 0xFF3A4270);
        for (float x = 60 - (t * 60) % 240; x < 960; x += 240) box(x, 424, 10, 46, 0xFF2A3158);
        float tx = (t * 220) % 1600 - 450;
        for (int i = 0; i < 4; i++) {
            float x = tx + i * 108;
            box(x, 388, 102, 28, 0xFFDFE6F5);
            box(x + 8, 394, 86, 10, 0xFF12204A);
            box(x, 408, 102, 3, CYAN);
        }
        box(0, 470, 960, 130, linear(0, 470, 0, 600, 0xFF1A1D33, 0xFF06070E));
        box(0, 470, 960, 4, CYAN);
        int[] shine = ints(CYAN, PINK, VIO);
        for (int i = 0; i < 22; i++) {
            float x = ((i * 89 - t * 48) % 1100 + 1100) % 1100 - 60;
            box(x, 478, 5, 30 + (i * 17) % 70, withAlpha(.14f, shine[i % 3]));
        }
        for (float x = -((t * 560) % 140); x < 960; x += 140) box(x, 578, 70, 6, WHITE);
        car(t);
        for (int i = 0; i < 12; i++) {
            float x = ((i * 137 - t * 900) % 1100 + 1100) % 1100 - 60, y = 486 + (i * 19) % 100;
            seg(x, y, x + 70, y, rgb(.25f, 180, 220, 255), 1.5f);
        }
    }
}
