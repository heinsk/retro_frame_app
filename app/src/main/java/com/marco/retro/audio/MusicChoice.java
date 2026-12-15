package com.marco.retro.audio;

import java.util.Random;

/** What the user wants to hear: nothing, a random tune or one tune by its position. */
public final class MusicChoice {
    public static final int OFF = -1;
    public static final int RANDOM = -2;

    private MusicChoice() {
    }

    public static int tuneCount() {
        return Tune.ALL.length;
    }

    /**
     * @param previous tune that was playing, or {@link #OFF}
     * @return the tune to play now, or {@link #OFF}; a random one is never the previous one
     */
    public static int tuneFor(int choice, int previous, Random random) {
        if (choice != RANDOM) {
            return choice >= 0 && choice < tuneCount() ? choice : OFF;
        }
        if (previous < 0) {
            return random.nextInt(tuneCount());
        }
        return (previous + 1 + random.nextInt(tuneCount() - 1)) % tuneCount();
    }
}
