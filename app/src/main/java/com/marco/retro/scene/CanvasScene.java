package com.marco.retro.scene;

import android.graphics.Canvas;
import com.marco.retro.render.Painter;

/**
 * Base class for scenes drawn with {@link Painter}. It prepares the canvas and
 * maps the design size of each scene onto the common virtual surface.
 */
abstract class CanvasScene extends Painter implements Scene {
    /** Source of the texts; empty until the app provides the real one. */
    static Strings strings = new Strings() {
        @Override
        public String get(int id) {
            return "";
        }
    };

    static String string(int id) {
        return strings.get(id);
    }

    /** Factor for scenes designed on a 640x400 surface. */
    static final float SMALL_DESIGN = 1.5f;

    private final float scale;

    CanvasScene() {
        this(SMALL_DESIGN);
    }

    CanvasScene(float scale) {
        this.scale = scale;
    }

    @Override
    public final void draw(Canvas canvas, float seconds) {
        attach(canvas);
        g.save();
        g.scale(scale, scale);
        render(seconds);
        g.restore();
    }

    @Override
    public boolean clockOnTop() {
        return false;
    }

    /** Draws the scene in its own design coordinates. */
    abstract void render(float t);
}
