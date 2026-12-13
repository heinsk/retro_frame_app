package com.marco.retro.render;

import android.graphics.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

/**
 * Small set of drawing primitives over {@link Canvas}. It reuses a single Paint
 * and Path so that scenes do not allocate them on every frame.
 *
 * <p>Call {@link #attach(Canvas)} before drawing each frame.
 */
public class Painter {
    protected static final float PI = (float) Math.PI;
    protected static final int PINK = 0xFFFF3FA4, CYAN = 0xFF2DE2E6, YEL = 0xFFFFD23C,
            VIO = 0xFFB388FF, WHITE = 0xFFFFFFFF;

    protected final Random rnd = new Random();
    protected final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    protected final Path path = new Path();
    protected final RectF oval = new RectF();
    /**
     * Gradients hold native memory that old Android versions release late, so
     * they are cached. The least recently used one is dropped when full.
     */
    private final Map<Long, Shader> shaders = new LinkedHashMap<Long, Shader>(64, .75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Long, Shader> eldest) {
            return size() > MAX_SHADERS;
        }
    };
    private static final int MAX_SHADERS = 128;
    private static final long PRIME = 1000003L;
    protected Canvas g;
    /** Global opacity applied to solid colors and shaders, 0..1. */
    protected float opacity = 1f;
    /** When true, shapes are blended additively (used for light glows). */
    protected boolean additive = false;
    private final PorterDuffXfermode add = new PorterDuffXfermode(PorterDuff.Mode.ADD);

    protected void attach(Canvas canvas) {
        g = canvas;
        opacity = 1f;
        additive = false;
    }

    /** Random number in [0, 1). */
    protected float random() { return rnd.nextFloat(); }
    protected static float sin(float a) { return (float) Math.sin(a); }
    protected static float cos(float a) { return (float) Math.cos(a); }
    /** ARGB color from a 0..1 alpha and 0..255 channels. */
    protected static int rgb(float a, int r, int gg, int b) {
        return Color.argb((int) (255 * Math.max(0, Math.min(1, a))), r, gg, b);
    }
    /** Same color with the given 0..1 alpha. */
    protected static int withAlpha(float a, int c) { return rgb(a, Color.red(c), Color.green(c), Color.blue(c)); }
    protected static float[] floats(float... v) { return v; }
    protected static int[] ints(int... v) { return v; }

    /** Resets the shared paint to a solid fill. */
    protected Paint base(int color) {
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        paint.setAlpha((int) (Color.alpha(color) * Math.max(0, Math.min(1, opacity))));
        paint.setXfermode(additive ? add : null);
        return paint;
    }
    protected Paint fill(Shader s) { base(WHITE); paint.setShader(s); return paint; }
    protected Paint stroke(Paint q, float w) {
        q.setStyle(Paint.Style.STROKE);
        q.setStrokeWidth(w);
        q.setStrokeCap(Paint.Cap.ROUND);
        return q;
    }
    /** Linear gradient with evenly spaced colors. */
    protected Shader linear(float x0, float y0, float x1, float y1, int... c) {
        long key = key('L', c, x0, y0, x1, y1);
        Shader shader = shaders.get(key);
        if (shader == null) {
            shader = new LinearGradient(x0, y0, x1, y1, c, null, Shader.TileMode.CLAMP);
            shaders.put(key, shader);
        }
        return shader;
    }
    /** Radial gradient that starts at radius r0 and ends at r1. */
    protected Shader radial(float x, float y, float r0, float r1, int... c) {
        long key = key('R', c, x, y, r0, r1);
        Shader shader = shaders.get(key);
        if (shader == null) {
            float[] stops = new float[c.length];
            float s = Math.min(0.99f, r0 / r1);
            for (int i = 0; i < c.length; i++) stops[i] = s + (1 - s) * i / (c.length - 1);
            shader = new RadialGradient(x, y, Math.max(1f, r1), c, stops, Shader.TileMode.CLAMP);
            shaders.put(key, shader);
        }
        return shader;
    }
    /** Hashes the gradient definition without building temporary strings. */
    private static long key(char type, int[] colors, float x0, float y0, float x1, float y1) {
        long key = type;
        key = key * PRIME + Float.floatToIntBits(x0);
        key = key * PRIME + Float.floatToIntBits(y0);
        key = key * PRIME + Float.floatToIntBits(x1);
        key = key * PRIME + Float.floatToIntBits(y1);
        for (int color : colors) key = key * PRIME + color;
        return key;
    }

    /**
     * Rounds a changing size to a step, so that animated gradients reuse a few
     * cached shaders instead of creating one per frame.
     */
    protected static float snap(float value, float step) {
        return Math.round(value / step) * step;
    }

    /** Moves the origin, so a moving shape can use a constant (cached) gradient. */
    protected void pushOrigin(float x, float y) {
        g.save();
        g.translate(x, y);
    }

    protected void popOrigin() {
        g.restore();
    }

    private Path trace(float[] v) {
        path.reset();
        path.moveTo(v[0], v[1]);
        for (int i = 2; i + 1 < v.length; i += 2) path.lineTo(v[i], v[i + 1]);
        return path;
    }
    /** Filled rectangle. */
    protected void box(float x, float y, float w, float h, int c) { g.drawRect(x, y, x + w, y + h, base(c)); }
    protected void box(float x, float y, float w, float h, Shader s) { g.drawRect(x, y, x + w, y + h, fill(s)); }
    protected void disc(float x, float y, float rad, int c) { g.drawCircle(x, y, rad, base(c)); }
    protected void disc(float x, float y, float rad, Shader s) { g.drawCircle(x, y, rad, fill(s)); }
    /** Filled polygon from x,y pairs. */
    protected void poly(int c, float... v) { Path q = trace(v); q.close(); g.drawPath(q, base(c)); }
    protected void poly(Shader s, float... v) { Path q = trace(v); q.close(); g.drawPath(q, fill(s)); }
    protected void outline(int c, float w, float... v) { Path q = trace(v); q.close(); g.drawPath(q, stroke(base(c), w)); }
    /** Open polyline from x,y pairs. */
    protected void line(int c, float w, float... v) { g.drawPath(trace(v), stroke(base(c), w)); }
    protected void line(Shader s, float w, float... v) { g.drawPath(trace(v), stroke(fill(s), w)); }
    /** Single straight segment. */
    protected void seg(float x0, float y0, float x1, float y1, int c, float w) { g.drawLine(x0, y0, x1, y1, stroke(base(c), w)); }
    /** Stroked arc; angles in radians. */
    protected void arc(float x, float y, float rad, int c, float w, float a0, float a1) {
        oval.set(x - rad, y - rad, x + rad, y + rad);
        g.drawArc(oval, a0 * 180 / PI, (a1 - a0) * 180 / PI, false, stroke(base(c), w));
    }
    protected void ring(float x, float y, float rad, int c, float w) { g.drawCircle(x, y, rad, stroke(base(c), w)); }
    protected void ellipseFill(float x, float y, float rx, float ry, float rot, int c) {
        g.save(); g.translate(x, y); g.rotate(rot * 180 / PI);
        oval.set(-rx, -ry, rx, ry);
        g.drawOval(oval, base(c));
        g.restore();
    }
    protected void ellipseArc(float x, float y, float rx, float ry, float rot, float a0, float a1, int c, float w) {
        g.save(); g.translate(x, y); g.rotate(rot * 180 / PI);
        oval.set(-rx, -ry, rx, ry);
        g.drawArc(oval, a0 * 180 / PI, (a1 - a0) * 180 / PI, false, stroke(base(c), w));
        g.restore();
    }
    protected void text(String s, float x, float y, int c, float size) {
        base(c);
        paint.setTypeface(Typeface.MONOSPACE);
        paint.setTextSize(size);
        paint.setTextAlign(Paint.Align.LEFT);
        g.drawText(s, x, y, paint);
    }
    protected void center(String s, float x, float y, int c, float size, Typeface face) {
        base(c);
        paint.setTypeface(face);
        paint.setTextSize(size);
        paint.setTextAlign(Paint.Align.CENTER);
        g.drawText(s, x, y, paint);
        paint.setTextAlign(Paint.Align.LEFT);
    }
    protected void clipCircle(float x, float y, float rad) {
        path.reset();
        path.addCircle(x, y, rad, Path.Direction.CW);
        g.clipPath(path);
    }
    protected void roundRect(float x, float y, float w, float h, float rad, Paint q) {
        oval.set(x, y, x + w, y + h);
        g.drawRoundRect(oval, rad, rad, q);
    }

    /** Closed polygon from x,y pairs. */
    protected Path closed(float... v) {
        Path q = trace(v);
        q.close();
        return q;
    }

    /** Scrolling perspective grid, the classic 80s floor. */
    protected void perspectiveGrid(float t, int lines, float step, float horizon, float a, float w) {
        for (int i = -10; i <= 10; i++) seg(320 + i * step, horizon, 320 + i * 110, 400, withAlpha(a, PINK), w);
        for (int i = 0; i < lines; i++) {
            float z = (i + (t * .8f) % 1) / lines, y = horizon + (400 - horizon) * z * z;
            seg(0, y, 640, y, withAlpha(a, PINK), w);
        }
    }
}
