package com.marco.retro.audio;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import java.util.Random;
import org.junit.Test;

public class MusicChoiceTest {
    @Test
    public void randomNeverRepeatsThePreviousTune() {
        Random random = new Random(1);
        int tune = MusicChoice.OFF;
        for (int i = 0; i < 100; i++) {
            int next = MusicChoice.tuneFor(MusicChoice.RANDOM, tune, random);
            assertNotEquals(tune, next);
            tune = next;
        }
    }

    @Test
    public void keepsTheChosenTuneOrSilence() {
        assertEquals(1, MusicChoice.tuneFor(1, 0, new Random()));
        assertEquals(MusicChoice.OFF, MusicChoice.tuneFor(MusicChoice.OFF, 0, new Random()));
    }
}
