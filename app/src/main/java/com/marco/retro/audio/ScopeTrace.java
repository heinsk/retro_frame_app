package com.marco.retro.audio;

/**
 * Small picture of a loop for the oscilloscope: a short waveform and its loudness
 * thirty times per second. It takes far less memory than the loop itself.
 */
public final class ScopeTrace {
    public static final int POINTS = 128;
    private static final int PER_SECOND = 30;
    /** Samples between two points of a waveform. */
    private static final int SKIP = 4;

    private final int slot = ChipSynth.SAMPLE_RATE / PER_SECOND;
    private final byte[] waves;
    private final float[] levels;

    ScopeTrace(short[] loop) {
        int slots = loop.length / slot;
        waves = new byte[slots * POINTS];
        levels = new float[slots];
        for (int s = 0; s < slots; s++) {
            int start = s * slot;
            // Starting on a rising edge keeps the wave steady on screen.
            for (int i = 0; i < slot; i++) {
                if (loop[(start + i) % loop.length] < 0 && loop[(start + i + 1) % loop.length] >= 0) {
                    start += i;
                    break;
                }
            }
            for (int p = 0; p < POINTS; p++) {
                waves[s * POINTS + p] = (byte) (loop[(start + p * SKIP) % loop.length] >> 8);
            }
            float sum = 0;
            for (int i = 0; i < slot; i++) {
                sum += Math.abs(loop[s * slot + i]);
            }
            levels[s] = sum / slot / Short.MAX_VALUE;
        }
    }

    /**
     * @param position sample being played
     * @param wave receives {@link #POINTS} values between -1 and 1
     * @return loudness at that moment, between 0 and 1
     */
    public float read(int position, float[] wave) {
        int s = Math.min(levels.length - 1, position / slot);
        for (int p = 0; p < POINTS; p++) {
            wave[p] = waves[s * POINTS + p] / 127f;
        }
        return levels[s];
    }

    int bytes() {
        return waves.length + levels.length * 4;
    }
}
