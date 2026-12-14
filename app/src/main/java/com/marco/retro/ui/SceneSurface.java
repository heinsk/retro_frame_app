package com.marco.retro.ui;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import com.marco.retro.scene.Scene;

/**
 * Scenes are painted in software on a single reused bitmap. The GPU only
 * receives the finished picture, which avoids the native memory growth seen
 * with hardware accelerated drawing on Android 6.
 */
final class SceneSurface {
    private final Bitmap buffer = Bitmap.createBitmap(Scene.WIDTH, Scene.HEIGHT, Bitmap.Config.ARGB_8888);
    private final Canvas canvas = new Canvas(buffer);
    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Rect target = new Rect();

    /** Clears the picture and returns the canvas to paint the next one. */
    Canvas begin() {
        buffer.eraseColor(Color.BLACK);
        return canvas;
    }

    /** Shows the picture centered on the screen, keeping its aspect ratio. */
    void present(Canvas screen, int screenWidth, int screenHeight) {
        float scale = Math.min(screenWidth / (float) Scene.WIDTH, screenHeight / (float) Scene.HEIGHT);
        int width = Math.round(Scene.WIDTH * scale);
        int height = Math.round(Scene.HEIGHT * scale);
        int left = (screenWidth - width) / 2;
        int top = (screenHeight - height) / 2;
        target.set(left, top, left + width, top + height);
        screen.drawColor(Color.BLACK);
        screen.drawBitmap(buffer, null, target, paint);
    }
}
