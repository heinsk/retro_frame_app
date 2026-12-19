package com.marco.retro.scene;

import android.graphics.Path;

/**
 * Neon wireframe hologram in the spirit of 80s TV openings. A glowing human figure is scanned
 * in line by line over a neon grid, then a detailed sports car draws itself in light and
 * drives away. The car is a side view with a little depth, so it sways gently as if the camera
 * moved around it. All the shapes are original.
 *
 * <p>Light on memory: no bitmaps. The figure and the car are a few paths built once; every
 * frame only strokes them and draws some lines clipped to their shape.
 */
final class NeonCarScene extends CanvasScene {
    private static final float HORIZON = 215;
    private static final int BLUE = 0xFF1C5BFF, ICE = 0xFFB9F8FF, NIGHT = 0xFF02030F, RED = 0xFFFF3B3B;

    // ---- timeline, in seconds ----
    private static final float SCAN_START = 1.6f, SCAN_TIME = 3.2f, ERASE_START = 6.1f, ERASE_TIME = 1.2f;
    /** The figure turns into a sphere of light, which flies to the car and starts drawing it. */
    private static final float GATHER_START = 6.8f, GATHER_TIME = .7f, FLIGHT_START = 7.6f, FLIGHT_TIME = 1.0f;
    private static final float TRACE_START = 8.6f, TRACE_TIME = 4.2f, HOP = .09f, PART_SPEED = 500;
    private static final float DETAIL_TIME = 1.6f, LAUNCH_TIME = 3f, TAIL = 1.4f;

    // ---- the human figure: right half of the body, from the top of the head to the crotch ----
    private static final float FIGURE_X = 320, FEET = 329, TOP = 96;
    private static final float[] BODY_RIGHT = {0, 96, 6, 97, 10.5f, 101, 11.5f, 108, 10.5f, 115, 8, 120.5f, 7, 125,
            6.8f, 130, 7.2f, 135, 13, 138.5f, 21, 141, 26, 144.5f, 24.5f, 152, 22, 164, 20, 174, 17, 182, 16.5f, 190,
            17.5f, 200, 20, 208, 21.5f, 214, 21, 230, 19.3f, 250, 16.3f, 270, 16.9f, 285, 15.5f, 300, 12.8f, 316, 14, 322,
            16.5f, 327, 16, 329, 4, 329, 4.5f, 322, 5.2f, 316, 3.6f, 300, 2.5f, 285, 3.7f, 270, 2.2f, 250, 1.5f, 230,
            1.6f, 218, 0, 212};
    /** Arm and hand: the wrist is narrow, the hand is about a ninth of the height and has a thumb. */
    private static final float[] ARM_RIGHT = {31, 145.5f, 36, 147, 37.6f, 151, 38.4f, 160, 39.5f, 172, 40.3f, 185,
            41, 195, 40.5f, 207, 39.8f, 215, 39.3f, 219, 41, 224, 42, 230, 41.6f, 236, 40.2f, 241, 38.3f, 243.5f,
            36, 243, 34.5f, 240, 33.6f, 236, 32.2f, 233, 30.8f, 229, 32, 224, 33.6f, 219, 32.6f, 207, 31.3f, 195,
            31.7f, 185, 28.9f, 172, 26.8f, 160, 25, 151, 26.5f, 147};

    // ---- the electronic suit: lines relative to the center of the figure (the left side is mirrored) ----
    private static final float[][] SUIT_SIDE = {
        {14, 140, 24, 142, 32, 148},                                    // shoulder
        {10, 141, 17, 152, 16, 170, 13, 184},                           // chest plate
        {3, 262, 16.5f, 262, 16.5f, 277, 3, 277, 3, 262},               // knee pad
        {3.4f, 306, 13.2f, 306},                                        // boot top
        {35, 234, 35.4f, 242}, {37, 233, 37.4f, 243}, {39, 233, 39.2f, 242},   // fingers
    };
    private static final float[][] SUIT_NEON = {
        {16, 170, 12.5f, 190, 16, 208, 17, 230, 15.3f, 250, 12.3f, 270, 12.9f, 285, 11.5f, 300, 9, 316},   // leg
        {34, 160, 36, 185, 36.2f, 215},                                 // arm
        {33.4f, 218, 39.6f, 218}, {4.8f, 322, 15.5f, 322},              // glove cuff and toe cap
    };
    private static final float[][] SUIT_CENTER = {
        {-10, 141, 0, 149, 10, 141},                                    // collar
        {-7.5f, 137, -3, 138.5f, 0, 139, 3, 138.5f, 7.5f, 137},
        {-19.5f, 200, 0, 201.5f, 19.5f, 200}, {-20, 206, 0, 207.5f, 20, 206},   // belt
    };
    private static final float[] VISOR = {-10.5f, 106.5f, 10.5f, 106.5f, 10, 113, 0, 115, -10, 113};
    private static final float[] YOKE = {-10, 141, 0, 149, 10, 141, 17, 152, 16, 170, 0, 176, -16, 170, -17, 152};
    private static final float[] BELT = {-20, 200, 20, 200, 20, 206, -20, 206};
    private static final float[][] SUIT_SIDE_BOTH = both(SUIT_SIDE), SUIT_NEON_BOTH = both(SUIT_NEON);

    /** The given lines followed by their mirror images. */
    private static float[][] both(float[][] lines) {
        float[][] out = new float[lines.length * 2][];
        for (int i = 0; i < lines.length; i++) {
            out[i] = lines[i];
            out[i + lines.length] = new float[lines[i].length];
            for (int k = 0; k < lines[i].length; k += 2) {
                out[i + lines.length][k] = -lines[i][k];
                out[i + lines.length][k + 1] = lines[i][k + 1];
            }
        }
        return out;
    }

    // ---- the car, side view, nose to the right, ground at y = 0 ----
    private static final float WHEEL_R = 19.5f, WHEEL_X = 77, WHEEL_Y = -19.5f, ARCH_R = 23, SILL = -12, CAR_Y = 312;
    /** Where the outline of the car starts, on the screen: the sphere flies there. */
    private static final float START_X = 320 - 128 * 1.8f, START_Y = CAR_Y - 12 * 1.8f;
    private static final int ARCH_STEPS = 10;
    /** Outline of the sports coupe, from the rear bumper along the sill, over the wheel arches, hood, roof and tail. */
    private static final float[] CAR = buildCar();
    private static final float[] WINDOW = {24, -50, 0, -65, -14, -68.5f, -38, -69, -60, -64.5f, -82, -54, -80, -51};
    private static final float[] DOOR = {36, -49, 40, -14, -50, -14, -52, -49};
    private static final float[] CREASE = {126, -36, 60, -44, 30, -47};
    private static final float[] DUCKTAIL = {-122, -50, -134, -55, -116, -52};
    private static final float[] SPLITTER = {136, -14, 141, -10, 108, -10};
    private static final float[] HEADLIGHT = {106, -41, 132, -35, 133, -29, 108, -34};
    private static final float[] MIRROR = {20, -52, 30, -55, 33, -51, 24, -50};

    /** Builds the outline; the wheel arches are circles around each wheel so the wheels always fit. */
    private static float[] buildCar() {
        float[] out = new float[220];
        int n = 0;
        float[][] start = {{-128, SILL}};
        out[n++] = start[0][0];
        out[n++] = start[0][1];
        float a0 = (float) Math.asin((WHEEL_Y - SILL) / -ARCH_R);
        for (int wheel = 0; wheel < 2; wheel++) {
            float cx = wheel == 0 ? -WHEEL_X : WHEEL_X;
            for (int k = 0; k <= ARCH_STEPS; k++) {
                float a = (float) Math.PI + a0 - k * ((float) Math.PI + 2 * a0) / ARCH_STEPS;
                out[n++] = cx + ARCH_R * (float) Math.cos(a);
                out[n++] = WHEEL_Y - ARCH_R * (float) Math.sin(a);
            }
        }
        float[] rest = {130, SILL, 136, -16, 137, -28, 132, -35, 100, -41, 60, -45.5f, 30, -48.5f, 14, -58, -2, -67,
                -14, -70.5f, -38, -71, -62, -66, -90, -55, -112, -51, -124, -50, -132, -45, -134, -30, -133, -18,
                -128, SILL};
        System.arraycopy(rest, 0, out, n, rest.length);
        return java.util.Arrays.copyOf(out, n + rest.length);
    }

    private static final int TREAD_MARKS = 14, CIRCLE_POINTS = 24;
    /** Near parts that are drawn again on the far side of the car: window, door, wheels, lights, splitter, ducktail. */
    private static final int[] FAR_SOURCE = {0, 2, 4, 5, 6, 7, 8, 11, 10, 12};
    private static final int NEAR_PARTS = 22;
    private static final float FAR_PART_ALPHA = .6f;
    /** Pieces of the car that the sphere draws after the outline, in order: points, color and width. */
    private static final float[][] PARTS = withFarSide(buildParts());
    private static final int[] PART_COLOR = {ICE, ICE, ICE, ICE, CYAN, PINK, CYAN, PINK, WHITE, ICE, PINK, RED, ICE, ICE,
            ICE, ICE, PINK, ICE, ICE, ICE, WHITE, YEL};
    private static final float[] PART_WIDTH = {1.6f, 1.4f, 1.3f, 2.2f, 1.8f, 1.4f, 1.8f, 1.4f, 2, 1.4f, 2.4f, 4, 1.8f,
            1.4f, 1.3f, 1.6f, 2.6f, 1.6f, 1.2f, 1.3f, 1.6f, 2};

    private static float[] circle(float x, float y, float r) {
        float[] c = new float[(CIRCLE_POINTS + 1) * 2];
        for (int i = 0; i <= CIRCLE_POINTS; i++) {
            float a = i * 2 * (float) Math.PI / CIRCLE_POINTS;
            c[i * 2] = x + r * (float) Math.cos(a);
            c[i * 2 + 1] = y + r * (float) Math.sin(a);
        }
        return c;
    }

    private static float[] looped(float[] open) {
        float[] c = java.util.Arrays.copyOf(open, open.length + 2);
        c[open.length] = open[0];
        c[open.length + 1] = open[1];
        return c;
    }

    private static float[][] buildParts() {
        return new float[][] {
            looped(WINDOW),                                              // glass
            {-24, -68.5f, -22, -50},                                     // pillar between the windows
            DOOR,
            {-34, -41, -20, -41},                                        // door handle
            circle(-WHEEL_X, WHEEL_Y, WHEEL_R),                          // rear tire
            circle(-WHEEL_X, WHEEL_Y, 13),                               // rear rim
            circle(WHEEL_X, WHEEL_Y, WHEEL_R),                           // front tire
            circle(WHEEL_X, WHEEL_Y, 13),                                // front rim
            looped(HEADLIGHT),
            {124, -24, 135, -24, 135, -20.8f, 124, -20.8f, 124, -17.6f, 135, -17.6f},   // air intake
            SPLITTER,
            {-133.5f, -43, -133.5f, -30},                                // tail light
            DUCKTAIL,
            circle(-130, -16, 3.2f),                                     // exhaust
            CREASE,
            looped(MIRROR),
            {-50, -17, 50, -17},                                         // neon under the doors
            {56, -44, 66, -47, 84, -43},                                 // hood scoop
            {-50, -24, 40, -24},                                         // side skirt
            circle(-95, -46, 3),                                         // fuel cap
            circle(124, -16, 3.2f),                                      // fog light
            circle(112, -30, 2.2f),                                      // side marker light
        };
    }

    /** The near parts followed by the ones of the far side, which share their points. */
    private static float[][] withFarSide(float[][] near) {
        float[][] all = java.util.Arrays.copyOf(near, near.length + FAR_SOURCE.length);
        for (int i = 0; i < FAR_SOURCE.length; i++) {
            all[near.length + i] = near[FAR_SOURCE[i]];
        }
        return all;
    }

    private static int partColor(int i) {
        return PART_COLOR[i < NEAR_PARTS ? i : FAR_SOURCE[i - NEAR_PARTS]];
    }

    private static float partWidth(int i) {
        return i < NEAR_PARTS ? PART_WIDTH[i] : PART_WIDTH[FAR_SOURCE[i - NEAR_PARTS]] * .8f;
    }
    /** Height of the car around which the far side shrinks. */
    private static final float FAR_PIVOT = 30, FAR_SCALE = .93f;

    private final Path body = new Path(), armRight = new Path(), armLeft = new Path(), carShape = new Path();
    private final Path rearArch = new Path(), frontArch = new Path();
    /** Distance along the car outline at each point, so that the light draws it at a steady speed. */
    private final float[] along = new float[CAR.length / 2];
    private final float[] quad = new float[8];
    /** When each part starts to be drawn and how long it takes; the sphere hops between parts. */
    private final float[] partStart = new float[PARTS.length], partTime = new float[PARTS.length];
    private final float detailStart, launchStart, cycle;
    /** Longest jump of the clock followed by the story, so a pause does not skip it. */
    private static final float MAX_STEP = .25f;
    private float lastClock = -1, story;
    private float headX, headY;
    /** Sideways offset of the far side; it sways with time, like a camera moving around the car. */
    private float farDx;

    NeonCarScene() {
        float at = TRACE_START + TRACE_TIME;
        for (int i = 0; i < PARTS.length; i++) {
            partTime[i] = Math.max(.2f, length(PARTS[i]) / PART_SPEED);
            partStart[i] = at + HOP;
            at = partStart[i] + partTime[i];
        }
        detailStart = at + .2f;
        launchStart = detailStart + DETAIL_TIME + .5f;
        cycle = launchStart + LAUNCH_TIME + TAIL;
        // The figure: smooth closed curves through the points, mirrored for the left side.
        int half = BODY_RIGHT.length / 2;
        float[] full = new float[BODY_RIGHT.length + (half - 2) * 2];
        System.arraycopy(BODY_RIGHT, 0, full, 0, BODY_RIGHT.length);
        for (int i = 0; i < half - 2; i++) {
            int from = half - 2 - i;
            full[BODY_RIGHT.length + i * 2] = -BODY_RIGHT[from * 2];
            full[BODY_RIGHT.length + i * 2 + 1] = BODY_RIGHT[from * 2 + 1];
        }
        spline(body, full);
        spline(armRight, ARM_RIGHT);
        float[] mirrored = new float[ARM_RIGHT.length];
        for (int i = 0; i < mirrored.length; i += 2) {
            mirrored[i] = -ARM_RIGHT[i];
            mirrored[i + 1] = ARM_RIGHT[i + 1];
        }
        spline(armLeft, mirrored);

        carShape.moveTo(CAR[0], CAR[1]);
        for (int i = 1; i < along.length; i++) {
            carShape.lineTo(CAR[i * 2], CAR[i * 2 + 1]);
            float dx = CAR[i * 2] - CAR[i * 2 - 2], dy = CAR[i * 2 + 1] - CAR[i * 2 - 1];
            along[i] = along[i - 1] + (float) Math.sqrt(dx * dx + dy * dy);
        }
        carShape.close();
        int per = ARCH_STEPS + 1;
        for (int k = 0; k < per; k++) {
            float rx = CAR[(1 + k) * 2], ry = CAR[(1 + k) * 2 + 1], fx = CAR[(1 + per + k) * 2], fy = CAR[(1 + per + k) * 2 + 1];
            if (k == 0) {
                rearArch.moveTo(rx, ry);
                frontArch.moveTo(fx, fy);
            } else {
                rearArch.lineTo(rx, ry);
                frontArch.lineTo(fx, fy);
            }
        }
        frontArch.close();
        rearArch.close();
    }

    private static float length(float[] p) {
        float total = 0;
        for (int i = 2; i < p.length; i += 2) {
            float dx = p[i] - p[i - 2], dy = p[i + 1] - p[i - 1];
            total += (float) Math.sqrt(dx * dx + dy * dy);
        }
        return total;
    }

    /** Closed smooth curve (Catmull-Rom) through the points; x is relative to the figure's center. */
    private static void spline(Path out, float[] p) {
        int n = p.length / 2;
        out.moveTo(FIGURE_X + p[0], p[1]);
        for (int i = 0; i < n; i++) {
            float x0 = p[((i + n - 1) % n) * 2], y0 = p[((i + n - 1) % n) * 2 + 1];
            float x1 = p[i * 2], y1 = p[i * 2 + 1];
            float x2 = p[((i + 1) % n) * 2], y2 = p[((i + 1) % n) * 2 + 1];
            float x3 = p[((i + 2) % n) * 2], y3 = p[((i + 2) % n) * 2 + 1];
            out.cubicTo(FIGURE_X + x1 + (x2 - x0) / 6, y1 + (y2 - y0) / 6, FIGURE_X + x2 - (x3 - x1) / 6,
                    y2 - (y3 - y1) / 6, FIGURE_X + x2, y2);
        }
        out.close();
    }

    @Override
    void render(float t) {
        // The host passes a wall clock, so the story is timed from the first frame to always start at the figure.
        float step = lastClock < 0 ? 0 : t - lastClock;
        lastClock = t;
        story = (story + Math.max(0, Math.min(step, MAX_STEP))) % cycle;
        float local = story;
        float fade = Math.min(ease(local / 1.2f), ease((cycle - local) / 1.2f));
        backdrop();
        float launch = clamp((local - launchStart) / LAUNCH_TIME);
        grid(local * .6f + 5 * ease(launch), fade);
        if (local < ERASE_START + ERASE_TIME) {
            figure(local, ease((local - SCAN_START) / SCAN_TIME), ease((local - ERASE_START) / ERASE_TIME), fade);
        }
        if (local > GATHER_START && local < TRACE_START) {
            flyingSphere(local, fade);
        }
        if (local > TRACE_START - .2f) {
            car(local, launch, fade);
        }
        if (fade < 1) {
            box(0, 0, 640, 400, withAlpha(1 - fade, 0xFF000000));
        }
    }

    /** The light of the figure gathers into a sphere at its head, then flies to where the car begins. */
    private void flyingSphere(float local, float fade) {
        float cx = FIGURE_X, cy = TOP + 12;
        if (local < FLIGHT_START) {
            sphere(cx, cy, ease((local - GATHER_START) / GATHER_TIME) * 1.2f, fade);
            return;
        }
        float u = ease((local - FLIGHT_START) / FLIGHT_TIME);
        // Curved path, with a comet tail made of the positions it just had.
        for (int i = 6; i >= 0; i--) {
            float q = Math.max(0, u - i * .035f), m = 1 - q;
            float x = m * m * cx + 2 * m * q * 150 + q * q * START_X, y = m * m * cy + 2 * m * q * 30 + q * q * START_Y;
            sphere(x, y, 1.2f * (1 - i * .13f), fade * (1 - i * .14f));
        }
    }

    /** The point of light: a white core inside two halos. */
    private void sphere(float x, float y, float size, float alpha) {
        disc(x, y, 18 * size, withAlpha(.2f * alpha, CYAN));
        disc(x, y, 10 * size, withAlpha(.6f * alpha, ICE));
        disc(x, y, 4.5f * size, withAlpha(alpha, WHITE));
    }

    private void backdrop() {
        box(0, 0, 640, HORIZON, linear(0, 0, 0, HORIZON, 0xFF02030F, 0xFF081A52, 0xFF3A0F5C));
        disc(320, HORIZON, 78, linear(0, HORIZON - 78, 0, HORIZON, YEL, PINK, 0xFF7A1FA2));
        box(0, HORIZON, 640, 400 - HORIZON, NIGHT);
        box(0, HORIZON - 4, 640, 8, withAlpha(.5f, PINK));
        seg(0, HORIZON, 640, HORIZON, ICE, 2);
    }

    /** Perspective floor; {@code phase} moves the cross lines towards the viewer. */
    private void grid(float phase, float fade) {
        for (int i = -10; i <= 10; i++) {
            seg(320, HORIZON, 320 + i * 120, 400, withAlpha(.55f * fade, CYAN), 1.6f);
        }
        float shift = phase % 1;
        for (int k = 0; k < 14; k++) {
            float z = (k + shift) / 14, y = HORIZON + (400 - HORIZON) * z * z;
            seg(0, y, 640, y, withAlpha((.15f + .5f * z) * fade, CYAN), 1 + z * 1.6f);
        }
    }

    // ---- hologram figure ------------------------------------------------------------------

    private void figure(float local, float scan, float erase, float fade) {
        float from = FEET + 2 - (FEET - TOP + 4) * scan;    // rows below this line are lit
        float to = TOP - 4 + (FEET - TOP + 4) * erase;      // rows above this line are gone
        platform(local, scan * (1 - erase));
        if (scan <= 0 || erase >= 1) {
            return;
        }
        g.save();
        g.clipRect(0, Math.max(from, to), 640, 400);
        shape(armLeft, local, fade);
        shape(body, local, fade);
        shape(armRight, local, fade);
        suit(local, fade);
        g.restore();
        if (scan < 1 || erase > 0) {
            float line = scan < 1 ? from : to;
            seg(FIGURE_X - 110, line, FIGURE_X + 110, line, withAlpha(.35f, ICE), 9);
            seg(FIGURE_X - 110, line, FIGURE_X + 110, line, WHITE, 2.5f);
        }
    }

    /** One part of the body: glassy fill, scan lines clipped to it and a glowing outline. */
    private void shape(Path part, float local, float fade) {
        g.drawPath(part, fill(linear(0, TOP, 0, FEET, withAlpha(.5f * fade, CYAN), withAlpha(.22f * fade, BLUE))));
        g.save();
        g.clipPath(part);
        for (float y = TOP; y < FEET + 2; y += 4) {
            float shimmer = .5f + .5f * sin(y * .35f - local * 9);
            seg(FIGURE_X - 70, y, FIGURE_X + 70, y, withAlpha((.18f + .3f * shimmer) * fade, ICE), 1.2f);
        }
        g.restore();
        g.drawPath(part, stroke(base(withAlpha(.3f * fade, CYAN)), 7));
        g.drawPath(part, stroke(base(withAlpha(fade, ICE)), 2));
    }

    /** The electronic suit: panels, neon seams, belt, pads and a visor. The head stays smooth, like a helmet. */
    private void suit(float local, float fade) {
        g.drawPath(body, fill(linear(0, TOP, 0, FEET, withAlpha(.3f * fade, 0xFF2A0F6E), withAlpha(.35f * fade, 0xFF0B1F7A))));
        g.drawPath(armLeft, base(withAlpha(.3f * fade, 0xFF2A0F6E)));
        g.drawPath(armRight, base(withAlpha(.3f * fade, 0xFF2A0F6E)));
        g.save();
        g.translate(FIGURE_X, 0);
        poly(withAlpha(.22f * fade, PINK), YOKE);
        poly(withAlpha(.3f * fade, PINK), BELT);
        poly(withAlpha(.65f * fade, NIGHT), VISOR);                    // the visor
        outline(withAlpha(fade, CYAN), 1.4f, VISOR);
        seg(-7, 109.5f, 5, 109.5f, withAlpha(.8f * fade, WHITE), 1.4f);
        int seam = withAlpha(.75f * fade, ICE);
        for (float[] l : SUIT_CENTER) {
            line(seam, 1.4f, l);
        }
        for (float[] l : SUIT_SIDE_BOTH) {
            line(seam, 1.2f, l);
        }
        int neon = withAlpha(fade, PINK);
        for (float[] l : SUIT_NEON_BOTH) {
            line(withAlpha(.3f * fade, PINK), 5, l);
            line(neon, 1.7f, l);
        }
        float pulse = .6f + .4f * sin(local * 5);
        outline(withAlpha(pulse * fade, PINK), 2, 0, 150, 4.5f, 154.5f, 0, 159, -4.5f, 154.5f);      // chest core
        outline(withAlpha(pulse * fade, CYAN), 1.5f, 0, 199.5f, 4, 203, 0, 206.5f, -4, 203);           // belt buckle
        // Light running down the seams of the legs.
        float run = (local * .45f) % 1;
        pulseAlong(SUIT_NEON_BOTH[0], run, fade);
        pulseAlong(SUIT_NEON_BOTH[SUIT_NEON.length], run, fade);
        g.restore();
    }

    /** A bright dot at the fraction {@code p} of the length of the line. */
    private void pulseAlong(float[] pts, float p, float fade) {
        float reach = p * length(pts);
        for (int i = 2; i < pts.length; i += 2) {
            float dx = pts[i] - pts[i - 2], dy = pts[i + 1] - pts[i - 1];
            float len = (float) Math.sqrt(dx * dx + dy * dy);
            if (reach <= len || i == pts.length - 2) {
                float f = len == 0 ? 0 : Math.min(1, reach / len);
                float x = pts[i - 2] + dx * f, y = pts[i - 1] + dy * f;
                disc(x, y, 5, withAlpha(.35f * fade, CYAN));
                disc(x, y, 2, withAlpha(fade, WHITE));
                return;
            }
            reach -= len;
        }
    }

    /** Emitter under the feet: two turning rings. */
    private void platform(float local, float strength) {
        if (strength <= 0) {
            return;
        }
        ellipseArc(FIGURE_X, FEET + 8, 78, 15, 0, local * 2, local * 2 + 4.6f, withAlpha(strength, ICE), 3);
        ellipseArc(FIGURE_X, FEET + 8, 58, 11, 0, -local * 3, -local * 3 + 3.8f, withAlpha(strength, PINK), 3);
    }

    // ---- car ------------------------------------------------------------------------------

    private void car(float local, float launch, float fade) {
        float trace = ease((local - TRACE_START) / TRACE_TIME);
        float detail = ease((local - detailStart) / DETAIL_TIME);
        float speed = launch * launch;
        float x = 320 + 1000 * speed;
        // Big while it is drawn, so that the details can be seen; smaller when it drives away.
        float scale = carScale(launch);
        float lift = sin(local * 6) * (1 - launch) * 2;
        farDx = 16 * sin(local * .8f);
        g.save();
        g.translate(x, CAR_Y + lift);
        g.scale(scale, scale);
        depth(local, trace, detail, fade);
        glassBody(detail, fade);
        headX = CAR[CAR.length - 2];
        headY = CAR[CAR.length - 1];
        trace(trace, fade, 0, 0, 1, 1);
        parts(local, fade);
        if (detail > 0) {
            details(local, launch, speed, detail, fade);
        }
        if (detail < 1) {                                               // the sphere that draws the car
            sphere(headX, headY, .8f, fade * (1 - detail));
        }
        g.restore();
    }

    private static float carScale(float launch) {
        return 1.8f - .35f * ease(launch * 3);
    }

    /** Glass body with the mesh of a wireframe model. */
    private void glassBody(float detail, float fade) {
        if (detail <= 0) {
            return;
        }
        g.drawPath(carShape, fill(linear(0, -71, 0, 0, withAlpha(.45f * fade * detail, CYAN),
                withAlpha(.12f * fade * detail, BLUE))));
        g.save();
        g.clipPath(carShape);
        for (float cx = -130; cx < 136; cx += 9) {
            seg(cx, -72, cx, -12, withAlpha(.14f * fade * detail, ICE), 1);
        }
        for (float y = -66; y < -12; y += 6) {
            seg(-136, y, 138, y, withAlpha(.12f * fade * detail, ICE), 1);
        }
        g.restore();
    }

    private void details(float local, float launch, float speed, float detail, float fade) {
        float a = fade * detail;
        // Wheel wells are dark, so that the wheels stand out.
        g.drawPath(frontArch, base(withAlpha(.9f * a, NIGHT)));
        g.drawPath(rearArch, base(withAlpha(.9f * a, NIGHT)));
        poly(withAlpha(.4f * a, ICE), WINDOW);
        outline(withAlpha(a, ICE), 1.5f, WINDOW);
        seg(-24, -68.5f, -22, -50, withAlpha(a, ICE), 1.5f);              // pillar between the windows
        seg(-6, -52, 14, -63, withAlpha(.5f * a, WHITE), 3);              // reflections on the glass
        seg(-58, -55, -40, -66, withAlpha(.4f * a, WHITE), 2.4f);
        line(withAlpha(.8f * a, ICE), 1.3f, DOOR);
        seg(-34, -41, -20, -41, withAlpha(a, ICE), 2.2f);                 // door handle
        poly(withAlpha(.9f * a, ICE), MIRROR);
        line(withAlpha(.7f * a, ICE), 1.3f, CREASE);                      // hood line
        line(withAlpha(.9f * a, ICE), 1.6f, DUCKTAIL);
        line(withAlpha(a, PINK), 2.4f, SPLITTER);
        seg(-50, -17, 50, -17, withAlpha(a, PINK), 2.6f);                 // neon under the doors
        poly(withAlpha(a, WHITE), HEADLIGHT);
        disc(128, -33, 8, withAlpha(.25f * a, WHITE));
        for (int i = 0; i < 3; i++) {                                     // air intake
            seg(124, -24 + i * 3.2f, 135, -24 + i * 3.2f, withAlpha(.9f * a, ICE), 1.4f);
        }
        seg(-133.5f, -43, -133.5f, -30, withAlpha(a, RED), 4);            // tail lights
        seg(-131, -44, -131, -31, withAlpha(.35f * a, RED), 9);
        poly(withAlpha(.2f * a, ICE), 137, -34, 380, -64, 380, 6, 137, -26);   // beam of the headlights
        disc(-130, -16, 3.2f, withAlpha(a, ICE));                          // exhaust
        float spin = local * (4 + 30 * speed);
        wheel(-WHEEL_X, spin, a);
        wheel(WHEEL_X, spin, a);
    }

    /**
     * Draws the car outline up to the fraction {@code u} of its length. The far side is the same
     * outline a little smaller (it is farther away) and moved up and aside, which keeps it
     * proportional to the near side. The near side ({@code weight} 1) has a bright head of light.
     */
    private void trace(float u, float fade, float dx, float dy, float k, float weight) {
        float reach = u * along[along.length - 1];
        for (int i = 0; i < along.length - 1 && along[i] < reach; i++) {
            float f = Math.min(1, (reach - along[i]) / (along[i + 1] - along[i]));
            float xa = CAR[i * 2], ya = CAR[i * 2 + 1];
            float xb = xa + (CAR[i * 2 + 2] - xa) * f, yb = ya + (CAR[i * 2 + 3] - ya) * f;
            float x0 = far(xa, k, dx), y0 = farY(ya, k, dy), x1 = far(xb, k, dx), y1 = farY(yb, k, dy);
            seg(x0, y0, x1, y1, withAlpha(.3f * fade * weight, CYAN), 5);
            seg(x0, y0, x1, y1, withAlpha(fade * weight, ICE), 1.6f);
            if (f < 1 && u < 1) {
                if (weight == 1) {
                    headX = x1;
                    headY = y1;
                } else {
                    disc(x1, y1, 5, withAlpha(.5f, ICE));              // smaller light on the far side
                }
            }
        }
    }

    /**
     * Fills the space between the near and far outlines along the nose, hood, roof and tail with
     * a faint surface and cross lines, so the car does not look hollow between its edges.
     */
    private void surfaces(float reach, int first, float fade, float dx, float dy, float k) {
        for (int i = first - 1; i < along.length - 1 && along[i] < reach; i++) {
            float f = Math.min(1, (reach - along[i]) / (along[i + 1] - along[i]));
            float xa = CAR[i * 2], ya = CAR[i * 2 + 1];
            float xb = xa + (CAR[i * 2 + 2] - xa) * f, yb = ya + (CAR[i * 2 + 3] - ya) * f;
            quad[0] = xa;
            quad[1] = ya;
            quad[2] = xb;
            quad[3] = yb;
            quad[4] = far(xb, k, dx);
            quad[5] = farY(yb, k, dy);
            quad[6] = far(xa, k, dx);
            quad[7] = farY(ya, k, dy);
            poly(withAlpha(.1f * fade, ICE), quad);
            for (int c = 1; c <= 3; c++) {                       // cross lines over the surface
                float t = c / 4f, x = xa + (xb - xa) * t, y = ya + (yb - ya) * t;
                seg(x, y, far(x, k, dx), farY(y, k, dy), withAlpha(.2f * fade, ICE), 1);
            }
        }
    }

    /** X of a point of part {@code i}; the parts of the far side are shrunk and moved like the far outline. */
    private float partX(int i, float x) {
        return i < NEAR_PARTS ? x : far(x, FAR_SCALE, farDx);
    }

    private float partY(int i, float y) {
        return i < NEAR_PARTS ? y : farY(y, FAR_SCALE, -11);
    }

    /** Draws the pieces the sphere has already traced and moves the sphere along the one in progress. */
    private void parts(float local, float fade) {
        float prevX = CAR[CAR.length - 2], prevY = CAR[CAR.length - 1];
        for (int i = 0; i < PARTS.length; i++) {
            float[] pts = PARTS[i];
            if (local < partStart[i] - HOP) {
                return;
            }
            if (local < partStart[i]) {                                   // hop to where the next piece starts
                float h = (local - (partStart[i] - HOP)) / HOP;
                headX = prevX + (partX(i, pts[0]) - prevX) * h;
                headY = prevY + (partY(i, pts[1]) - prevY) * h;
                return;
            }
            float p = clamp((local - partStart[i]) / partTime[i]);
            drawPart(i, p, fade);
            prevX = partX(i, pts[pts.length - 2]);
            prevY = partY(i, pts[pts.length - 1]);
            if (p < 1) {
                return;
            }
            headX = prevX;
            headY = prevY;
        }
    }

    /** Draws a polyline up to the fraction {@code p} of its length; the sphere is left at its end. */
    private void drawPart(int index, float p, float fade) {
        float[] pts = PARTS[index];
        float reach = p * length(pts), done = 0;
        float a = index < NEAR_PARTS ? fade : fade * FAR_PART_ALPHA;
        for (int i = 2; i < pts.length && done < reach; i += 2) {
            float dx = pts[i] - pts[i - 2], dy = pts[i + 1] - pts[i - 1];
            float len = (float) Math.sqrt(dx * dx + dy * dy), f = len == 0 ? 1 : Math.min(1, (reach - done) / len);
            float x0 = pts[i - 2], y0 = pts[i - 1], x1 = x0 + dx * f, y1 = y0 + dy * f;
            float ax = partX(index, x0), ay = partY(index, y0), bx = partX(index, x1), by = partY(index, y1);
            seg(ax, ay, bx, by, withAlpha(.3f * a, partColor(index)), partWidth(index) + 3);
            seg(ax, ay, bx, by, withAlpha(a, partColor(index)), partWidth(index));
            headX = bx;
            headY = by;
            done += len;
        }
    }

    private static float far(float x, float k, float dx) {
        return x * k + dx;
    }

    private static float farY(float y, float k, float dy) {
        return (y + FAR_PIVOT) * k - FAR_PIVOT + dy;
    }

    private void wheel(float x, float angle, float a) {
        ring(x, WHEEL_Y, WHEEL_R, withAlpha(.3f * a, CYAN), 5);
        ring(x, WHEEL_Y, WHEEL_R, withAlpha(a, ICE), 1.8f);
        for (int i = 0; i < TREAD_MARKS; i++) {                            // tread of the tire
            float q = angle + i * 2 * PI / TREAD_MARKS;
            seg(x + cos(q) * 16.5f, WHEEL_Y + sin(q) * 16.5f, x + cos(q) * WHEEL_R, WHEEL_Y + sin(q) * WHEEL_R,
                    withAlpha(.8f * a, ICE), 1.2f);
        }
        ring(x, WHEEL_Y, 13, withAlpha(a, PINK), 1.4f);                    // rim
        ring(x, WHEEL_Y, 9, withAlpha(.5f * a, CYAN), 1);                  // brake disc
        for (int i = 0; i < 5; i++) {
            float q = angle + i * 2 * PI / 5;
            seg(x + cos(q) * 4, WHEEL_Y + sin(q) * 4, x + cos(q) * 13, WHEEL_Y + sin(q) * 13, withAlpha(.9f * a, CYAN), 1.8f);
        }
        ring(x, WHEEL_Y, 15.5f, withAlpha(.35f * a, ICE), 1);                // sidewall
        for (int i = 0; i < 5; i++) {                                       // lug nuts
            float q = -angle + i * 2 * PI / 5;
            disc(x + cos(q) * 5.2f, WHEEL_Y + sin(q) * 5.2f, 1, withAlpha(a, WHITE));
        }
        arc(x, WHEEL_Y, 10.5f, withAlpha(a, RED), 2.2f, -.5f, .9f);        // brake caliper
        disc(x, WHEEL_Y, 3.5f, withAlpha(a, WHITE));
    }

    /**
     * The far side of the car, drawn up and aside from the near side and joined to it, which gives
     * the car some depth. It is traced by a second point of light while the car is being drawn.
     * The offset sways with time, like a camera moving slowly around the car.
     */
    private void depth(float local, float trace, float detail, float fade) {
        if (trace <= 0) {
            return;
        }
        float dx = farDx, dy = -11, k = FAR_SCALE;
        float reach = trace * along[along.length - 1];
        int rest = 1 + 2 * (ARCH_STEPS + 1);
        for (int i = 0; i < CAR.length / 2; i++) {
            boolean corner = i == 0 || i >= rest;
            boolean archTop = i == 1 + ARCH_STEPS / 2 || i == 1 + ARCH_STEPS + 1 + ARCH_STEPS / 2;
            if ((corner || archTop) && along[i] <= reach) {
                seg(CAR[i * 2], CAR[i * 2 + 1], far(CAR[i * 2], k, dx), farY(CAR[i * 2 + 1], k, dy),
                        withAlpha(.25f * fade, ICE), 1);
            }
        }
        surfaces(reach, rest, fade, dx, dy, k);
        trace(trace, fade, dx, dy, k, .6f);
        if (detail > 0) {
            float a = fade * detail;
            g.save();
            g.translate(dx, dy - FAR_PIVOT * k + FAR_PIVOT);
            g.scale(k, k);
            outline(withAlpha(.35f * a, ICE), 1.2f, WINDOW);
            ring(-WHEEL_X, WHEEL_Y, WHEEL_R, withAlpha(.45f * a, CYAN), 1.6f);
            ring(WHEEL_X, WHEEL_Y, WHEEL_R, withAlpha(.45f * a, CYAN), 1.6f);
            ring(-WHEEL_X, WHEEL_Y, 13, withAlpha(.45f * a, PINK), 1.2f);                 // rims
            ring(WHEEL_X, WHEEL_Y, 13, withAlpha(.45f * a, PINK), 1.2f);
            outline(withAlpha(.3f * a, ICE), 1.1f, DOOR);
            poly(withAlpha(.35f * a, WHITE), HEADLIGHT);
            seg(-133.5f, -43, -133.5f, -30, withAlpha(.5f * a, RED), 3);                  // tail light
            line(withAlpha(.5f * a, PINK), 1.6f, SPLITTER);
            g.restore();
            for (int w = -1; w <= 1; w += 2) {                                          // axles to the near wheels
                float wx = w * WHEEL_X;
                seg(wx, WHEEL_Y, far(wx, k, dx), farY(WHEEL_Y, k, dy), withAlpha(.3f * a, CYAN), 1.2f);
            }
        }
    }

    private static float clamp(float x) {
        return Math.max(0, Math.min(1, x));
    }

    private static float ease(float x) {
        float c = clamp(x);
        return c * c * (3 - 2 * c);
    }
}
