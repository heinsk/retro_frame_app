package com.marco.retro.scene;

import android.graphics.Paint;
import android.graphics.Typeface;
import com.marco.retro.R;
import com.marco.retro.audio.SoundTrace;
import java.util.Locale;

/**
 * Spectrum analyzer inside the window of a 90s style music player. With music
 * the bars follow the notes and in silence they move on their own; it does not
 * use the microphone.
 */
final class EqualizerScene extends CanvasScene {
    private static final int BARS = 48, BASE = 340, HEIGHT = 190;
    private static final int LED = 0xFF35FF5A, DIM = 0xFF0D3A18, PANEL = 0xFF2B2B45, EDGE = 0xFF7D7DA6;
    /** Segments of each digit, one bit per segment. */
    private static final int[] DIGITS = {0x3F, 0x06, 0x5B, 0x4F, 0x66, 0x6D, 0x7D, 0x07, 0x7F, 0x6F};

    private final SoundSource sound;
    private final float[] bar = new float[BARS], peak = new float[BARS], fall = new float[BARS];
    private final float[] heard = new float[SoundTrace.BANDS], wave = new float[SoundTrace.POINTS];
    private final float[] line = new float[SoundTrace.POINTS];
    private final Typeface bold = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD);
    /** Texts in the language of the device, read once. */
    private final String title = string(R.string.player_title);
    private final String playing = "RETRO FRAME MIX  ***  "
            + string(R.string.scene_equalizer).toUpperCase(Locale.getDefault()) + "  ***  ";
    private final String silent = string(R.string.player_silent) + "  ***  ";
    private final String playState = string(R.string.player_playing);
    private final String stopState = string(R.string.player_stopped);
    private float started = -1;

    EqualizerScene(SoundSource sound) {
        this.sound = sound;
    }

    @Override
    void render(float t) {
        if (started < 0) {
            started = t;
        }
        boolean music = sound.readBands(heard);
        move(t, music);
        box(0, 0, 640, 400, 0xFF07070F);
        window(14, 10, 612, 380, title);
        display(t, music);
        analyzer();
        controls(t, music);
    }

    private void move(float t, boolean music) {
        for (int i = 0; i < BARS; i++) {
            float target;
            if (music) {
                // Bars between two bands take a value in the middle.
                float at = i * (SoundTrace.BANDS - 1f) / (BARS - 1);
                int low = (int) at, high = Math.min(SoundTrace.BANDS - 1, low + 1);
                target = heard[low] + (heard[high] - heard[low]) * (at - low);
            } else {
                float x = Math.abs(sin(t * 2.1f + i * .25f) * sin(t * 3.3f + i * .115f));
                target = Math.min(1, x * .8f + random() * .22f);
            }
            bar[i] += (target - bar[i]) * (target > bar[i] ? (music ? .7f : .3f) : .25f);
            if (bar[i] >= peak[i]) {
                peak[i] = bar[i];
                fall[i] = -.012f;
            } else {
                // Peaks hang for a moment and then drop faster and faster.
                fall[i] += .0012f;
                peak[i] -= Math.max(0, fall[i]);
            }
        }
    }

    private void window(float x, float y, float w, float h, String title) {
        box(x, y, w, h, PANEL);
        seg(x, y, x + w, y, EDGE, 3);
        seg(x, y, x, y + h, EDGE, 3);
        seg(x + w, y, x + w, y + h, 0xFF11111E, 3);
        seg(x, y + h, x + w, y + h, 0xFF11111E, 3);
        for (int i = 0; i < 4; i++) {
            seg(x + 10, y + 7 + i * 4, x + 190, y + 7 + i * 4, 0xFFC9A94A, 1.5f);
            seg(x + w - 190, y + 7 + i * 4, x + w - 62, y + 7 + i * 4, 0xFFC9A94A, 1.5f);
        }
        center(title, x + w / 2, y + 19, WHITE, 16, bold);
        for (int i = 0; i < 3; i++) {
            box(x + w - 52 + i * 16, y + 6, 12, 12, EDGE);
            seg(x + w - 49 + i * 16, y + 15, x + w - 43 + i * 16, y + 15, 0xFF11111E, 2);
        }
    }

    private void display(float t, boolean music) {
        box(30, 40, 196, 92, 0xFF000000);
        int seconds = (int) (t - started) % 6000;
        if (music) {
            poly(LED, 40, 52, 40, 72, 56, 62);
        } else {
            box(40, 54, 16, 16, LED);
        }
        digit(66, 50, seconds / 600);
        digit(90, 50, seconds / 60 % 10);
        box(116, 60, 5, 5, LED);
        box(116, 74, 5, 5, LED);
        digit(128, 50, seconds % 60 / 10);
        digit(152, 50, seconds % 10);
        // A small oscilloscope under the clock.
        float level = music ? sound.read(wave) : -1;
        for (int i = 0; i < SoundTrace.POINTS; i++) {
            line[i] = 112 + (level < 0 ? 0 : -wave[i] * 17);
        }
        for (int i = 1; i < SoundTrace.POINTS; i++) {
            seg(40 + (i - 1) * 1.38f, line[i - 1], 40 + i * 1.38f, line[i], LED, 1.6f);
        }
        box(238, 40, 372, 34, 0xFF000000);
        String words = music ? playing : silent;
        paint.setTypeface(bold);
        paint.setTextSize(20);
        float width = paint.measureText(words);
        float x = 244 - (t * 55) % width;
        base(LED);
        g.save();
        g.clipRect(244, 40, 604, 74);
        g.drawText(words, x, 64, paint);
        g.drawText(words, x + width, 64, paint);
        g.restore();
        box(238, 84, 52, 22, 0xFF000000);
        box(352, 84, 40, 22, 0xFF000000);
        center("128", 264, 101, LED, 16, bold);
        center("kbps", 318, 101, 0xFFB8B8D8, 14, bold);
        center("22", 372, 101, LED, 16, bold);
        center("kHz", 414, 101, 0xFFB8B8D8, 14, bold);
        center("mono", 486, 101, LED, 15, bold);
        center("stereo", 558, 101, DIM, 15, bold);
        box(238, 118, 372, 8, 0xFF000000);
        float at = 238 + ((t - started) / 40 % 1) * 344;
        box(at, 115, 28, 14, 0xFFC9A94A);
        box(at + 12, 117, 4, 10, PANEL);
    }

    private void digit(float x, float y, int value) {
        int on = DIGITS[value];
        segment(x + 3, y, 12, 4, on & 1);
        segment(x + 14, y + 3, 4, 13, on & 2);
        segment(x + 14, y + 19, 4, 13, on & 4);
        segment(x + 3, y + 31, 12, 4, on & 8);
        segment(x, y + 19, 4, 13, on & 16);
        segment(x, y + 3, 4, 13, on & 32);
        segment(x + 3, y + 15, 12, 4, on & 64);
    }

    private void segment(float x, float y, float w, float h, int lit) {
        box(x, y, w, h, lit != 0 ? LED : DIM);
    }

    private void analyzer() {
        box(30, 140, 580, 206, 0xFF000000);
        for (int y = BASE - HEIGHT; y < BASE; y += 19) {
            for (int x = 40; x < 610; x += 24) box(x, y, 2, 2, 0xFF26263C);
        }
        for (int i = 0; i < BARS; i++) {
            float x = 33 + i * 12, top = BASE - Math.round(bar[i] * HEIGHT / 6) * 6;
            // One gradient for the whole panel colors every bar by its height.
            box(x, top, 10, BASE - top, linear(0, BASE - HEIGHT, 0, BASE,
                    0xFFFF2A1F, 0xFFFF8A1F, 0xFFFFE52E, 0xFF5BFF2E, 0xFF12B81E));
            box(x, BASE - Math.round(peak[i] * HEIGHT / 6) * 6 - 4, 10, 3, 0xFFC8C8E0);
        }
        for (int y = BASE - 6; y > BASE - HEIGHT; y -= 6) seg(30, y, 610, y, 0xFF000000, 1.5f);
    }

    private void controls(float t, boolean music) {
        for (int i = 0; i < 5; i++) {
            float x = 32 + i * 44;
            box(x, 354, 40, 26, 0xFFB9B9D2);
            seg(x, 380, x + 40, 380, 0xFF11111E, 2);
            seg(x + 40, 354, x + 40, 380, 0xFF11111E, 2);
        }
        poly(PANEL, 60, 359, 60, 375, 48, 367);
        box(44, 359, 3, 16, PANEL);
        poly(PANEL, 90, 358, 90, 376, 106, 367);
        box(132, 359, 5, 16, PANEL);
        box(143, 359, 5, 16, PANEL);
        box(176, 359, 16, 16, PANEL);
        poly(PANEL, 216, 359, 216, 375, 228, 367);
        box(229, 359, 3, 16, PANEL);
        center("VOL", 290, 373, 0xFFB8B8D8, 14, bold);
        box(314, 364, 120, 8, 0xFF000000);
        box(314, 364, 72, 8, 0xFF5BFF2E);
        box(382, 359, 14, 18, 0xFFC9A94A);
        center("EQ", 484, 373, music ? LED : DIM, 16, bold);
        center("PL", 530, 373, DIM, 16, bold);
        center(music ? playState : stopState, 582, 373, music ? LED : 0xFFB8B8D8, 16, bold);
    }
}
