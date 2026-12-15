package com.marco.retro.scene;

import com.marco.retro.R;
import android.graphics.Typeface;
import java.util.Arrays;
import java.util.Comparator;

/** Spaceship cockpit with asteroids and hyperspace jumps. */
final class CockpitScene extends CanvasScene {
    private final String shields = string(R.string.cockpit_shields);
    private final String speed = string(R.string.cockpit_speed);
    private final String energy = string(R.string.cockpit_energy);
    private final String jump = string(R.string.cockpit_jump);
    private final String cruise = string(R.string.cockpit_cruise);
    CockpitScene() {
        super(1f);
    }

    @Override
    public boolean clockOnTop() {
        return true;
    }

    private static final float[][] NEBULAE = {{220, 150, 300}, {720, 300, 340}, {520, 80, 200}};
    /** Asteroids are painted from the farthest to the nearest (index 2 is depth). */
    private static final Comparator<float[]> FARTHEST_FIRST = new Comparator<float[]>() {
        @Override
        public int compare(float[] a, float[] b) {
            return Float.compare(b[2], a[2]);
        }
    };
    private final float[] rockOutline = new float[20];
    private float[][] cs, ast;
    private float[] rock(float z) {
        float[] k = new float[16];
        k[0] = (random() < .5f ? -1 : 1) * (.3f + random()); k[1] = random() * 1.6f - .8f; k[2] = z; k[3] = random() * 6; k[4] = random() - .5f;
        for (int i = 0; i < 10; i++) k[5 + i] = .65f + random() * .55f;
        return k;
    }
    private void outside(float t, float cx, float cy, float warp) {
        box(0, 0, 960, 600, 0xFF01020A);
        int[] nc = ints(rgb(.35f, 120, 40, 170), rgb(.3f, 20, 100, 170), rgb(.2f, 200, 60, 110));
        for (int i = 0; i < 3; i++) {
            float x = NEBULAE[i][0] + cx - 480, y = NEBULAE[i][1] + cy - 220;
            pushOrigin(x, y);
            disc(0, 0, NEBULAE[i][2], radial(0, 0, 0, NEBULAE[i][2], nc[i], withAlpha(0, nc[i])));
            popOrigin();
        }
        for (float[] s : cs) {
            float o = s[2];
            s[2] -= .003f + warp * .045f;
            if (s[2] < .04f) { s[0] = random() * 2 - 1; s[1] = random() * 2 - 1; s[2] = 1; continue; }
            float oz = o + warp * .22f;
            seg(cx + s[0] / oz * 260, cy + s[1] / oz * 170, cx + s[0] / s[2] * 260 + 1, cy + s[1] / s[2] * 170,
                    warp > .3f ? 0xFFBFE0FF : withAlpha(1.1f - s[2], WHITE), 1 + (1 - s[2]) * 2.5f);
        }
        if (warp > .05f) {
            pushOrigin(cx, cy);
            opacity = warp * .7f;
            disc(0, 0, 260, radial(0, 0, 0, 260, rgb(1, 200, 230, 255), rgb(0, 40, 90, 255)));
            opacity = 1;
            popOrigin();
        }
        if (warp < .5f) {
            opacity = 1 - warp * 2;
            float px = cx + 260, py = cy - 60;
            pushOrigin(px, py);
            clipCircle(0, 0, 105);
            box(-105, -105, 210, 210, radial(-45, -45, 8, 150, 0xFFBFE8FF, 0xFF2A6FB8, 0xFF050B22));
            popOrigin();
            ring(px, py, 108, rgb(.35f, 120, 200, 255), 6);
            pushOrigin(cx + 110, cy - 135);
            disc(0, 0, 18, radial(-7, -7, 2, 26, 0xFFEEEEEE, 0xFF333333));
            popOrigin();
            float mx = cx - 230 + sin(t * .2f) * 25, my = cy - 40;
            pushOrigin(mx, my);
            poly(linear(0, -25, 0, 25, 0xFF8B93A8, 0xFF232838), -130, 8, -20, -18, 90, -6, 120, 6, 20, 20);
            popOrigin();
            poly(0xFF3A4258, mx - 30, my - 16, mx - 14, my - 34, mx + 22, my - 32, mx + 28, my - 13);
            for (int i = 0; i < 12; i++) box(mx - 80 + i * 13, my + 4, 4, 2, (i + (int) (t * 2)) % 5 > 0 ? 0xFFFFE9A8 : 0xFF444444);
            opacity = 1;
        }
        Arrays.sort(ast, FARTHEST_FIRST);
        for (int n = 0; n < ast.length; n++) {
            float[] k = ast[n];
            k[2] -= .006f + warp * .03f;
            k[3] += k[4] * .05f;
            float x = cx + k[0] / k[2] * 230, y = cy + k[1] / k[2] * 160, s = 14 / k[2];
            if (k[2] < .1f || x < -120 || x > 1080 || y < -120 || y > 720) { ast[n] = rock(1.2f); continue; }
            float[] v = rockOutline;
            for (int i = 0; i < 10; i++) {
                v[i * 2] = cos(k[3] + i * .628f) * s * k[5 + i];
                v[i * 2 + 1] = sin(k[3] + i * .628f) * s * k[5 + i];
            }
            float size = Math.max(4, snap(s, 4));
            pushOrigin(x, y);
            poly(radial(-size * .4f, -size * .4f, 1, size * 1.6f, 0xFF9A8F86, 0xFF4A4240, 0xFF141113), v);
            popOrigin();
            disc(x + cos(k[3]) * s * .35f, y + sin(k[3]) * s * .35f, s * .18f, withAlpha(.35f, 0xFF000000));
        }
    }
    private void frameParts(float warp) {
        int[] m = ints(0xFF07080D, 0xFF565F74, 0xFF1B1F2B, 0xFF0A0C12);
        float[] roof = floats(0, 0, 960, 0, 960, 48, 690, 74, 270, 74, 0, 48);
        poly(linear(0, 0, 0, 80, m), roof);
        outline(0xFF000000, 3, roof);
        line(warp > .1f ? 0xFF9FD0FF : 0xFF77819A, 2, 0, 48, 270, 74, 690, 74, 960, 48);
        for (int k = 0; k < 2; k++) {
            float o = k * 960, d = k > 0 ? -1 : 1;
            float[] strut = floats(o, 0, o + d * 62, 0, o + d * 196, 430, o, 515);
            poly(linear(o, 0, o + d * 190, 0, m), strut);
            outline(0xFF000000, 3, strut);
            seg(o + d * 62, 0, o + d * 196, 430, warp > .1f ? 0xFF9FD0FF : 0xFF7D879E, 3);
            seg(o + d * 34, 0, o + d * 150, 440, 0xFF05060A, 6);
            poly(linear(o + d * 62, 50, o + d * 240, 80, 0xFF3A4154, 0xFF141824),
                    o + d * 62, 56, o + d * 84, 66, o + d * 292, 73, o + d * 270, 74);
            for (int i = 0; i < 9; i++) {
                disc(o + d * (16 + i * 16), 34 + i * 49, 4, 0xFF99A2B8);
                disc(o + d * (16 + i * 16), 34 + i * 49, 1.5f, 0xFF222222);
            }
        }
    }
    private void dash(float t, float warp) {
        float[] board = floats(0, 515, 196, 430, 318, 400, 642, 400, 764, 430, 960, 515, 960, 600, 0, 600);
        poly(linear(0, 380, 0, 600, 0xFF6A7289, 0xFF2B303E, 0xFF0A0B10), board);
        outline(0xFF000000, 3, board);
        line(0xFFAAB3C8, 3, 0, 515, 196, 430, 318, 400, 642, 400, 764, 430, 960, 515);
        float[] screen = floats(345, 418, 615, 418, 642, 548, 318, 548);
        poly(0xFF04110E, screen);
        outline(0xFF636C83, 5, screen);
        for (int i = 0; i < 8; i++) {
            float u = (i / 8f + t * .25f) % 1, y = 420 + u * u * 126;
            seg(345 - (y - 418) * .2f, y, 615 + (y - 418) * .2f, y, rgb(u, 40, 200, 120), 1.5f);
        }
        for (int i = -5; i <= 5; i++) seg(480 + i * 16, 420, 480 + i * 30, 546, rgb(.35f, 40, 200, 120), 1);
        float a = t * .8f;
        float[][] m = {{0, -1, 0}, {1, .5f, 0}, {-1, .5f, 0}, {0, .1f, .5f}};
        float[][] q = new float[4][];
        for (int i = 0; i < 4; i++)
            q[i] = floats(480 + (m[i][0] * cos(a) + m[i][2] * sin(a)) * 48,
                    482 + m[i][1] * 36 + (m[i][2] * cos(a) - m[i][0] * sin(a)) * 10);
        int[][] edges = {{0, 1}, {0, 2}, {1, 2}, {0, 3}, {1, 3}, {2, 3}};
        for (int[] e : edges) seg(q[e[0]][0], q[e[0]][1], q[e[1]][0], q[e[1]][1], 0xFF5CFFB0, 2.5f);
        text(shields, 438, 540, 0xFF5CFFB0, 13);
        for (int k = 0; k < 2; k++) {
            float x = k == 0 ? 225 : 735, y = 500;
            disc(x, y, 60, radial(x, y - 15, 5, 75, 0xFF141A28, 0xFF030408));
            ring(x, y, 61, 0xFF8C95AB, 8);
            ring(x, y, 68, 0xFF14161E, 5);
            for (int i = 0; i <= 10; i++) {
                float an = 2.36f + i * .47f;
                seg(x + cos(an) * 44, y + sin(an) * 44, x + cos(an) * 52, y + sin(an) * 52, i > 7 ? 0xFFFF4D4D : 0xFFDFE6F5, 2);
            }
            float v = Math.min(1, .45f + sin(t * .9f + k * 2) * .15f + warp * .5f), an = 2.36f + v * 4.7f;
            arc(x, y, 38, k > 0 ? 0xFFFFB347 : CYAN, 6, 2.36f, an);
            seg(x, y, x + cos(an) * 46, y + sin(an) * 46, 0xFFFF6B35, 4);
            disc(x, y, 6, 0xFFCFD6E6);
            text(String.valueOf((int) (v * 999)), x - 14, y + 30, WHITE, 16);
            String label = k == 0 ? speed : energy;
            text(label, x - label.length() * 4, y + 48, 0xFF8C95AB, 12);
        }
        int[] lamp = ints(0xFFFF3B3B, YEL, 0xFF39FF14);
        for (int k = 0; k < 2; k++) {
            float ox = k > 0 ? 800 : 28;
            float[] panel = floats(ox, 532, ox + 132, 528, ox + 136, 592, ox - 4, 594);
            poly(0xFF10131C, panel);
            outline(0xFF596176, 2, panel);
            for (int i = 0; i < 18; i++) {
                float x = ox + 10 + (i % 6) * 20, y = 538 + (i / 6) * 18;
                boolean on = (i * 7 + (int) (t * 3 + k * 2)) % 7 < 3;
                int c = lamp[i % 3];
                if (on) disc(x + 7, y + 5, 11, radial(x + 7, y + 5, 0, 11, withAlpha(.5f, c), withAlpha(0, c)));
                box(x, y, 14, 10, on ? c : 0xFF2B303D);
            }
        }
        g.save();
        g.clipRect(360, 552, 600, 600);
        disc(480, 580, 62, 0xFF03140C);
        ring(480, 580, 30, 0xFF1F8A5A, 1);
        ring(480, 580, 48, 0xFF1F8A5A, 1);
        float s = t * 2.2f;
        seg(480, 580, 480 + cos(s) * 62, 580 + sin(s) * 62, 0xFF39FF14, 2);
        for (int i = 0; i < 5; i++)
            disc(480 + cos(i * 2.3f + t * .1f) * (20 + i * 8), 580 + sin(i * 2.3f + t * .1f) * 20, 3, i > 0 ? 0xFF39FF14 : 0xFFFF4D4D);
        g.restore();
        arc(480, 580, 63, 0xFF636C83, 4, PI, 2 * PI);
        for (int k = 0; k < 2; k++) {
            float x = k > 0 ? 648 : 312, d = sin(t * .5f + k) * 14;
            seg(x, 600, x + d, 516, 0xFF05060A, 26);
            seg(x, 600, x + d, 516, 0xFF4A5265, 14);
            pushOrigin(x + d, 0);
            poly(linear(-20, 0, 20, 0, 0xFF111111, 0xFF666F85, 0xFF111111),
                    -17, 522, -20, 474, -8, 458, 12, 460, 19, 478, 15, 522);
            popOrigin();
            disc(x + d + (k > 0 ? -7 : 7), 470, 6, 0xFFFF3B3B);
        }
    }
    private void hud(float t, float cx, float cy, float warp) {
        int c = rgb(.85f, 92, 255, 176);
        ring(480, 220, 34, c, 2);
        ring(480, 220, 4, c, 2);
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] d : dirs) seg(480 + d[0] * 26, 220 + d[1] * 26, 480 + d[0] * 58, 220 + d[1] * 58, c, 2);
        for (int s = -1; s <= 1; s += 2) {
            line(c, 2, 480 + s * 120, 160, 480 + s * 140, 160, 480 + s * 140, 280, 480 + s * 120, 280);
            for (int i = 0; i < 9; i++) {
                float y = 168 + ((i * 13 + t * 30) % 104);
                seg(480 + s * 140, y, 480 + s * 132, y, c, 1);
            }
        }
        center(warp > .05f ? jump : cruise, 480, 320, c, 16, Typeface.MONOSPACE);
        float[] k = ast[ast.length - 1];
        if (warp < .1f) {
            float x = cx + k[0] / k[2] * 230, y = cy + k[1] / k[2] * 160, s = 14 / k[2] + 8;
            if (x > 200 && x < 760 && y > 90 && y < 370) {
                for (int i = -1; i <= 1; i += 2)
                    for (int j = -1; j <= 1; j += 2)
                        line(YEL, 2, x + i * s, y + j * (s - 10), x + i * s, y + j * s, x + i * (s - 10), y + j * s);
                text((int) (k[2] * 900) + " m", x + s + 6, y, YEL, 12);
            }
        }
    }
    @Override
    void render(float t) {
        if (cs == null) {
            cs = new float[420][]; for (int i = 0; i < 420; i++) cs[i] = floats(random() * 2 - 1, random() * 2 - 1, random());
            ast = new float[7][]; for (int i = 0; i < 7; i++) ast[i] = rock(.2f + random());
        }
        float c = t % 12, warp = c > 8.5f ? sin((c - 8.5f) / 3.5f * PI) : 0, sh = warp * 4;
        float cx = 480 + sin(t * .5f) * 30, cy = 220 + cos(t * .37f) * 16;
        g.save();
        outside(t, cx, cy, warp);
        g.translate((random() - .5f) * sh, (random() - .5f) * sh);
        poly(withAlpha(.035f, WHITE), 190, 74, 340, 74, 200, 400, 140, 300);
        hud(t, cx, cy, warp);
        frameParts(warp);
        dash(t, warp);
        g.restore();
    }
}
