package com.marco.retro.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.Debug;
import android.os.SystemClock;
import android.view.View;
import com.marco.retro.diagnostics.SessionRecorder;
import com.marco.retro.player.Playlist;
import com.marco.retro.player.ScenePlayer;
import com.marco.retro.scene.Scene;
import com.marco.retro.scene.SceneCatalog;

/** Full-screen view that renders the active scene, letterboxed to keep its aspect ratio. */
public final class FrameView extends View implements SessionRecorder.Source {
    private static final long FRAME_MILLIS = 40;
    private static final long NAME_MILLIS = 2000;

    private ScenePlayer player;
    /** Catalog positions of the animations chosen by the user. */
    private int[] playlist;
    private long intervalMillis = 30000;
    private final Overlay overlay = new Overlay();
    /**
     * Scenes are painted in software on this single reused bitmap. The GPU only
     * receives the finished picture, which avoids the native memory growth seen
     * with hardware accelerated drawing on Android 6.
     */
    private final Bitmap buffer = Bitmap.createBitmap(Scene.WIDTH, Scene.HEIGHT, Bitmap.Config.ARGB_8888);
    private final Canvas bufferCanvas = new Canvas(buffer);
    private final Paint bufferPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Rect target = new Rect();
    /** Diagnostic timings shown on screen; remove once the start-up pause is fixed. */
    private long requestedAt;
    private long startWait;
    private long firstPaint;
    private long worstPaint;
    private long lastPaint;
    private long statsAt;
    private String stats = "";
    private Scene scene;
    private int sceneIndex = -1;
    private long nameUntil;
    private boolean running;
    private boolean showClock = true;
    private volatile long lastFrameAt = SystemClock.uptimeMillis();
    private volatile int sceneChanges;

    public FrameView(Context context) {
        super(context);
        boolean[] none = new boolean[SceneCatalog.size()];
        setPlaylist(Playlist.of(none));
    }

    /** Replaces the animations to play and starts from the first one. */
    public void setPlaylist(int[] positions) {
        playlist = positions;
        player = new ScenePlayer(playlist.length, intervalMillis, SystemClock.uptimeMillis());
        loadScene();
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
        intervalMillis = seconds * 1000L;
        player.setInterval(intervalMillis, SystemClock.uptimeMillis());
    }

    public void setShowClock(boolean show) {
        showClock = show;
        invalidate();
    }

    public void resume() {
        running = true;
        requestedAt = SystemClock.uptimeMillis();
        firstPaint = -1;
        worstPaint = 0;
        statsAt = 0;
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
        int wanted = playlist[player.index()];
        if (sceneIndex == wanted) {
            return;
        }
        sceneIndex = wanted;
        sceneChanges++;
        scene = SceneCatalog.get(sceneIndex).create();
        nameUntil = SystemClock.uptimeMillis() + NAME_MILLIS;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        long now = SystemClock.uptimeMillis();
        lastFrameAt = now;
        if (firstPaint < 0) {
            startWait = now - requestedAt;
        }
        paintFrame(now);
        measure(now);
        float scale = Math.min(getWidth() / (float) Scene.WIDTH, getHeight() / (float) Scene.HEIGHT);
        int width = Math.round(Scene.WIDTH * scale);
        int height = Math.round(Scene.HEIGHT * scale);
        int left = (getWidth() - width) / 2;
        int top = (getHeight() - height) / 2;
        target.set(left, top, left + width, top + height);
        canvas.drawColor(Color.BLACK);
        canvas.drawBitmap(buffer, null, target, bufferPaint);
        if (running) {
            if (player.tick(now)) {
                loadScene();
            }
            postInvalidateDelayed(FRAME_MILLIS);
        }
    }

    private void measure(long startedAt) {
        long end = SystemClock.uptimeMillis();
        lastPaint = end - startedAt;
        if (firstPaint < 0) {
            firstPaint = lastPaint;
        } else {
            worstPaint = Math.max(worstPaint, lastPaint);
        }
        if (end - statsAt >= 1000) {
            statsAt = end;
            stats = "espera " + startWait + " ms · 1er cuadro " + firstPaint + " ms · cuadro " + lastPaint
                    + " ms (máx " + worstPaint + ") · nativa " + Debug.getNativeHeapAllocatedSize() / 1048576 + " MB";
        }
    }

    private void paintFrame(long now) {
        buffer.eraseColor(Color.BLACK);
        // Wrap the clock every hour to keep float precision.
        scene.draw(bufferCanvas, (now % 3600000) / 1000f);
        if (showClock) {
            overlay.drawClock(bufferCanvas, scene.clockOnTop());
        }
        if (now < nameUntil) {
            overlay.drawName(bufferCanvas, getResources().getString(SceneCatalog.get(sceneIndex).nameRes));
        }
        overlay.drawStats(bufferCanvas, stats);
    }
}
