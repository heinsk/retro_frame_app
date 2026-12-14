package com.marco.retro.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import com.marco.retro.scene.Scene;
import com.marco.retro.scene.SceneCatalog;

/** Plays the opening animation once; a touch skips it. */
public final class IntroView extends View {
    private static final long FRAME_MILLIS = 40;

    private final SceneSurface surface = new SceneSurface();
    private final Scene scene;
    private final Runnable onFinish;
    private long startedAt;
    private boolean finished;

    public IntroView(Context context, String version, Runnable onFinish) {
        super(context);
        this.scene = SceneCatalog.intro(version);
        this.onFinish = onFinish;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        long now = SystemClock.uptimeMillis();
        if (startedAt == 0) {
            startedAt = now;
        }
        float seconds = (now - startedAt) / 1000f;
        scene.draw(surface.begin(), seconds);
        surface.present(canvas, getWidth(), getHeight());
        if (seconds < SceneCatalog.introSeconds()) {
            postInvalidateDelayed(FRAME_MILLIS);
        } else {
            // Not from inside onDraw, because finishing replaces this view.
            post(new Runnable() {
                @Override
                public void run() {
                    finish();
                }
            });
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_UP) {
            finish();
        }
        return true;
    }

    private void finish() {
        if (!finished) {
            finished = true;
            onFinish.run();
        }
    }
}
