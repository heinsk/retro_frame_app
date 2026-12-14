package com.marco.retro.scene;

import com.marco.retro.R;
import android.graphics.Typeface;

/**
 * Animated opening with the name and version of the app. Unlike the other
 * scenes, its time starts at zero and it is played only once.
 */
final class IntroScene extends CanvasScene {
    private final String first = string(R.string.title_first);
    private final String second = string(R.string.title_second);
    static final float SECONDS = 3.7f;
    private static final int STARS = 60;
    private static final int BACKGROUND = 0xFF0D0221;
    private static final float SUN_RADIUS = 95;

    private final float[][] stars = new float[STARS][3];
    private final Typeface bold = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD);
    private final String version;

    IntroScene(String version) {
        this.version = "v" + version;
        for (float[] star : stars) {
            star[0] = random() * 640;
            star[1] = random() * 210;
            star[2] = random() * 6;
        }
    }

    @Override
    void render(float t) {
        box(0, 0, 640, 400, BACKGROUND);
        for (float[] star : stars) {
            box(star[0], star[1], 2, 2, withAlpha(.3f + .6f * Math.abs(sin(t * 2 + star[2])), 0xFFDDFFFF));
        }
        sun(330 - ease(t / 1.4f) * 110);
        floor(t);
        title(ease((t - .6f) / .9f));
        opacity = ease((t - 1.6f) / .6f);
        box(268, 362, 104, 26, BACKGROUND);
        center(version, 320, 381, YEL, 18, bold);
        opacity = 1;
        if (t > SECONDS - .5f) {
            box(0, 0, 640, 400, withAlpha(ease((t - SECONDS + .5f) / .5f), BACKGROUND));
        }
    }

    private void sun(float y) {
        pushOrigin(320, y);
        disc(0, 0, SUN_RADIUS, linear(0, -SUN_RADIUS, 0, SUN_RADIUS, YEL, YEL, PINK));
        popOrigin();
        for (int i = 0; i < 6; i++) {
            box(220, y + 8 + i * 15, 200, 2 + i, BACKGROUND);
        }
    }

    /** The ground covers the part of the sun below the horizon. */
    private void floor(float t) {
        box(0, 270, 640, 130, BACKGROUND);
        for (int i = -10; i <= 10; i++) {
            seg(320 + i * 24, 270, 320 + i * 110, 400, PINK, 1.5f);
        }
        for (int i = 0; i < 8; i++) {
            float z = (i + (t * .8f) % 1) / 8, y = 270 + 130 * z * z;
            seg(0, y, 640, y, PINK, 1.5f);
        }
    }

    /** The two words slide in from opposite sides, each with a colored shadow. */
    private void title(float arrived) {
        float left = 320 - (1 - arrived) * 640, right = 320 + (1 - arrived) * 640;
        center(first, left - 3, 100, CYAN, 62, bold);
        center(first, left, 97, WHITE, 62, bold);
        center(second, right + 3, 166, PINK, 62, bold);
        center(second, right, 163, WHITE, 62, bold);
    }

    /** Fast start and soft landing, limited to the range 0..1. */
    private static float ease(float value) {
        float rest = 1 - Math.max(0, Math.min(1, value));
        return 1 - rest * rest * rest;
    }
}
