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

    // ---- destinations: after every hyperspace jump the ship arrives somewhere else ----
    private static final float CYCLE = 12, JUMP_PEAK_OFFSET = 1.75f, ARRIVAL_START = 1.67f;
    private static final int DESTINATIONS = 5;
    /** Nebula colors of each destination. */
    private static final int[][] NEBULA_COLORS = {
        {rgb(.35f, 120, 40, 170), rgb(.3f, 20, 100, 170), rgb(.2f, 200, 60, 110)},     // blue planet
        {rgb(.4f, 200, 70, 30), rgb(.3f, 160, 40, 40), rgb(.22f, 220, 150, 40)},       // red desert
        {rgb(.32f, 20, 150, 120), rgb(.3f, 40, 90, 170), rgb(.2f, 120, 200, 90)},      // ringed giant
        {rgb(.38f, 190, 40, 170), rgb(.3f, 90, 40, 200), rgb(.2f, 40, 120, 220)},      // violet night side
        {rgb(.35f, 230, 160, 40), rgb(.3f, 200, 90, 40), rgb(.2f, 255, 220, 120)},     // a star behind a planet
    };
    /** Whether the destination has an asteroid field. */
    private static final boolean[] ROCKS = {true, true, true, false, false};
    /** Seconds since the last jump flash, the destination being shown and the text of its sector. */
    private float ts;
    private int dest, lastJump = Integer.MIN_VALUE;
    private String sectorText = "";
    private final String sector = string(R.string.cockpit_sector);

    /** Non-negative remainder (Math.floorMod needs Android 7). */
    private static int mod(int a, int b) {
        int r = a % b;
        return r < 0 ? r + b : r;
    }

    private static float clamp(float v) {
        return v < 0 ? 0 : v > 1 ? 1 : v;
    }

    private static float ease(float v) {
        return v * v * (3 - 2 * v);
    }

    private static float hash(int a, int b) {
        int h = a * 374761393 + b * 668265263;
        h = (h ^ (h >>> 13)) * 1274126177;
        return ((h ^ (h >>> 16)) & 0xFFFF) / 65535f;
    }

    /** What the ship sees after a jump; {@code grow} goes from small to 1 as it approaches. */
    private void scenery(float t, float cx, float cy, float grow) {
        switch (dest) {
            case 0: bluePlanet(t, cx, cy, grow); break;
            case 1: redDesert(t, cx, cy, grow); break;
            case 2: ringedGiant(t, cx, cy, grow); break;
            case 3: violetNight(t, cx, cy, grow); break;
            default: starAndEclipse(t, cx, cy, grow);
        }
    }

    private void ball(float r, int light, int mid, int dark) {
        clipCircle(0, 0, r);
        box(-r, -r, 2 * r, 2 * r, radial(-r * .43f, -r * .43f, r * .08f, r * 1.43f, light, mid, dark));
    }

    private void bluePlanet(float t, float cx, float cy, float grow) {
        float px = cx + 260, py = cy - 60, r = 105 * grow;
        pushOrigin(px, py);
        ball(r, 0xFFBFE8FF, 0xFF2A6FB8, 0xFF050B22);
        popOrigin();
        ring(px, py, r + 3, rgb(.35f, 120, 200, 255), 6);
        pushOrigin(cx + 110, cy - 135);
        disc(0, 0, 18, radial(-7, -7, 2, 26, 0xFFEEEEEE, 0xFF333333));
        popOrigin();
        station(t, cx - 230 + sin(t * .2f) * 25, cy - 40);
    }

    private void redDesert(float t, float cx, float cy, float grow) {
        float px = cx + 170, py = cy + 10, r = 120 * grow;
        pushOrigin(px, py);
        ball(r, 0xFFFFC38A, 0xFFB5441E, 0xFF1A0705);
        for (int i = 0; i < 4; i++) {                                           // dunes and canyons
            float y = -r * .55f + i * r * .36f;
            seg(-r, y + 12 * sin(i * 1.7f), r, y - 10 * cos(i), withAlpha(.18f, 0xFF3A0F06), 8 + i * 2);
        }
        for (int i = 0; i < 6; i++) {
            float a = hash(i, 5) * 6.28f, d = hash(i, 6) * r * .7f;
            ring(cos(a) * d, sin(a) * d, r * (.05f + .05f * hash(i, 7)), withAlpha(.35f, 0xFF2A0A04), 2);
        }
        popOrigin();
        ring(px, py, r + 3, rgb(.3f, 255, 150, 80), 6);
        float mx = cx - 220 + sin(t * .25f) * 18, my = cy - 120;
        disc(mx, my, 17, radial(mx - 5, my - 5, 2, 24, 0xFFD8CFC4, 0xFF3A322D));
        disc(cx - 110 + cos(t * .3f) * 12, cy + 55, 8, radial(cx - 113, cy + 52, 1, 12, 0xFFE0B8A0, 0xFF3A2218));
    }

    private void ringedGiant(float t, float cx, float cy, float grow) {
        float px = cx + 150, py = cy - 30, r = 105 * grow;
        float[] widths = {10, 4, 7};
        for (int pass = 0; pass < 2; pass++) {                                  // far half of the rings, planet, near half
            if (pass == 1) {
                pushOrigin(px, py);
                ball(r, 0xFFFFE7B0, 0xFFC98A45, 0xFF2B1608);
                for (int i = 0; i < 7; i++) {
                    box(-r, -r + r * (.14f + .27f * i), 2 * r, r * .1f, withAlpha(.22f, i % 2 == 0 ? 0xFF8A4A1F : 0xFFFFF0C8));
                }
                popOrigin();
            }
            for (int k = 0; k < 3; k++) {
                float rr = r * (1.75f + .22f * k);
                ellipseArc(px, py, rr, rr * .24f, -.3f, pass == 0 ? PI : 0, pass == 0 ? 2 * PI : PI,
                        withAlpha(.8f - k * .15f, k == 1 ? 0xFFF4DDB0 : 0xFFB98A55), widths[k] * grow);
            }
        }
        station(t, cx - 250, cy + 40 + sin(t * .3f) * 10);
    }

    private void violetNight(float t, float cx, float cy, float grow) {
        float px = cx + 190, py = cy - 15, r = 118 * grow;
        pushOrigin(px, py);
        ball(r, 0xFFE2B8FF, 0xFF6A2FB8, 0xFF06031A);
        for (int i = 0; i < 70; i++) {                                          // cities on the night side
            float a = hash(i, 3) * 6.28f, d = (float) Math.sqrt(hash(i, 4)) * r * .93f;
            float x = cos(a) * d, y = sin(a) * d;
            if ((x + y) * -.7f / r > -.1f) {
                continue;
            }
            float blink = .5f + .5f * sin(t * 2 + i);
            disc(x, y, 1.3f, withAlpha(.45f + .5f * blink, i % 3 == 0 ? 0xFFFFF0B0 : 0xFFFFB347));
        }
        popOrigin();
        ring(px, py, r + 2, rgb(.4f, 200, 140, 255), 5);
        pushOrigin(cx - 200 + cos(t * .2f) * 14, cy - 110);
        disc(0, 0, 12, radial(-4, -4, 1, 17, 0xFFEEDDFF, 0xFF2A1844));
        popOrigin();
    }

    private void starAndEclipse(float t, float cx, float cy, float grow) {
        float sx = cx + 190, sy = cy - 120;
        disc(sx, sy, 280, radial(sx, sy, 0, 280, rgb(.8f, 255, 235, 170), rgb(0, 255, 160, 60)));
        for (int i = 0; i < 12; i++) {                                          // rays that turn slowly
            float a = t * .06f + i * .5236f;
            seg(sx + cos(a) * 60, sy + sin(a) * 60, sx + cos(a) * (150 + 60 * (i % 2)), sy + sin(a) * (150 + 60 * (i % 2)),
                    rgb(.22f, 255, 240, 190), 2);
        }
        seg(sx - 230, sy, sx + 230, sy, rgb(.35f, 255, 240, 200), 2);
        seg(sx, sy - 160, sx, sy + 160, rgb(.25f, 255, 240, 200), 1.5f);
        disc(sx, sy, 46, radial(sx, sy, 0, 46, 0xFFFFFFFF, 0xFFFFE08A));
        float px = cx + 110, py = cy - 20, r = 62 * grow;                       // a dark planet crossing the light
        disc(px, py, r, 0xFF05060A);
        arc(px, py, r, rgb(.9f, 255, 215, 120), 4, -1.9f, -.2f);
        arc(px, py, r + 5, rgb(.3f, 255, 200, 100), 5, -1.7f, -.4f);
    }

    private void station(float t, float mx, float my) {
        pushOrigin(mx, my);
        poly(linear(0, -25, 0, 25, 0xFF8B93A8, 0xFF232838), -130, 8, -20, -18, 90, -6, 120, 6, 20, 20);
        popOrigin();
        poly(0xFF3A4258, mx - 30, my - 16, mx - 14, my - 34, mx + 22, my - 32, mx + 28, my - 13);
        for (int i = 0; i < 12; i++) box(mx - 80 + i * 13, my + 4, 4, 2, (i + (int) (t * 2)) % 5 > 0 ? 0xFFFFE9A8 : 0xFF444444);
    }
    private float[] rock(float z) {
        float[] k = new float[16];
        k[0] = (random() < .5f ? -1 : 1) * (.3f + random()); k[1] = random() * 1.6f - .8f; k[2] = z; k[3] = random() * 6; k[4] = random() - .5f;
        for (int i = 0; i < 10; i++) k[5 + i] = .65f + random() * .55f;
        return k;
    }
    private void outside(float t, float cx, float cy, float warp) {
        box(0, 0, 960, 600, 0xFF01020A);
        int[] nc = NEBULA_COLORS[dest];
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
        if (ts > ARRIVAL_START && ts < ARRIVAL_START + 1.8f && warp < .5f) {            // shock wave when the jump ends
            float q = (ts - ARRIVAL_START) / 1.8f;
            ring(cx, cy, 40 + q * 520, rgb((1 - q) * .55f, 200, 230, 255), 3 + 5 * (1 - q));
        }
        if (warp < .5f) {
            float e = ease(clamp((ts - ARRIVAL_START) / 4.5f));
            opacity = (1 - warp * 2) * clamp((ts - ARRIVAL_START) / 1.4f);
            scenery(t, cx, cy, .4f + .6f * e);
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
            if (!ROCKS[dest]) {
                continue;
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
        if (ts > 2 && ts < 7 && warp < .05f) {
            float a = clamp(Math.min(ts - 2, 7 - ts));
            center(sectorText, 480, 342, rgb(a * .9f, 92, 255, 176), 14, Typeface.MONOSPACE);
        }
        float[] k = ast[ast.length - 1];
        if (warp < .1f && ROCKS[dest]) {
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
        float clock = t + JUMP_PEAK_OFFSET;                                    // the destination changes at the flash
        int jumps = (int) Math.floor(clock / CYCLE);
        ts = clock - jumps * CYCLE;
        dest = mod(jumps, DESTINATIONS);
        if (jumps != lastJump) {
            lastJump = jumps;
            sectorText = sector + " " + (100 + mod(jumps * 37, 900));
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
