package com.marco.retro.scene;

/** What is being heard right now, for the scenes that draw it. */
public interface SoundSource {
    /**
     * @param wave receives the current waveform, with values between -1 and 1
     * @return the loudness between 0 and 1, or a negative number when it is silent
     */
    float read(float[] wave);

    /**
     * @param bands receives the current spectrum, from low to high notes, between 0 and 1
     * @return false when it is silent
     */
    boolean readBands(float[] bands);
}
