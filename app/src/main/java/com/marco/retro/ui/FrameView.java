package com.marco.retro.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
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
    private final SceneSurface surface = new SceneSurface();
    private Scene scene;
    private Runnable onSceneChange;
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

    /** The action runs every time another animation appears. */
    public void setOnSceneChange(Runnable action) {
        onSceneChange = action;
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

    /** @return position in the catalog of the animation on screen. */
    public int sceneIndex() {
        return sceneIndex;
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

    /** Keeps the current animation on screen until it is released. */
    public void setPinned(boolean pinned) {
        player.setPinned(pinned, SystemClock.uptimeMillis());
    }

    public boolean isPinned() {
        return player.isPinned();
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
        int wanted = playlist[player.index()];
        if (sceneIndex == wanted) {
            return;
        }
        sceneIndex = wanted;
        sceneChanges++;
        scene = SceneCatalog.get(sceneIndex).create();
        nameUntil = SystemClock.uptimeMillis() + NAME_MILLIS;
        if (onSceneChange != null) {
            onSceneChange.run();
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        long now = SystemClock.uptimeMillis();
        lastFrameAt = now;
        paintFrame(surface.begin(), now);
        surface.present(canvas, getWidth(), getHeight());
        if (running) {
            if (player.tick(now)) {
                loadScene();
            }
            postInvalidateDelayed(FRAME_MILLIS);
        }
    }

    private void paintFrame(Canvas canvas, long now) {
        // Wrap the clock every hour to keep float precision.
        scene.draw(canvas, (now % 3600000) / 1000f);
        if (showClock) {
            overlay.drawClock(canvas, scene.clockOnTop());
        }
        if (now < nameUntil) {
            overlay.drawName(canvas, getResources().getString(SceneCatalog.get(sceneIndex).nameRes));
        }
    }
}
