package com.marco.retro.scene;

/** Rotating squares that form a tunnel. */
final class TunnelScene extends CanvasScene {
    @Override
    void render(float t) {
        box(0, 0, 640, 400, 0xFF000000);
        for (int i = 0; i < 16; i++) {
            float z = (i + (t * .7f) % 1) / 16, s = 453 * z * z;
            g.save();
            g.translate(320 + sin(t * .9f + (1 - z) * 3) * (1 - z) * 96, 200 + cos(t * .7f + (1 - z) * 3) * (1 - z) * 60);
            g.rotate(t * 25 + z * 90);
            g.drawRect(-s, -s, s, s, stroke(base(withAlpha((40 + 215 * z) / 255, i % 2 > 0 ? CYAN : PINK)), 2 + z * 8));
            g.restore();
        }
    }
}
