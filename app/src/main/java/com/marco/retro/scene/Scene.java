package com.marco.retro.scene;

import android.graphics.Canvas;

/** One full-screen animation. */
public interface Scene {
    /** Width of the virtual surface every scene draws into. */
    int WIDTH = 960;
    /** Height of the virtual surface every scene draws into. */
    int HEIGHT = 600;

    /**
     * Draws one frame.
     *
     * @param canvas  canvas already scaled to the {@link #WIDTH} x {@link #HEIGHT} surface
     * @param seconds monotonically increasing time used to drive the motion
     */
    void draw(Canvas canvas, float seconds);

    /** @return true if the clock overlay must be placed at the top to avoid hiding content. */
    boolean clockOnTop();
}
