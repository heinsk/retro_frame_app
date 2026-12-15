package com.marco.retro.scene;

import android.graphics.Path;
import com.marco.retro.R;
import com.marco.retro.audio.SoundTrace;

/**
 * Flight towards a ringed planet, low over a neon grid, with streaks of light
 * rushing past. With music the horizon and the engines pulse.
 */
final class SpaceFlightScene extends CanvasScene {
    private static final int STARS = 110, STREAKS = 26, PEAKS = 34, SPOTS = 13, SPARKS = 7, HORIZON = 372;
    private static final float TILT = -.3f;

    private final SoundSource sound;
    private final String escort = string(R.string.space_escort);
    private final float[] stars = new float[STARS * 2];
    /** x, y, length, speed and thickness of every streak of light. */
    private final float[] streaks = new float[STREAKS * 5];
    /** The mountains never change, so their outlines are built once. */
    private final Path far = new Path(), near = new Path(), crest = new Path();
    private final float[] wave = new float[SoundTrace.POINTS];
    private float pulse;

    SpaceFlightScene(SoundSource sound) {
        super(1f);
        this.sound = sound;
        for (int i = 0; i < stars.length; i += 2) {
            stars[i] = random() * 960;
            stars[i + 1] = random() * 320;
        }
        for (int i = 0; i < streaks.length; i += 5) {
            boolean left = i / 5 % 3 == 0;
            streaks[i] = random() * 1300;
            streaks[i + 1] = left ? 20 + random() * 100 : 55 + random() * 190;
            streaks[i + 2] = 50 + random() * 190;
            streaks[i + 3] = 90 + random() * 330;
            streaks[i + 4] = 2 + random() * 6;
        }
        range(far, null, 34, 62);
        range(near, crest, 12, 70);
    }

    /** Builds a jagged mountain range, lower in the middle so that the sky opens there. */
    private void range(Path fill, Path edge, float lowest, float variation) {
        fill.moveTo(0, HORIZON);
        for (int i = 0; i <= PEAKS; i++) {
            float x = i * 960f / PEAKS;
            float height = lowest + random() * variation * (.45f + Math.abs(x - 480) / 700);
            float y = HORIZON - (i % 2 == 0 ? height : height * .55f);
            fill.lineTo(x, y);
            if (edge != null) {
                if (i == 0) {
                    edge.moveTo(x, y);
                } else {
                    edge.lineTo(x, y);
                }
            }
        }
        fill.lineTo(960, HORIZON);
        fill.close();
    }

    @Override
    void render(float t) {
        float level = sound.read(wave);
        pulse = Math.max(Math.max(0, level) * 3.2f - .2f, pulse * .85f);
        float beat = Math.min(1, pulse);
        sky(t);
        planet(t);
        streaks(t, beat);
        mountains(beat);
        grid(t, beat);
        float bank = sin(t * .5f);
        ship(300 + sin(t * .37f + 2) * 24, 392 + sin(t * 1.3f) * 7, .5f, bank * 7, t, beat);
        ship(662 + sin(t * .41f) * 24, 404 + sin(t * 1.1f + 2) * 7, .5f, bank * 9, t, beat);
        ship(480 + bank * 70, 470 + sin(t * .9f) * 10, 1.15f, bank * 11, t, beat);
        text(escort, (int) (662 + sin(t * .41f) * 24) - 34, 440, withAlpha(.8f, 0xFF8FF4FF), 13);
    }

    private void sky(float t) {
        box(0, 0, 960, 600, linear(0, 0, 0, HORIZON, 0xFF0A0535, 0xFF22075A, 0xFF5E0A78, 0xFFC0148C));
        for (int i = 0; i < STARS; i++) {
            float shine = .2f + .8f * Math.abs(sin(t * 1.4f + i * 2.3f));
            float size = i % 9 == 0 ? 3 : 1.6f;
            box(stars[i * 2], stars[i * 2 + 1], size, size, withAlpha(shine, WHITE));
        }
    }

    /** A ringed planet that floats, spins and carries a moon around it. */
    private void planet(float t) {
        float x = 600 + sin(t * .23f) * 24, y = 165 + sin(t * .41f) * 9;
        disc(x, y, 200, radial(600, 165, 105, 200, 0x55A060FF, 0x00A060FF));
        moon(x, y, t, false);
        ring(x, y, PI, 2 * PI);
        sparks(x, y, t, false);
        disc(x, y, 122, linear(0, 34, 0, 296, 0xFFA8ECF5, 0xFF4F9FD8, 0xFF3A4FA8, 0xFF5A1D86));
        surface(x, y, t);
        ring(x, y, 0, PI);
        sparks(x, y, t, true);
        moon(x, y, t, true);
    }

    /** Clouds and storms travel around the globe, narrowing as they reach the edge. */
    private void surface(float x, float y, float t) {
        g.save();
        g.translate(x, y);
        g.rotate(TILT * 180 / PI);
        for (int i = 0; i < SPOTS; i++) {
            float longitude = t * .45f + i * 2.4f;
            float facing = cos(longitude);
            if (facing <= 0) {
                continue;
            }
            float latitude = -1f + 2f * i / (SPOTS - 1);
            float across = 118 * cos(latitude);
            float wide = (16 + (i * 13) % 24) * facing;
            // Kept inside the outline of the globe.
            float at = Math.max(wide - across, Math.min(across - wide, sin(longitude) * across));
            int color = i % 3 == 0 ? 0x40351070 : 0x48FFFFFF;
            ellipseFill(at, 112 * sin(latitude), wide, 4 + i % 3 * 3, 0, withAlpha(facing * (color >>> 24) / 255f, color));
        }
        g.restore();
    }

    /** Points of light orbiting inside the ring. */
    private void sparks(float x, float y, float t, boolean front) {
        float ct = cos(TILT), st = sin(TILT);
        for (int i = 0; i < SPARKS; i++) {
            float angle = t * .7f + i * 2 * PI / SPARKS;
            float down = sin(angle);
            if (down > 0 != front) {
                continue;
            }
            float u = cos(angle) * 218, v = down * 56;
            float px = x + u * ct - v * st, py = y + u * st + v * ct;
            disc(px, py, 7, 0x44FFFFFF);
            disc(px, py, 2.6f, WHITE);
        }
    }

    private void moon(float x, float y, float t, boolean front) {
        float angle = t * .5f + 1;
        float depth = sin(angle);
        if (depth > 0 != front) {
            return;
        }
        float u = cos(angle) * 270, v = depth * 92;
        float ct = cos(TILT), st = sin(TILT);
        float mx = x + u * ct - v * st, my = y + u * st + v * ct;
        float r = 19 + 6 * depth;
        disc(mx, my, r * 1.7f, 0x33B060FF);
        disc(mx, my, r, 0xFF8FB8F0);
        disc(mx + r * .25f, my + r * .2f, r * .72f, 0xFF4A3A98);
        disc(mx - r * .35f, my - r * .3f, r * .2f, 0xFFCFE4FF);
    }

    /** Half of the ring: the back one is drawn before the planet and the front one after. */
    private void ring(float x, float y, float from, float to) {
        ellipseArc(x, y, 218, 56, TILT, from, to, 0x44FF2FB0, 40);
        ellipseArc(x, y, 218, 56, TILT, from, to, 0xFFFF2FA8, 22);
        ellipseArc(x, y, 200, 48, TILT, from, to, 0xFFFF8AD8, 4);
        ellipseArc(x, y, 236, 64, TILT, from, to, 0xAA9A3CFF, 5);
    }

    private void streaks(float t, float beat) {
        for (int i = 0; i < STREAKS; i++) {
            int k = i * 5;
            float x = 1100 - (streaks[k] + t * streaks[k + 3]) % 1300;
            float y = streaks[k + 1], length = streaks[k + 2] * (1 + beat * .25f), thick = streaks[k + 4];
            int color = i % 3 == 0 ? 0xFFFF2E5B : i % 3 == 1 ? 0xFF35F2E0 : 0xFF8FDcFF;
            box(x, y, length, thick, withAlpha(.3f + .25f * beat, color));
            box(x + length * .2f, y + thick * .3f, length * .5f, thick * .4f, withAlpha(.75f, color));
            box(x + length + 8, y, 10, thick, withAlpha(.4f, color));
        }
    }

    private void mountains(float beat) {
        g.drawPath(far, base(0xFF3B1668));
        g.drawPath(near, base(0xFF12062E));
        g.drawPath(crest, stroke(base(withAlpha(.5f + .5f * beat, 0xFF7A3CD0)), 2));
    }

    private void grid(float t, float beat) {
        box(0, HORIZON, 960, 600 - HORIZON, linear(0, HORIZON, 0, 600, 0xFF4A0A78, 0xFF1B0650, 0xFF0A0330));
        int color = 0xFFC32CFF;
        for (int i = -14; i <= 14; i++) {
            seg(480 + i * 30, HORIZON, 480 + i * 190, 600, withAlpha(.55f, color), 1.6f);
        }
        for (int i = 0; i < 11; i++) {
            float near = (i + (t * 1.4f) % 1) / 11;
            float y = HORIZON + 228 * near * near;
            seg(0, y, 960, y, withAlpha(.25f + .6f * near, color), 1 + near * 1.8f);
        }
        seg(0, HORIZON, 960, HORIZON, withAlpha(.25f + .2f * beat, 0xFFFF3FE0), 16 + 10 * beat);
        seg(0, HORIZON, 960, HORIZON, 0xFFFF6BF0, 4);
    }

    /** A delta shaped ship seen from behind, outlined in neon. */
    private void ship(float x, float y, float size, float roll, float t, float beat) {
        g.save();
        g.translate(x, y);
        g.rotate(roll);
        g.scale(size, size);
        ellipseFill(0, 52, 80, 9, 0, 0x55FF2FD0);
        poly(0xFF140A3A, 0, -34, 24, -2, 96, 18, 34, 22, 0, 16, -34, 22, -96, 18, -24, -2);
        outline(CYAN, 2.5f, 0, -34, 24, -2, 96, 18, 34, 22, 0, 16, -34, 22, -96, 18, -24, -2);
        line(PINK, 2, -96, 18, -30, 8, 0, -34, 30, 8, 96, 18);
        poly(0xFF2DE2E6, 0, -26, 9, -6, -9, -6);
        float flame = 1 + .2f * sin(t * 23 + x) + beat * .5f;
        for (int side = -1; side <= 1; side += 2) {
            disc(side * 20, 17, 17 * flame, withAlpha(.25f, 0xFF35C8FF));
            disc(side * 20, 17, 9 * flame, 0xFF6FE8FF);
            disc(side * 20, 17, 4, WHITE);
        }
        g.restore();
    }
}
