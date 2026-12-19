package com.marco.retro.player;

/**
 * Decides which scene is active and when to advance. It has no Android
 * dependencies, so it can be unit tested on a plain JVM.
 */
public final class ScenePlayer {
    private final int count;
    private long intervalMillis;
    private long startedAt;
    private int index;
    private boolean pinned;

    public ScenePlayer(int count, long intervalMillis, long now) {
        if (count <= 0) {
            throw new IllegalArgumentException("count must be positive");
        }
        this.count = count;
        this.intervalMillis = intervalMillis;
        this.startedAt = now;
    }

    public int index() {
        return index;
    }

    public void next(long now) {
        show(index + 1, now);
    }

    public void previous(long now) {
        show(index - 1, now);
    }

    /** Advances if the current scene has been visible long enough. @return true if it changed. */
    public boolean tick(long now) {
        if (pinned || now - startedAt < intervalMillis) {
            return false;
        }
        next(now);
        return true;
    }

    /** While pinned the scene never advances by itself; manual changes still work. */
    public void setPinned(boolean pinned, long now) {
        this.pinned = pinned;
        restart(now);
    }

    public boolean isPinned() {
        return pinned;
    }

    /** Restarts the countdown, for example when the app returns to the foreground. */
    public void restart(long now) {
        startedAt = now;
    }

    public void setInterval(long millis, long now) {
        intervalMillis = millis;
        restart(now);
    }

    private void show(int target, long now) {
        index = (target + count) % count;
        restart(now);
    }
}
