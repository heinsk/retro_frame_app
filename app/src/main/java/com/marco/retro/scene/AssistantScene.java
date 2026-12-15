package com.marco.retro.scene;

import com.marco.retro.R;
import android.graphics.Typeface;
import java.util.Locale;

/** Holographic assistant display; it neither listens nor answers. */
final class AssistantScene extends CanvasScene {
    private final String hello = string(R.string.assistant_hello);
    private final String waiting = string(R.string.assistant_waiting);
    private final String signal = string(R.string.assistant_signal);
    private final String[] names = {
            string(R.string.assistant_core),
            string(R.string.assistant_memory),
            string(R.string.assistant_network),
            string(R.string.assistant_sensors)};
    @Override
    void render(float t) {
        box(0, 0, 640, 400, linear(0, 0, 0, 400, 0xFF0D0524, 0xFF3A0F5E, 0xFF12001F));
        perspectiveGrid(t, 9, 22, 285, .55f, 1.5f);
        seg(0, 285, 640, 285, PINK, 2);
        float talk = (t % 8) < 4 ? 1 : .15f, cx = 320, cy = 180;
        float[][] rings = {{150, 3, .2f, 3}, {132, 8, -.5f, 5}, {112, 4, .9f, 2}, {92, 12, -.3f, 9}, {70, 3, 1.4f, 4}};
        int[] rc = ints(PINK, VIO, CYAN, withAlpha(.55f, YEL), PINK);
        for (int n = 0; n < 5; n++) {
            float[] d = rings[n];
            for (int i = 0; i < (int) d[3]; i++) {
                float s = t * d[2] + i * 6.283f / d[3];
                arc(cx, cy, d[0], rc[n], d[1], s, s + 6.283f / d[3] * .65f);
            }
        }
        int[] wave = ints(CYAN, YEL, PINK);
        for (int i = 0; i < 72; i++) {
            float a = i * .0873f, h = 6 + talk * Math.abs(sin(t * 9 + i * .9f) * sin(t * 4 + i * .37f)) * 28;
            seg(cx + cos(a) * 36, cy + sin(a) * 36, cx + cos(a) * (36 + h), cy + sin(a) * (36 + h), wave[(i / 8) % 3], 2.5f);
        }
        disc(cx, cy, 26 + talk * sin(t * 7) * 4, linear(0, cy - 30, 0, cy + 30, YEL, PINK));
        String msg = talk > .5f ? hello : waiting;
        String m = msg.substring(0, Math.min(msg.length(), (int) Math.floor((t % 4) * 22)));
        center(m, 322, 374, PINK, 16, Typeface.MONOSPACE);
        center(m, 320, 372, CYAN, 16, Typeface.MONOSPACE);
        int[] cols = ints(PINK, YEL, CYAN, VIO);
        for (int i = 0; i < 4; i++) {
            float y = 40 + i * 44, v = .4f + .5f * Math.abs(sin(t * .5f + i * 1.7f));
            text(names[i], 20, y, cols[i], 14);
            for (int k = 0; k < 11; k++) box(20 + k * 10, y + 7, 8, 9, k < v * 11 ? cols[i] : 0xFF2A1045);
        }
        text(signal, 500, 40, YEL, 14);
        float[] w = new float[62];
        for (int i = 0; i <= 30; i++) {
            int x = i * 4;
            w[i * 2] = 500 + x;
            w[i * 2 + 1] = 78 + sin(x * .12f + t * 4) * 18 * sin(x * .04f + t);
        }
        line(CYAN, 2, w);
        for (int i = 0; i < 6; i++) {
            int n = (int) (Math.abs(Math.sin(i * 91 + Math.floor(t * 2))) * 43758) & 65535;
            text(Integer.toHexString(n + 65536).toUpperCase(Locale.ROOT), 545, 130 + i * 22, VIO, 14);
        }
    }
}
