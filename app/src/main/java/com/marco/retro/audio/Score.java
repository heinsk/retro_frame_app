package com.marco.retro.audio;

/** Music that can be turned into a loop of samples. */
interface Score {
    /** @return one seamless loop of 16 bit mono samples at {@link ChipSynth#SAMPLE_RATE}. */
    short[] render();
}
