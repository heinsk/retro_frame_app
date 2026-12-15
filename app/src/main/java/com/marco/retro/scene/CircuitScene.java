package com.marco.retro.scene;

import com.marco.retro.R;
import android.graphics.Typeface;
import java.util.ArrayList;
import java.util.List;

/** Circuit board with current pulses travelling between chips. */
final class CircuitScene extends CanvasScene {
    private final String[] names = {"CPU 8-BIT", "RAM", "ROM", "I/O", string(R.string.circuit_sound)};
    CircuitScene() {
        super(1f);
    }

    private List<float[]> traces;
    private float[] total, lit;
    private int[] pulseTrace;
    private float[] pulseDist, pulseSpeed;
    private static final float[][] CHIPS = {{400, 240, 160, 120}, {110, 90, 110, 70}, {740, 80, 120, 70},
            {100, 430, 120, 74}, {730, 440, 130, 70}};
    private void buildCircuit() {
        traces = new ArrayList<float[]>();
        for (int m = 0; m < 4; m++) {
            float[] c = CHIPS[m + 1];
            boolean left = c[0] < 400, top = c[1] < 240;
            for (int i = 0; i < 5; i++) {
                float sx = left ? c[0] + c[2] : c[0], sy = c[1] + 12 + i * (c[3] - 24) / 4;
                float ex = left ? 400 : 560, ey = (top ? 252 : 300) + i * 12;
                float mx = left ? 300 - (top ? i : 4 - i) * 14 : 660 + (top ? i : 4 - i) * 14;
                float d = Math.signum(ey - sy) * 18, h = left ? 18 : -18;
                traces.add(floats(sx, sy, mx - h, sy, mx, sy + d, mx, ey - d, mx + h, ey, ex, ey));
            }
        }
        for (int i = 0; i < 9; i++) {
            float x = 420 + i * 15, a = Math.abs(i - 4) * 8, s = (i - 4) * 22;
            traces.add(floats(x, 240, x, 190 - a, x + s, 150 - a, x + s, 30));
            traces.add(floats(x, 360, x, 410 + a, x + s, 450 + a, x + s, 570));
        }
        total = new float[traces.size()];
        lit = new float[traces.size()];
        for (int k = 0; k < traces.size(); k++) {
            float[] v = traces.get(k);
            for (int i = 0; i + 3 < v.length; i += 2) total[k] += (float) Math.hypot(v[i + 2] - v[i], v[i + 3] - v[i + 1]);
        }
        pulseTrace = new int[34]; pulseDist = new float[34]; pulseSpeed = new float[34];
        for (int i = 0; i < 34; i++) {
            pulseTrace[i] = rnd.nextInt(traces.size()); pulseDist[i] = random() * 200; pulseSpeed[i] = 5 + random() * 7;
        }
    }
    private float[] along(int k, float d) {
        float[] v = traces.get(k);
        for (int i = 0; i + 3 < v.length; i += 2) {
            float len = (float) Math.hypot(v[i + 2] - v[i], v[i + 3] - v[i + 1]);
            if (d <= len) {
                float f = len > 0 ? d / len : 0;
                return floats(v[i] + (v[i + 2] - v[i]) * f, v[i + 1] + (v[i + 3] - v[i + 1]) * f);
            }
            d -= len;
        }
        return floats(v[v.length - 2], v[v.length - 1]);
    }
    @Override
    void render(float t) {
        if (traces == null) buildCircuit();
        box(0, 0, 960, 600, 0xFF031410);
        for (int x = 12; x < 960; x += 36) for (int y = 12; y < 600; y += 36) box(x, y, 3, 3, 0xFF0B2E24);
        for (int k = 0; k < traces.size(); k++) {
            float[] v = traces.get(k);
            line(0xFF11503C, 4, v);
            if (lit[k] > 0) { line(withAlpha(lit[k], 0xFF3DFFB0), 3, v); lit[k] -= .05f; }
            for (int e = 0; e < 2; e++) {
                float x = v[e == 0 ? 0 : v.length - 2], y = v[e == 0 ? 1 : v.length - 1];
                disc(x, y, 6, 0xFFB89B45);
                disc(x, y, 2.5f, 0xFF031410);
            }
        }
        int[] col = ints(CYAN, PINK, YEL, 0xFF39FF14);
        for (int i = 0; i < 34; i++) {
            pulseDist[i] += pulseSpeed[i];
            if (pulseDist[i] > total[pulseTrace[i]]) {
                lit[pulseTrace[i]] = 1;
                pulseTrace[i] = rnd.nextInt(traces.size());
                pulseDist[i] = 0;
            }
            int c = col[i % 4];
            for (int j = 7; j >= 0; j--) {
                float[] q = along(pulseTrace[i], Math.max(0, pulseDist[i] - j * 7));
                disc(q[0], q[1], j > 0 ? 3 : 5, withAlpha(1 - j / 8f, c));
                if (j == 0) { disc(q[0], q[1], 13, withAlpha(.25f, c)); disc(q[0], q[1], 2, WHITE); }
            }
        }
        for (int m = 0; m < 5; m++) {
            float x = CHIPS[m][0], y = CHIPS[m][1], w = CHIPS[m][2], h = CHIPS[m][3];
            for (float i = x + 10; i < x + w - 6; i += 15) {
                box(i, y - 7, 7, 7, 0xFFC9CED8);
                box(i, y + h, 7, 7, 0xFFC9CED8);
            }
            box(x, y, w, h, 0xFF10131A);
            g.drawRect(x, y, x + w, y + h, stroke(base(m > 0 ? 0xFF5A6478 : CYAN), 2));
            disc(x + 12, y + 12, 4, 0xFF5A6478);
            center(names[m], x + w / 2, y + h / 2 + 7, 0xFFE8ECF5, m > 0 ? 17 : 22,
                    Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
            disc(x + w - 12, y + 12, 4, (int) (t * 2 + m) % 2 > 0 ? 0xFF39FF14 : 0xFF12401C);
        }
        float[][] caps = {{290, 70}, {665, 65}, {300, 520}, {660, 535}, {60, 290}, {900, 290}};
        for (int i = 0; i < 6; i++) {
            float x = caps[i][0], y = caps[i][1];
            disc(x, y, 24, 0xFF1B2233);
            disc(x, y, 18, 0xFF2C3A5A);
            seg(x - 9, y, x + 9, y, 0xFFAAB8D8, 3);
            seg(x, y - 9, x, y + 9, 0xFFAAB8D8, 3);
            disc(x, y, 30, withAlpha(.3f + .3f * sin(t * 4 + i), col[i % 4]));
        }
    }
}
