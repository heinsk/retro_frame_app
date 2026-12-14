package com.marco.retro.scene;

import com.marco.retro.R;
import android.graphics.Color;
import java.util.Locale;

/** Cycles through a 3D surface, the Lorenz attractor and rose curves. */
final class MathPlotScene extends CanvasScene {
    private final String[] titles = {
            string(R.string.plot_surface),
            string(R.string.plot_lorenz),
            string(R.string.plot_rose)};
    private final String[] formulas = {"z = cos(1.2r - t) / (1 + r/4)", "x'=10(y-x)  y'=x(28-z)-y  z'=xy-8z/3",
                "r = R cos(kθ)   k = 3, 4, 7"};
    MathPlotScene() {
        super(1f);
    }

    @Override
    public boolean clockOnTop() {
        return true;
    }

    private static final int MESH = 26;
    // Buffers reused on every frame.
    private final float[][][] pt = new float[MESH + 1][MESH + 1][2];
    private final float[] l = new float[(MESH + 1) * 2];
    private final float[] roseLine = new float[1002];
    private float[][] lorenzPts;
    private float t0 = -1;
    private static int hue(float h) {
        float c = .76f, x = c * (1 - Math.abs((h / 60) % 2 - 1)), m = .24f;
        float r = 0, gg = 0, b = 0;
        if (h < 180) { gg = c; b = x; } else if (h < 240) { gg = x; b = c; } else if (h < 300) { r = x; b = c; } else { r = c; b = x; }
        return Color.rgb((int) ((r + m) * 255), (int) ((gg + m) * 255), (int) ((b + m) * 255));
    }
    private void surface(float t) {
        int n = MESH;
        float a = t * .35f;
        for (int i = 0; i <= n; i++) {
            for (int j = 0; j <= n; j++) {
                float u = (i / (float) n - .5f) * 16, v = (j / (float) n - .5f) * 16, r = (float) Math.hypot(u, v);
                float h = cos(r * 1.2f - t * 2.5f) * 3.2f / (1 + r * .25f);
                float x = u * cos(a) - v * sin(a), z = u * sin(a) + v * cos(a), s = 900 / (30 + z * .8f);
                pt[i][j][0] = 480 + x * s * 1.15f;
                pt[i][j][1] = 330 + (z * .42f - h) * s;
            }
        }
        for (int i = 0; i <= n; i++) {
            for (int j = 0; j <= n; j++) { l[j * 2] = pt[i][j][0]; l[j * 2 + 1] = pt[i][j][1]; }
            line(hue(180 + i * 140f / n), 2, l);
        }
        for (int j = 0; j <= n; j++) {
            for (int i = 0; i <= n; i++) { l[i * 2] = pt[i][j][0]; l[i * 2 + 1] = pt[i][j][1]; }
            line(withAlpha(.55f, PINK), 1.5f, l);
        }
    }
    private void lorenz(float t, float u) {
        if (lorenzPts == null) {
            lorenzPts = new float[2600][3];
            float x = .1f, y = 0, z = 0, h = .008f;
            for (int i = 0; i < 2600; i++) {
                float dx = 10 * (y - x), dY = x * (28 - z) - y, dz = x * y - 8f / 3 * z;
                x += dx * h; y += dY * h; z += dz * h;
                lorenzPts[i] = floats(x, y, z);
            }
        }
        float a = t * .4f, ex = 0, ey = 0;
        int n = Math.min(2600, 200 + (int) (u * 420));
        int[] cols = ints(CYAN, VIO, PINK, YEL);
        for (int k = 0; k < n - 1; k += 80) {
            int count = Math.min(n, k + 81) - k;
            float[] v = new float[count * 2];
            for (int i = 0; i < count; i++) {
                float[] q = lorenzPts[k + i];
                ex = 480 + (q[0] * cos(a) - q[1] * sin(a)) * 10.5f;
                ey = 560 - q[2] * 9.6f;
                v[i * 2] = ex; v[i * 2 + 1] = ey;
            }
            int c = cols[(k / 320) % 4];
            line(withAlpha(.3f, c), 6, v);
            line(c, 1.8f, v);
        }
        disc(ex, ey, 6, WHITE);
    }
    private void rose(float t, float u) {
        float cx = 480, cy = 310;
        for (int r = 60; r <= 240; r += 60) ring(cx, cy, r, withAlpha(.3f, CYAN), 1);
        for (int a = 0; a < 12; a++)
            seg(cx, cy, cx + cos(a * PI / 6) * 250, cy + sin(a * PI / 6) * 250, withAlpha(.2f, CYAN), 1);
        float[][] curves = {{4, 240}, {7, 170}, {3, 105}};
        int[] cols = ints(PINK, YEL, CYAN);
        for (int m = 0; m < 3; m++) {
            float end = Math.min(1, u / 4) * 2 * PI;
            float[] v = roseLine;
            for (int i = 0; i <= 500; i++) {
                float q = end * i / 500, r = curves[m][1] * cos(curves[m][0] * q), o = q + t * (m % 2 > 0 ? -.3f : .3f);
                v[i * 2] = cx + r * cos(o);
                v[i * 2 + 1] = cy + r * sin(o);
            }
            line(withAlpha(.25f, cols[m]), 9, v);
            line(cols[m], 2.5f, v);
        }
    }
    @Override
    void render(float now) {
        if (t0 < 0) t0 = now;
        float t = Math.max(0, now - t0);
        int which = (int) (t / 8) % 3;
        float u = t % 8;
        box(0, 0, 960, 600, linear(0, 0, 0, 600, 0xFF0D0524, 0xFF2A0A4A, 0xFF12001F));
        for (int x = 0; x <= 960; x += 48) seg(x, 0, x, 600, withAlpha(.13f, VIO), 1);
        for (int y = 12; y <= 600; y += 48) seg(0, y, 960, y, withAlpha(.13f, VIO), 1);
        if (which == 0) surface(t); else if (which == 1) lorenz(t, u); else rose(t, u);
        text(titles[which], 30, 70, YEL, 28);
        text(formulas[which], 30, 102, CYAN, 18);
        text("> PLOT" + ((int) (t * 2) % 2 > 0 ? "_" : ""), 30, 576, 0xFF39FF14, 18);
        text(String.format(Locale.US, "t = %.2f", t % 100), 790, 576, VIO, 18);
    }
}
