package com.marco.retro.scene;

import com.marco.retro.audio.SoundTrace;

/**
 * Rotating neon solids floating over an 80s pattern, nearer ones larger and
 * faster. With music they grow and spin with the beat.
 */
final class ShapesScene extends CanvasScene {
    private static final int SOLIDS = 11, CONFETTI = 26;
    private static final int[] COLORS = {PINK, CYAN, YEL, VIO, 0xFF3CFF8F};
    private static final int CUBE = 0, DIAMOND = 1, PYRAMID = 2, GLOBE = 3;

    /** Corners, edges and faces of each solid; the globe is drawn with ellipses. */
    private static final float[][][] CORNERS = {
            {{-1, -1, -1}, {1, -1, -1}, {1, 1, -1}, {-1, 1, -1}, {-1, -1, 1}, {1, -1, 1}, {1, 1, 1}, {-1, 1, 1}},
            {{0, -1.6f, 0}, {1.1f, 0, 0}, {0, 0, 1.1f}, {-1.1f, 0, 0}, {0, 0, -1.1f}, {0, 1.6f, 0}},
            {{0, -1.3f, 0}, {-1.1f, .8f, -1.1f}, {1.1f, .8f, -1.1f}, {1.1f, .8f, 1.1f}, {-1.1f, .8f, 1.1f}}};
    private static final int[][][] FACES = {
            {{0, 1, 2, 3}, {4, 5, 6, 7}, {0, 1, 5, 4}, {3, 2, 6, 7}, {0, 3, 7, 4}, {1, 2, 6, 5}},
            {{0, 1, 2}, {0, 2, 3}, {0, 3, 4}, {0, 4, 1}, {5, 1, 2}, {5, 2, 3}, {5, 3, 4}, {5, 4, 1}},
            {{0, 1, 2}, {0, 2, 3}, {0, 3, 4}, {0, 4, 1}, {1, 2, 3, 4}}};

    /** One floating solid; its state is updated in place on every frame. */
    private static final class Solid {
        float x, y, depth, turn, tilt, spin;
        int kind, color;
    }

    private final SoundSource sound;
    private final Solid[] solids = new Solid[SOLIDS];
    private final float[] confetti = new float[CONFETTI * 3];
    // Reused per frame, so that no arrays are allocated while drawing.
    private final float[] wave = new float[SoundTrace.POINTS];
    private final float[] projected = new float[16];
    private final float[] triangle = new float[6], quad = new float[8], squiggle = new float[14];
    private float pulse, last = -1;

    ShapesScene(SoundSource sound) {
        this.sound = sound;
        for (int i = 0; i < SOLIDS; i++) {
            Solid solid = new Solid();
            // Ordered from far to near, so that near solids are drawn on top.
            solid.depth = .35f + .65f * i / (SOLIDS - 1);
            solid.x = 50 + (i * 4 % SOLIDS) * 54 + random() * 20;
            solid.y = (i * 7 % SOLIDS) * 45 + random() * 20;
            solid.kind = i % 4;
            solid.color = COLORS[(i * 2) % COLORS.length];
            solid.turn = random() * 6;
            solid.tilt = random() * 6;
            solid.spin = .35f + random() * .6f;
            solids[i] = solid;
        }
        for (int i = 0; i < confetti.length; i += 3) {
            confetti[i] = random() * 640;
            confetti[i + 1] = random() * 400;
            confetti[i + 2] = random() * 6;
        }
    }

    @Override
    void render(float t) {
        float dt = last < 0 || t < last ? .04f : Math.min(.1f, t - last);
        last = t;
        float level = sound.read(wave);
        // Jumps with every beat and relaxes slowly.
        pulse = Math.max(Math.max(0, level) * 3.4f - .25f, pulse * .85f);
        float beat = Math.min(1, pulse);
        backdrop(t, beat);
        confetti(t, beat);
        for (Solid solid : solids) {
            float speed = 1 + beat * 1.6f;
            solid.y -= (8 + 30 * solid.depth) * dt;
            solid.turn += solid.spin * dt * speed;
            solid.tilt += solid.spin * .7f * dt * speed;
            if (solid.y < -60) {
                solid.y = 460;
                solid.x = 40 + random() * 560;
            }
            draw(solid, solid.x + sin(t * .5f + solid.tilt * .3f) * 14, (13 + 24 * solid.depth) * (1 + beat * .22f));
        }
    }

    private void backdrop(float t, float beat) {
        box(0, 0, 640, 400, linear(0, 0, 0, 400, 0xFF0B0324, 0xFF2A0A52, 0xFF5A1466));
        int dot = withAlpha(.22f + .35f * beat, CYAN);
        for (int y = 20; y < 400; y += 40) {
            float shift = (t * 6) % 40;
            for (int x = -20; x < 640; x += 40) box(x + shift, y, 2, 2, dot);
        }
        // Patches of diagonal stripes, typical of the patterns of the decade.
        for (int i = 0; i < 9; i++) {
            seg(20 + i * 11, 90, 70 + i * 11, 40, 0x33FF3FA4, 3);
            seg(480 + i * 11, 370, 530 + i * 11, 320, 0x332DE2E6, 3);
        }
    }

    private void confetti(float t, float beat) {
        for (int i = 0; i < CONFETTI; i++) {
            float x = confetti[i * 3], phase = confetti[i * 3 + 2];
            float y = 420 - (420 - confetti[i * 3 + 1] + t * (10 + i % 5 * 3)) % 440;
            int color = withAlpha(.55f + .4f * beat, COLORS[i % COLORS.length]);
            float c = cos(phase + t), s = sin(phase + t);
            if (i % 3 == 0) {
                for (int k = 0; k < 7; k++) {
                    squiggle[k * 2] = x + k * 4 - 12;
                    squiggle[k * 2 + 1] = y + sin(k * 1.6f + phase + t * 3) * 3.5f;
                }
                line(color, 2, squiggle);
            } else if (i % 3 == 1) {
                seg(x - c * 6, y - s * 6, x + c * 6, y + s * 6, color, 2);
                seg(x + s * 6, y - c * 6, x - s * 6, y + c * 6, color, 2);
            } else {
                ring(x, y, 4, color, 2);
            }
        }
    }

    private void draw(Solid solid, float x, float size) {
        float bright = .45f + .55f * solid.depth;
        int edge = withAlpha(bright, solid.color), glow = withAlpha(.2f * bright, solid.color);
        int face = withAlpha(.13f * bright, solid.color);
        float y = solid.y;
        if (solid.kind == GLOBE) {
            globe(solid, x, size * 1.35f, edge, glow, face);
            return;
        }
        project(CORNERS[solid.kind], solid, x, size * (solid.kind == CUBE ? .85f : 1));
        int[][] faces = FACES[solid.kind];
        for (int[] corners : faces) {
            float[] outline = corners.length == 3 ? triangle : quad;
            for (int i = 0; i < corners.length; i++) {
                outline[i * 2] = projected[corners[i] * 2];
                outline[i * 2 + 1] = projected[corners[i] * 2 + 1];
            }
            poly(face, outline);
        }
        // A wide faint stroke under a thin bright one gives the neon glow.
        edges(faces, glow, 7);
        edges(faces, edge, 2.2f);
        for (int i = 0; i < CORNERS[solid.kind].length; i++) {
            disc(projected[i * 2], projected[i * 2 + 1], 1.4f + solid.depth, withAlpha(bright, WHITE));
        }
    }

    private void edges(int[][] faces, int color, float width) {
        for (int[] corners : faces) {
            for (int i = 0; i < corners.length; i++) {
                int a = corners[i], b = corners[(i + 1) % corners.length];
                seg(projected[a * 2], projected[a * 2 + 1], projected[b * 2], projected[b * 2 + 1], color, width);
            }
        }
    }

    /** Rotates the corners and applies a slight perspective. */
    private void project(float[][] corners, Solid solid, float x, float size) {
        float ct = cos(solid.turn), st = sin(solid.turn), cl = cos(solid.tilt), sl = sin(solid.tilt);
        for (int i = 0; i < corners.length; i++) {
            float px = corners[i][0] * ct - corners[i][2] * st;
            float pz = corners[i][0] * st + corners[i][2] * ct;
            float py = corners[i][1] * cl - pz * sl;
            float z = corners[i][1] * sl + pz * cl;
            float scale = size * 5 / (5 + z);
            projected[i * 2] = x + px * scale;
            projected[i * 2 + 1] = solid.y + py * scale;
        }
    }

    private void globe(Solid solid, float x, float r, int edge, int glow, int face) {
        float y = solid.y;
        disc(x, y, r, face);
        ring(x, y, r, glow, 7);
        ring(x, y, r, edge, 2.2f);
        for (int i = 0; i < 3; i++) {
            float wide = Math.max(.5f, Math.abs(cos(solid.turn + i * PI / 3)) * r);
            ellipseArc(x, y, wide, r, .35f, 0, 2 * PI, edge, 1.4f);
        }
        ellipseArc(x, y, r * 1.6f, r * .38f, -.3f, 0, 2 * PI, edge, 2);
    }
}
