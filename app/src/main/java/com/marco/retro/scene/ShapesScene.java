package com.marco.retro.scene;

/** Neon geometric figures, in the style of 80s patterns, drifting upwards. */
final class ShapesScene extends CanvasScene {
    private static final int FIGURES = 18;
    private static final int[] COLORS = {PINK, CYAN, YEL, VIO};
    private static final int TRIANGLE = 0, CIRCLE = 1, SQUARE = 2, ZIGZAG = 3;

    /** One floating figure; its state is updated in place on every frame. */
    private static final class Figure {
        float x, y, size, speed, angle, spin;
        int kind, color;
    }

    private final Figure[] figures = new Figure[FIGURES];
    // Reused outlines, so that no arrays are allocated per frame.
    private final float[] triangle = new float[6];
    private final float[] square = new float[8];
    private final float[] zigzag = new float[14];
    private float last = -1;

    ShapesScene() {
        for (int i = 0; i < FIGURES; i++) {
            Figure figure = new Figure();
            figure.x = random() * 640;
            figure.y = i * 26;
            figure.kind = i % 4;
            figure.color = COLORS[(i * 3) % 4];
            figure.size = 14 + random() * 24;
            figure.speed = 12 + random() * 22;
            figure.angle = random() * 6;
            figure.spin = (random() - .5f) * .8f;
            figures[i] = figure;
        }
    }

    @Override
    void render(float t) {
        float dt = last < 0 || t < last ? .04f : Math.min(.1f, t - last);
        last = t;
        box(0, 0, 640, 400, 0xFF12052B);
        for (int y = 20; y < 400; y += 40) {
            for (int x = 20; x < 640; x += 40) {
                box(x, y, 2, 2, withAlpha(.25f, VIO));
            }
        }
        for (Figure figure : figures) {
            figure.y -= figure.speed * dt;
            figure.angle += figure.spin * dt;
            if (figure.y < -40) {
                figure.y = 440;
                figure.x = random() * 640;
            }
            float x = figure.x + sin(t * .6f + figure.size) * 12;
            // A wide faint stroke under a thin bright one gives the neon glow.
            draw(figure, x, withAlpha(.22f, figure.color), 10);
            draw(figure, x, figure.color, 3);
        }
    }

    private void draw(Figure figure, float x, int color, float width) {
        float y = figure.y, s = figure.size, a = figure.angle;
        if (figure.kind == CIRCLE) {
            ring(x, y, s * .75f, color, width);
        } else if (figure.kind == TRIANGLE) {
            corners(triangle, x, y, s, a - PI / 2);
            outline(color, width, triangle);
        } else if (figure.kind == SQUARE) {
            corners(square, x, y, s * .92f, a + PI / 4);
            outline(color, width, square);
        } else if (figure.kind == ZIGZAG) {
            float c = cos(a), sine = sin(a);
            for (int i = 0; i < 7; i++) {
                float dx = -s * 1.3f + i * s * .43f;
                float dy = i == 0 || i == 6 ? 0 : (i % 2 > 0 ? -s * .3f : s * .3f);
                zigzag[i * 2] = x + dx * c - dy * sine;
                zigzag[i * 2 + 1] = y + dx * sine + dy * c;
            }
            line(color, width, zigzag);
        }
    }

    /** Fills the array with the corners of a regular polygon. */
    private static void corners(float[] points, float x, float y, float radius, float angle) {
        int sides = points.length / 2;
        for (int i = 0; i < sides; i++) {
            float a = angle + i * 2 * PI / sides;
            points[i * 2] = x + cos(a) * radius;
            points[i * 2 + 1] = y + sin(a) * radius;
        }
    }
}
