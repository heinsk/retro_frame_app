package com.marco.retro.ui;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import com.marco.retro.scene.Scene;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Draws the clock and the scene name on top of an animation. */
final class Overlay {
    private static final int MARGIN = 18;
    private static final long MINUTE = 60000;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final SimpleDateFormat format = new SimpleDateFormat("HH:mm", Locale.getDefault());
    private long formattedMinute = -1;
    private String time = "";

    Overlay() {
        paint.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        paint.setColor(Color.WHITE);
    }

    void drawClock(Canvas canvas, boolean onTop) {
        long now = System.currentTimeMillis();
        // Format once per minute to avoid allocating on every frame.
        if (now / MINUTE != formattedMinute) {
            formattedMinute = now / MINUTE;
            time = format.format(new Date(now));
        }
        paint.setTextSize(40);
        paint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(time, Scene.WIDTH - MARGIN, onTop ? 44 : Scene.HEIGHT - MARGIN, paint);
    }

    void drawStats(Canvas canvas, String stats) {
        paint.setTextSize(18);
        paint.setTextAlign(Paint.Align.LEFT);
        canvas.drawText(stats, MARGIN, 56, paint);
    }

    void drawName(Canvas canvas, String name) {
        paint.setTextSize(22);
        paint.setTextAlign(Paint.Align.LEFT);
        canvas.drawText(name, MARGIN, 30, paint);
    }
}
