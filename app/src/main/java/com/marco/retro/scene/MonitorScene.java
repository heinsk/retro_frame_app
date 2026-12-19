package com.marco.retro.scene;

import android.graphics.Path;
import android.graphics.Typeface;
import com.marco.retro.audio.SoundTrace;

/**
 * Base of the scenes that run inside an 80s computer monitor: plastic case, glass
 * with rounded corners, scanlines and a row of LEDs that follows the music. The
 * subclasses only draw what is shown on the screen.
 */
abstract class MonitorScene extends CanvasScene {
    /** Edges of the screen, which scenes can use to place their content. */
    static final float X0 = 60, Y0 = 48, X1 = 900, Y1 = 552;
    private static final float RADIUS = 48;
    private static final int PLASTIC = 0xFFC9BFA6, SHADE = 0xFF8F866F, LED_OFF = 0xFF4A4432;

    private final SoundSource sound;
    private final Typeface mono = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD);
    private final Path screen = new Path();
    private final float[] wave = new float[SoundTrace.POINTS];
    private float pulse;

    MonitorScene(SoundSource sound) {
        super(1f);
        this.sound = sound;
        // The glass is a rectangle with rounded corners, built once.
        for (int corner = 0; corner < 4; corner++) {
            float cx = corner == 0 || corner == 3 ? X0 + RADIUS : X1 - RADIUS;
            float cy = corner < 2 ? Y0 + RADIUS : Y1 - RADIUS;
            for (int i = 0; i <= 8; i++) {
                float a = PI + (corner * 8 + i) * PI / 16;
                float x = cx + cos(a) * RADIUS, y = cy + sin(a) * RADIUS;
                if (corner == 0 && i == 0) {
                    screen.moveTo(x, y);
                } else {
                    screen.lineTo(x, y);
                }
            }
        }
        screen.close();
    }

    /** Draws what the screen shows, inside the rectangle from {@link #X0},{@link #Y0} to {@link #X1},{@link #Y1}. */
    abstract void screen(float t);

    /** Draws a text in the bold monospaced letters of the old machines. */
    final void label(String text, float x, float y, int color, float size) {
        paint.setTypeface(mono);
        paint.setTextSize(size);
        base(color);
        g.drawText(text, x, y, paint);
    }

    /** Like {@link #label(String, float, float, int, float)}, with light bleeding sideways as on a tube. */
    final void glowLabel(String text, float x, float y, int color, float size) {
        label(text, x - 2, y, withAlpha(.3f, color), size);
        label(text, x + 2, y, withAlpha(.3f, color), size);
        label(text, x, y, color, size);
    }

    /** Draws the first characters of a line of text, which lets a scene type it letter by letter. */
    final void label(char[] text, int count, float x, float y, int color, float size) {
        paint.setTypeface(mono);
        paint.setTextSize(size);
        base(color);
        g.drawText(text, 0, count, x, y, paint);
    }

    /** Paints the border around the picture; scenes can override it to animate it. */
    void border(float t) {
        box(X0, Y0, X1 - X0, Y1 - Y0, 0xFF12401F);
    }

    /** @return the strength of the beat of the music, between 0 and 1. */
    final float beat() {
        return Math.min(1, pulse);
    }

    @Override
    final void render(float t) {
        float level = sound.read(wave);
        pulse = Math.max(Math.max(0, level) * 3.2f - .2f, pulse * .85f);
        box(0, 0, 960, 600, linear(0, 0, 0, 600, 0xFFD8CFB8, PLASTIC, 0xFFA89E86));
        g.save();
        g.clipPath(screen);
        border(t);
        screen(t);
        glass(t);
        g.restore();
        case_();
    }

    private void glass(float t) {
        for (float y = Y0; y < Y1; y += 4) {
            seg(X0, y, X1, y, 0x30000000, 1.6f);
        }
        disc(480, 300, 640, radial(480, 300, 300, 640, 0x00000000, 0xDD000000));
        box(X0, (t * 70) % 640 - 60, X1 - X0, 50, 0x0AFFFFFF);
        box(X0, Y0, X1 - X0, Y1 - Y0, withAlpha(.02f + .02f * sin(t * 41), WHITE));
        poly(0x0AFFFFFF, 90, 70, 360, 70, 190, 250, 80, 250);
    }

    private void case_() {
        g.drawPath(screen, stroke(base(0xFF3A3524), 7));
        g.drawPath(screen, stroke(base(SHADE), 2));
        box(0, 562, 960, 38, linear(0, 562, 0, 600, SHADE, 0xFF6F6753));
        label("RETRO", 78, 590, 0xFF4A4432, 20);
        for (int i = 0; i < 8; i++) {
            boolean lit = i < 1 + pulse * 8;
            box(640 + i * 20, 574, 13, 12, lit ? (i > 5 ? 0xFFFF3B3B : 0xFF3BFF6E) : LED_OFF);
        }
        disc(850, 580, 6, withAlpha(.5f, 0xFFFF3B3B));
        disc(850, 580, 3.5f, 0xFFFF3B3B);
        seg(0, 3, 960, 3, 0x66FFFFFF, 3);
    }
}
