package com.marco.retro.scene;

import com.marco.retro.R;
import android.graphics.Bitmap;
import android.graphics.Canvas;

/** Fighter formation and carrier above a planet. */
final class SpaceFlightScene extends CanvasScene {
    private final String escort = string(R.string.space_escort);
    /** Background painted once and reused, to avoid reallocating it. */
    private static Bitmap nebula;
    private float[][] dust, rocks;
    private void buildSpace() {
        nebula = Bitmap.createBitmap(640, 400, Bitmap.Config.ARGB_8888);
        Canvas keep = g;
        g = new Canvas(nebula);
        box(0, 0, 640, 400, 0xFF01030A);
        int[] cols = ints(0xFF285ADC, 0xFF00AABE, 0xFF6E32C8, 0xFFDC508C);
        for (int i = 0; i < 140; i++) {
            float x = random() * 640, y = 120 + sin(x / 130) * 70 + (random() - .5f) * 150 - x * .08f, rad = 20 + random() * 75;
            int c = cols[rnd.nextInt(4)];
            disc(x, y, rad, radial(x, y, 0, rad, withAlpha(.09f, c), withAlpha(0, c)));
        }
        for (int i = 0; i < 900; i++) {
            float s = random() < .97f ? 1 : 2;
            box(random() * 640, random() * 400, s, s, withAlpha(.15f + random() * .6f, 0xFFDCEBFF));
        }
        g = keep;
    }

    private void buildParticles() {
        dust = new float[70][];
        for (int i = 0; i < 70; i++) dust[i] = floats(random() * 640, random() * 400, .3f + random());
        rocks = new float[0][];
    }
    private void glow(float x, float y, float rad, int c) {
        pushOrigin(x, y);
        disc(0, 0, rad, radial(0, 0, 0, rad, withAlpha(.9f, c), withAlpha(.25f, c), withAlpha(0, c)));
        popOrigin();
    }
    private void fighter(float x, float y, float s, float roll, float t) {
        g.save();
        g.translate(x, y);
        g.rotate(roll * 180 / PI);
        g.scale(s, s);
        additive = true;
        for (int dyy = -9; dyy <= 9; dyy += 18) {
            float len = snap(150 + random() * 25, 5);
            pushOrigin(-48, dyy);
            poly(linear(-len, 0, 0, 0, rgb(0, 0, 90, 255), rgb(.55f, 40, 170, 255)), 0, -4, -len, 0, 0, 4);
            popOrigin();
            glow(-48, dyy, 17, 0xFF5AC8FF);
            disc(-48, dyy, 3.5f, WHITE);
        }
        additive = false;
        float[] up = floats(-34, -8, -52, -44, -30, -42, 22, -8), down = floats(-34, 8, -52, 44, -30, 42, 22, 8);
        poly(linear(0, -44, 0, 0, 0xFF1B2233, 0xFF5D6B86), up);
        outline(0xFF8FB4E8, .8f, up);
        poly(linear(0, 0, 0, 44, 0xFF2B3449, 0xFF080B12), down);
        outline(0xFF3D5378, .8f, down);
        float[] hull = floats(-48, -14, -10, -16, 40, -7, 92, 0, 40, 7, -10, 16, -48, 14, -40, 0);
        poly(linear(0, -16, 0, 16, 0xFFDBE7FA, 0xFF7D8BA8, 0xFF222A3D, 0xFF0B0E17), hull);
        outline(0xFFA9C8F5, .8f, hull);
        poly(linear(10, -9, 45, 2, 0xFFE6FBFF, 0xFF1FA6D8, 0xFF062338), 6, -7, 30, -8, 58, -2, 14, 0);
        seg(-38, 0, 84, 0, rgb(.7f, 10, 15, 30), 1.2f);
        seg(-30, 9, 30, 5, 0xFF38E8FF, 1.6f);
        disc(-50, -43, 2, (int) (t * 2) % 2 > 0 ? 0xFFFF4060 : 0xFF501020);
        g.restore();
    }
    private void carrier(float x, float y, float t) {
        g.save();
        g.translate(x, y);
        float[] hull = floats(-150, -12, -60, -24, 60, -18, 175, 2, 60, 14, -70, 26, -150, 14);
        poly(linear(0, -26, 0, 30, 0xFF59688A, 0xFF232C42, 0xFF070A12), hull);
        outline(0xFF6F8CC0, 1, hull);
        float[] tower = floats(-70, -23, -52, -46, -4, -44, 14, -22);
        poly(0xFF2C3650, tower);
        outline(0xFF6F8CC0, 1, tower);
        seg(-30, -44, -30, -62, 0xFF6F8CC0, 1.5f);
        disc(-30, -63, 2, (int) t % 2 > 0 ? 0xFFFF4455 : 0xFF551122);
        for (int q = 0; q < 2; q++)
            for (int i = 0; i < 34; i++)
                if ((i * 7 + q * 5) % 9 < 5) box(-128 + i * 7, -6 + q * 10, 3, 1.6f, q > 0 ? 0xFF57D9FF : 0xFFCFE8FF);
        additive = true;
        for (int dyy = -6; dyy <= 8; dyy += 14) {
            glow(-154, dyy, 24, 0xFF3C96FF);
            box(-153, dyy - 3, 4, 6, 0xFFDFF6FF);
        }
        additive = false;
        g.restore();
    }
    @Override
    void render(float t) {
        if (nebula == null) buildSpace();
        if (dust == null) buildParticles();
        float dx = sin(t * .23f) * 14, ddy = cos(t * .31f) * 8;
        oval.set(-20 + dx * .5f, -12 + ddy * .5f, 660 + dx * .5f, 413 + ddy * .5f);
        g.drawBitmap(nebula, null, oval, base(WHITE));
        float sx = 528 + dx, sy = 66 + ddy;
        additive = true;
        glow(sx, sy, 120, 0xFF78AAFF);
        glow(sx, sy, 40, 0xFFFFF0DC);
        disc(sx, sy, 9, WHITE);
        pushOrigin(sx, sy);
        line(linear(-190, 0, 190, 0, rgb(0, 80, 160, 255), rgb(.8f, 190, 225, 255), rgb(0, 80, 160, 255)), 2,
                -190, 0, 190, 0);
        popOrigin();
        float[][] flare = {{.45f, 14}, {.75f, 30}, {1.3f, 10}, {1.6f, 44}};
        for (float[] q : flare) disc(sx + (320 - sx) * q[0], sy + (200 - sy) * q[0], q[1], rgb(.07f, 110, 150, 255));
        float px = 250 + dx * 1.5f, py = 840 + ddy, pr = 520;
        pushOrigin(px, py);
        disc(0, 0, pr + 34, radial(0, 0, pr - 6, pr + 34, rgb(.75f, 70, 170, 255), rgb(.2f, 40, 100, 255), 0));
        popOrigin();
        additive = false;
        g.save();
        clipCircle(px, py, pr);
        box(0, 300, 640, 100, linear(0, 320, 0, 400, 0xFF2A6AA8, 0xFF0A1F45, 0xFF02060F));
        for (int i = 0; i < 26; i++) {
            float x = ((i * 83 - t * 7) % 840 + 840) % 840 - 100, y = 335 + (i * 37) % 70;
            ellipseFill(x, y, 30 + (i % 5) * 16, 4 + (i % 4) * 3, -.08f,
                    i % 3 > 0 ? rgb(.1f, 200, 230, 255) : rgb(.45f, 10, 30, 60));
        }
        for (int i = 0; i < 60; i++)
            box(((i * 47 - t * 7) % 700 + 700) % 700, 368 + (i * 29) % 32, 1.5f, 1.5f, rgb(.7f, 255, 200, 110));
        g.restore();
        arc(px, py, pr, rgb(.9f, 170, 225, 255), 1.5f, PI, 2 * PI);
        carrier((t * 9 + 330) % 1100 - 220, 135 + sin(t * .4f) * 5 + ddy, t);
        for (float[] d : dust) {
            float x = ((d[0] - t * d[2] * 330) % 760 + 760) % 760 - 60;
            seg(x, d[1], x + d[2] * 26, d[1], rgb(d[2] * .28f, 170, 210, 255), d[2] * .9f);
        }
        float lx = ((t * 42 + 300) % 1000) - 180, ly = 235 + sin(t * .9f) * 14;
        fighter(lx, ly, 1.25f, cos(t * .9f) * .05f, t);
        fighter(lx - 150, 190 + sin(t * .9f + 1) * 12, .65f, cos(t * .9f + 1) * .05f, t);
        fighter(lx - 185, 295 + sin(t * .9f + 2) * 12, .65f, cos(t * .9f + 2) * .05f, t);
        int hud = withAlpha(.8f, 0xFF38E8FF);
        for (int i = -1; i <= 1; i += 2)
            for (int j = -1; j <= 1; j += 2)
                line(hud, 1.2f, lx + i * 130, ly + j * 44, lx + i * 130, ly + j * 60, lx + i * 112, ly + j * 60);
        text(escort, lx - 130, ly - 66, withAlpha(.8f, 0xFF8FF4FF), 11);
    }
}
