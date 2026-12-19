package com.marco.retro.scene;

import com.marco.retro.R;
/**
 * First-person walk through a neon maze whose walls show oscilloscope traces.
 * Walls are drawn as vertical strips, one ray each.
 */
final class MazeScene extends CanvasScene {
    private final String title = string(R.string.maze_title);
    private static final String[] MAP = {
            "###########", "#.........#", "#.###.###.#", "#.#.....#.#", "#.#.###.#.#", "#...#.....#",
            "###.#.#.###", "#.....#...#", "#.###.###.#", "#...#.....#", "###########"};
    /** East, south, west, north. */
    private static final int[] DX = {1, 0, -1, 0};
    private static final int[] DY = {0, 1, 0, -1};
    private static final int[] PREFERENCE = {1, 0, 3, 2};
    /** Rays per frame: narrow strips (2 design pixels) keep the walls from looking blocky. */
    private static final int STRIPS = 320;
    private static final float STRIP = 640f / STRIPS;
    /** Distance to the view plane, in strips; 138 for 160 strips keeps the field of view. */
    private static final float FOCAL = 138f * STRIPS / 160;
    private static final float STEP_SECONDS = .75f;
    private static final float TURN_SECONDS = .55f;
    private static final int PHOSPHOR = 0xFF39FF88;

    /** Angle of each ray from the view direction. */
    private final float[] rayAngle = new float[STRIPS];
    private int cellX = 1, cellY = 1, heading, newHeading;
    private boolean turning;
    private float progress;
    private float last = -1;

    MazeScene() {
        for (int i = 0; i < STRIPS; i++) {
            rayAngle[i] = (float) Math.atan((i - (STRIPS - 1) / 2f) / FOCAL);
        }
    }

    private static boolean open(int x, int y) {
        return MAP[y].charAt(x) == '.';
    }

    /** Follows the right wall, sometimes taking another opening so the route varies. */
    private void choose() {
        int first = -1, second = -1;
        for (int k : PREFERENCE) {
            int way = (heading + k) % 4;
            if (open(cellX + DX[way], cellY + DY[way])) {
                if (first < 0) {
                    first = way;
                } else if (second < 0) {
                    second = way;
                }
            }
        }
        newHeading = second >= 0 && random() < .35f ? second : first;
        turning = newHeading != heading;
    }

    private void walk(float dt) {
        progress += dt / (turning ? TURN_SECONDS : STEP_SECONDS);
        if (progress < 1) {
            return;
        }
        progress = 0;
        if (turning) {
            heading = newHeading;
            turning = false;
        } else {
            cellX += DX[heading];
            cellY += DY[heading];
            choose();
        }
    }

    @Override
    void render(float t) {
        float dt = last < 0 || t < last ? .04f : Math.min(.1f, t - last);
        last = t;
        walk(dt);
        float x = cellX + .5f, y = cellY + .5f, angle = heading * PI / 2;
        if (turning) {
            int quarter = (newHeading - heading + 4) % 4;
            angle += (quarter == 3 ? -1 : quarter) * PI / 2 * progress * progress * (3 - 2 * progress);
        } else {
            x += DX[heading] * progress;
            y += DY[heading] * progress;
        }
        box(0, 0, 640, 200, 0xFF12052B);
        box(0, 200, 640, 200, 0xFF05010F);
        for (int i = 1; i < 9; i++) {
            float floor = 200 + 150f / i;
            seg(0, floor, 640, floor, withAlpha(.25f, CYAN), 1);
        }
        walls(t, x, y, angle);
        map(x, y);
        text(title, 16, 44, CYAN, 16);
    }

    private void walls(float t, float x, float y, float angle) {
        int previousFace = -1;
        float previousHeight = 0, previousGreen = 0, previousPink = 0;
        for (int i = 0; i < STRIPS; i++) {
            float a = angle + rayAngle[i], rx = cos(a), ry = sin(a);
            int mapX = (int) x, mapY = (int) y;
            float deltaX = Math.abs(1 / rx), deltaY = Math.abs(1 / ry);
            float nextX = (rx < 0 ? x - mapX : mapX + 1 - x) * deltaX;
            float nextY = (ry < 0 ? y - mapY : mapY + 1 - y) * deltaY;
            boolean side;
            do {
                side = nextX >= nextY;
                if (side) {
                    nextY += deltaY;
                    mapY += ry < 0 ? -1 : 1;
                } else {
                    nextX += deltaX;
                    mapX += rx < 0 ? -1 : 1;
                }
            } while (open(mapX, mapY));
            float ray = side ? nextY - deltaY : nextX - deltaX;
            float u = side ? x + rx * ray : y + ry * ray;
            float distance = Math.max(.12f, ray * cos(rayAngle[i]));
            float height = Math.min(600, 290 / distance), top = 200 - height / 2;
            float fog = Math.max(.15f, 1 - distance / 7);
            float left = i * STRIP, centre = left + STRIP / 2;
            box(left, top, STRIP, height, side ? rgb(1, (int) (50 * fog), (int) (12 * fog), (int) (85 * fog))
                    : rgb(1, (int) (75 * fog), (int) (18 * fog), (int) (105 * fog)));
            int face = side ? 100 + mapY : mapX;
            boolean edge = previousFace >= 0 && face != previousFace;
            float green = 200 + sin(u * 9 - t * 4) * sin(u * 2.3f + t) * height * .24f;
            float pink = 200 + sin(u * 5 + t * 2.5f) * height * .14f + sin(u * 17 - t * 6) * height * .04f;
            opacity = Math.min(1, fog + .2f);
            box(left, 200, STRIP, 1, withAlpha(.35f, VIO));
            if (i > 0 && !edge) {
                float width = Math.max(1, Math.min(5, height * .012f));
                seg(centre - STRIP, previousPink, centre, pink, withAlpha(.8f, PINK), width);
                seg(centre - STRIP, previousGreen, centre, green, withAlpha(.25f, PHOSPHOR), width * 3);
                seg(centre - STRIP, previousGreen, centre, green, PHOSPHOR, width);
            }
            box(left, top, STRIP, 3, PINK);
            box(left, top + height - 3, STRIP, 3, CYAN);
            if (edge) {
                float tall = Math.max(height, previousHeight);
                box(left, 200 - tall / 2, 2, tall, VIO);
            }
            opacity = 1;
            previousFace = face;
            previousHeight = height;
            previousGreen = green;
            previousPink = pink;
        }
    }

    /** Small plan of the maze with the current position. */
    private void map(float x, float y) {
        box(532, 12, 96, 96, 0x99000000);
        for (int row = 0; row < MAP.length; row++) {
            for (int column = 0; column < MAP[row].length(); column++) {
                if (!open(column, row)) {
                    box(536 + column * 8, 16 + row * 8, 7, 7, 0xFF4B2A7A);
                }
            }
        }
        box(536 + x * 8 - 3, 16 + y * 8 - 3, 6, 6, YEL);
    }
}
