package com.marco.retro.scene;

/**
 * Rotating squares that form a tunnel. Each square is born in the centre with the next neon
 * color of the palette, so the colors keep changing as you fly forward.
 */
final class TunnelScene extends CanvasScene {
    private static final int SQUARES = 16;
    private static final int[] NEON = {CYAN, 0xFF3C7BFF, VIO, PINK, 0xFFFF7A2E, YEL, 0xFF3CFF8F};
    /** Palette steps between two neighbour squares, and how fast all colors drift. */
    private static final float STEP = .55f, DRIFT = .35f;

    @Override
    void render(float t) {
        box(0, 0, 640, 400, 0xFF000000);
        int born = (int) (t * .7f);
        for (int i = 0; i < SQUARES; i++) {
            float z = (i + (t * .7f) % 1) / 16, s = 453 * z * z;
            // A square keeps its number while it travels, so its color follows it.
            int color = neon((born - i) * STEP + t * DRIFT);
            g.save();
            g.translate(320 + sin(t * .9f + (1 - z) * 3) * (1 - z) * 96, 200 + cos(t * .7f + (1 - z) * 3) * (1 - z) * 60);
            g.rotate(t * 25 + z * 90);
            g.drawRect(-s, -s, s, s, stroke(base(withAlpha((40 + 215 * z) / 255, color)), 2 + z * 8));
            g.restore();
        }
    }

    /** Color of the palette at a position; it loops and blends between neighbours. */
    private static int neon(float position) {
        float p = position % NEON.length;
        if (p < 0) p += NEON.length;
        // A tiny negative value can round up to the length itself, so the index wraps too.
        int from = (int) p % NEON.length;
        return mix(NEON[from], NEON[(from + 1) % NEON.length], Math.min(1, p - (int) p));
    }

    private static int mix(int a, int b, float f) {
        int r = (int) (((a >> 16) & 255) * (1 - f) + ((b >> 16) & 255) * f);
        int gr = (int) (((a >> 8) & 255) * (1 - f) + ((b >> 8) & 255) * f);
        int bl = (int) ((a & 255) * (1 - f) + (b & 255) * f);
        return 0xFF000000 | r << 16 | gr << 8 | bl;
    }
}
