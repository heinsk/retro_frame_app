package com.marco.retro.audio;

import java.util.Random;

/**
 * What the user wants to hear: nothing, the melody of each animation, a random
 * tune or one tune by its position. Tunes are numbered with the ones that can be
 * chosen first, followed by the ones of the animations.
 */
public final class MusicChoice {
    public static final int OFF = -1;
    public static final int RANDOM = -2;
    public static final int BY_ANIMATION = -3;

    private MusicChoice() {
    }

    static Score tune(int number) {
        return number < Tune.ALL.length ? Tune.ALL[number] : SceneTunes.ALL[number - Tune.ALL.length];
    }

    /**
     * @param animation name of the animation on screen, such as {@code "matrix"}
     * @param previous tune that was playing, or {@link #OFF}
     * @return the tune to play now, or {@link #OFF}; a random one is never the previous one
     */
    public static int tuneFor(int choice, String animation, int previous, Random random) {
        int count = Tune.ALL.length;
        if (choice == BY_ANIMATION) {
            for (int i = 0; i < SceneTunes.NAMES.length; i++) {
                if (SceneTunes.NAMES[i].equals(animation)) {
                    return count + i;
                }
            }
            return OFF;
        }
        if (choice != RANDOM) {
            return choice >= 0 && choice < count ? choice : OFF;
        }
        if (previous < 0 || previous >= count) {
            return random.nextInt(count);
        }
        return (previous + 1 + random.nextInt(count - 1)) % count;
    }
}
