package com.marco.retro.scene;

import android.graphics.Typeface;

/** Falling green glyphs, "digital rain". */
final class MatrixScene extends CanvasScene {
    private float[] dy, dv;
    private char[][] ch;
    private char glyph() { return random() < .25f ? (char) ('0' + rnd.nextInt(10)) : (char) (0xFF66 + rnd.nextInt(56)); }
    @Override
    void render(float t) {
        float cell = 640 / 56f;
        if (dy == null) {
            dy = new float[57]; dv = new float[57]; ch = new char[57][37];
            for (int i = 0; i < 57; i++) {
                dy[i] = -rnd.nextInt(37); dv[i] = .25f + random() * .6f;
                for (int j = 0; j < 37; j++) ch[i][j] = glyph();
            }
        }
        box(0, 0, 640, 400, 0xFF000000);
        for (int i = 0; i < 57; i++) {
            dy[i] += dv[i];
            if (dy[i] - 22 > 37) { dy[i] = -rnd.nextInt(37); dv[i] = .25f + random() * .6f; }
            int head = (int) Math.floor(dy[i]);
            for (int k = 0; k < 22; k++) {
                int row = head - k;
                if (row < 0 || row >= 37) continue;
                if (rnd.nextInt(60) == 0) ch[i][row] = glyph();
                base(k > 0 ? rgb(1 - k / 22f, 0, 230, 70) : 0xFFD2FFD2);
                paint.setTypeface(Typeface.MONOSPACE);
                paint.setTextSize(cell);
                g.drawText(ch[i], row, 1, i * cell, (row + 1) * cell, paint);
            }
        }
    }
}
