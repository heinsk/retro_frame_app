package com.marco.retro.scene;

import android.graphics.Bitmap;

/**
 * Pixel art of {@link BrawlerScene}; all designs are original. Each letter is one
 * pixel of the {@link #LETTERS} palette and a dot is transparent. The bitmaps
 * are tiny, built once and reused.
 */
final class BrawlerSprites {
    private static final String LETTERS = "kcsptbnyowvudarq";
    private static final int[] PALETTE = {
            0xFF0B0414, 0xFF2DE2E6, 0xFFFFC69A, 0xFFFF3FA4, 0xFFD98A63, 0xFF3553B8, 0xFF1D2F70, 0xFFFFD23C,
            0xFFC48A12, 0xFFFFFFFF, 0xFFB388FF, 0xFF6B47B5, 0xFF138F96, 0xFF52607A, 0xFFFF4D4D, 0xFFA8196A};

    private static final String[] GUARD_BODY = {
            ".....kkkkkk.....",
            "....knnnnnnk....",
            "...knnnyynnnk...",
            "...knnnyynnnk...",
            "..kkkkkkkkkkkk..",
            "....kssssssk....",
            "....ksksssks....",
            "....kssssssk....",
            "....ktkkkktk....",
            ".....kttttk.....",
            "..kkbbbccbbbkk..",
            ".kbbkbyybbbkbbk.",
            ".kbbkbyybbbksssk",
            ".ksskbbbbbbk.kk.",
            ".kskkkkyykkk....",
            "....knnnnnnk....",
    };
    private static final String[] GUARD_STRIDE = {
            "....knnknnk.....",
            "...knnk..knnk...",
            "..knnk....knnk..",
            "..kaak.....kaak.",
            ".kaaak.....kaaak"};
    private static final String[] GUARD_PASSING = {
            ".....knnnnk.....",
            ".....knnnnk.....",
            ".....knnknk.....",
            ".....kaakak.....",
            ".....kaaakaak..."};
    /** Crystal golem; 'b' is replaced by its main color and 'd' by its shade. */
    private static final String[] GOLEM_BODY = {
            ".......kk.......",
            "......kwbk......",
            ".....kbbbbk.....",
            "....kkbbbbkk....",
            "..kkbbkddkbbkk..",
            ".kbbbdwddwdbbbk.",
            "kbbkdddddddkbbbk",
            "kbdkbdddddbkkdbk",
            "kbbk.kbbbbk.kbbk",
            "kddk.kddddk.kddk",
            "kwwk.kbbbbk.kwwk",
            ".kk..kddddk..kk.",
    };
    private static final String[] GOLEM_STRIDE = {
            "....kbbk.kbbk...",
            "...kbbk...kbbk..",
            "..kddk.....kddk.",
            "..kwwwk....kwwwk"};
    private static final String[] GOLEM_PASSING = {
            ".....kbbkbbk....",
            ".....kbbkbbk....",
            ".....kddkddk....",
            ".....kwwwkwwk..."};
    private static final char[][] GOLEM_COLORS = {{'p', 'q'}, {'y', 'o'}, {'v', 'u'}};

    private static Bitmap[] guard;
    private static Bitmap[][] golems;

    private BrawlerSprites() {
    }

    /** @return the two walking frames of the guard. */
    static Bitmap[] guard() {
        if (guard == null) {
            guard = new Bitmap[] {build(GUARD_BODY, GUARD_STRIDE, 'b', 'd'), build(GUARD_BODY, GUARD_PASSING, 'b', 'd')};
        }
        return guard;
    }

    /** @return two walking frames for each golem color. */
    static Bitmap[][] golems() {
        if (golems == null) {
            golems = new Bitmap[GOLEM_COLORS.length][];
            for (int i = 0; i < GOLEM_COLORS.length; i++) {
                char main = GOLEM_COLORS[i][0], shade = GOLEM_COLORS[i][1];
                golems[i] = new Bitmap[] {
                        build(GOLEM_BODY, GOLEM_STRIDE, main, shade),
                        build(GOLEM_BODY, GOLEM_PASSING, main, shade)};
            }
        }
        return golems;
    }

    private static Bitmap build(String[] body, String[] legs, char main, char shade) {
        boolean tinted = body == GOLEM_BODY;
        int width = body[0].length();
        int height = body.length + legs.length;
        int[] pixels = new int[width * height];
        for (int y = 0; y < height; y++) {
            String row = y < body.length ? body[y] : legs[y - body.length];
            for (int x = 0; x < width; x++) {
                char letter = row.charAt(x);
                if (tinted && letter == 'b') {
                    letter = main;
                } else if (tinted && letter == 'd') {
                    letter = shade;
                }
                int color = LETTERS.indexOf(letter);
                pixels[y * width + x] = color < 0 ? 0 : PALETTE[color];
            }
        }
        return Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888);
    }
}
