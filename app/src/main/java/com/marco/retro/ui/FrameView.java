package com.marco.retro.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.os.SystemClock;
import android.view.View;
import com.marco.retro.diagnostics.SessionRecorder;
import com.marco.retro.player.ScenePlayer;
import com.marco.retro.scene.Scene;
import com.marco.retro.scene.SceneCatalog;

/** Full-screen view that renders the active scene, letterboxed to keep its aspect ratio. */
public final class FrameView extends View implements SessionRecorder.Source {
    private static final long FRAME_MILLIS = 40;
    private static final long NAME_MILLIS = 2000;

    private final ScenePlayer player;
    private final Overlay overlay = new Overlay();
    private Scene scene;
    private int sceneIndex = -1;
    private long nameUntil;
    private boolean running;
    private boolean showClock = true;
    private volatile long lastFrameAt = SystemClock.uptimeMillis();
    private volatile int sceneChanges;

    public FrameView(Context context) {
        super(context);
        player = new ScenePlayer(SceneCatalog.size(), 30000, SystemClock.uptimeMillis());
        loadScene();
        nameUntil = 0;
    }

    @Override
    public String sceneName() {
        return getResources().getString(SceneCatalog.get(sceneIndex).nameRes);
    }

    @Override
    public long lastFrameAt() {
        return lastFrameAt;
    }

    @Override
    public int sceneChanges() {
        return sceneChanges;
    }

    @Override
    public void redraw() {
        postInvalidate();
    }

    public void next() {
        player.next(SystemClock.uptimeMillis());
        refresh();
    }

    public void previous() {
        player.previous(SystemClock.uptimeMillis());
        refresh();
    }

    public void setIntervalSeconds(int seconds) {
        player.setInterval(seconds * 1000L, SystemClock.uptimeMillis());
    }

    public void setShowClock(boolean show) {
        showClock = show;
        invalidate();
    }

    public void resume() {
        running = true;
        lastFrameAt = SystemClock.uptimeMillis();
        player.restart(SystemClock.uptimeMillis());
        invalidate();
    }

    public void pause() {
        running = false;
    }

    private void refresh() {
        loadScene();
        invalidate();
    }

    private void loadScene() {
        if (sceneIndex == player.index()) {
            return;
        }
        sceneIndex = player.index();
        sceneChanges++;
        scene = SceneCatalog.get(sceneIndex).create();
        nameUntil = SystemClock.uptimeMillis() + NAME_MILLIS;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        long now = SystemClock.uptimeMillis();
        lastFrameAt = now;
        canvas.drawColor(Color.BLACK);
        float scale = Math.min(getWidth() / (float) Scene.WIDTH, getHeight() / (float) Scene.HEIGHT);
        canvas.save();
        canvas.translate((getWidth() - Scene.WIDTH * scale) / 2, (getHeight() - Scene.HEIGHT * scale) / 2);
        canvas.scale(scale, scale);
        canvas.clipRect(0, 0, Scene.WIDTH, Scene.HEIGHT);
        // Wrap the clock every hour to keep float precision.
        scene.draw(canvas, (now % 3600000) / 1000f);
        if (showClock) {
            overlay.drawClock(canvas, scene.clockOnTop());
        }
        if (now < nameUntil) {
            overlay.drawName(canvas, getResources().getString(SceneCatalog.get(sceneIndex).nameRes));
        }
        canvas.restore();
        if (running) {
            if (player.tick(now)) {
                loadScene();
            }
            postInvalidateDelayed(FRAME_MILLIS);
        }
    }
}
