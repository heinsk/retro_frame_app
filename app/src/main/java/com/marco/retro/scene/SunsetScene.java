package com.marco.retro.scene;

/** Striped sun over a scrolling neon grid. */
final class SunsetScene extends CanvasScene {
    @Override
    void render(float t) {
        float hz = 240, cx = 320, rad = 112, top = hz - rad * 1.7f;
        box(0, 0, 640, hz, linear(0, 0, 0, hz, 0xFF0A0423, 0xFF6E1464));
        for (int i = 0; i < 70; i++) box((i * 97.3f) % 640, (i * 53.7f) % 144, 2, 2, withAlpha(.35f + .3f * sin(t * 2 + i), WHITE));
        g.save();
        g.clipRect(0, 0, 640, hz);
        disc(cx, top + rad, rad, linear(0, top, 0, hz, 0xFFFFE13C, 0xFFFF288C));
        g.restore();
        for (int i = 0; i < 6; i++) {
            float y = top + rad + i * rad * .13f;
            if (y < hz) box(cx - rad, y, rad * 2, Math.min(hz - y, 3 + i * 2.5f), 0xFF55105A);
        }
        box(0, hz, 640, 160, 0xFF0C0018);
        for (int i = -12; i <= 12; i++) seg(cx + i * 16, hz, cx + i * 141, 400, CYAN, 2);
        for (int i = 0; i < 12; i++) {
            float z = (i + (t * .8f) % 1) / 12, y = hz + 160 * z * z;
            seg(0, y, 640, y, CYAN, 2);
        }
        seg(0, hz, 640, hz, PINK, 2);
    }
}
