package com.marco.retro.audio;

/**
 * Small picture of a loop for the scenes that draw it: a short waveform, its
 * loudness and its spectrum thirty times per second. It takes far less memory than the loop itself.
 */
public final class SoundTrace {
    public static final int POINTS = 128;
    public static final int BANDS = 24;
    private static final int PER_SECOND = 30;
    /** Samples analyzed for each spectrum; a power of two. */
    private static final int WINDOW = 1024;
    private static final float LOWEST = 50, HIGHEST = 8000;
    /** Decibels between an empty bar and a full one. */
    private static final float RANGE = 34;
    /** Samples between two points of a waveform. */
    private static final int SKIP = 4;

    private final int slot = ChipSynth.SAMPLE_RATE / PER_SECOND;
    private final byte[] waves;
    private final float[] levels;
    private final byte[] spectra;

    SoundTrace(short[] loop) {
        int slots = loop.length / slot;
        waves = new byte[slots * POINTS];
        levels = new float[slots];
        spectra = analyze(loop, slots);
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

    /** @return how strong every band is in every slot, from 0 to 100. */
    private byte[] analyze(short[] loop, int slots) {
        float[] real = new float[WINDOW], imaginary = new float[WINDOW], decibels = new float[slots * BANDS];
        float loudest = -200;
        for (int s = 0; s < slots; s++) {
            for (int i = 0; i < WINDOW; i++) {
                double hann = .5 - .5 * Math.cos(2 * Math.PI * i / WINDOW);
                real[i] = (float) (loop[(s * slot + i) % loop.length] * hann / Short.MAX_VALUE);
                imaginary[i] = 0;
            }
            transform(real, imaginary);
            for (int band = 0; band < BANDS; band++) {
                int from = bin(band), to = Math.max(from + 1, bin(band + 1));
                float power = 1e-9f;
                for (int k = from; k < to; k++) {
                    power = Math.max(power, real[k] * real[k] + imaginary[k] * imaginary[k]);
                }
                // High notes carry less energy, so they are raised to be seen.
                float value = (float) (10 * Math.log10(power)) + band * .7f;
                decibels[s * BANDS + band] = value;
                loudest = Math.max(loudest, value);
            }
        }
        byte[] result = new byte[decibels.length];
        for (int i = 0; i < result.length; i++) {
            result[i] = (byte) (100 * Math.max(0, Math.min(1, (decibels[i] - loudest) / RANGE + 1)));
        }
        return result;
    }

    /** @return first frequency bin of a band; bands widen as the pitch rises. */
    private static int bin(int band) {
        double frequency = LOWEST * Math.pow(HIGHEST / LOWEST, band / (double) BANDS);
        return (int) Math.round(frequency * WINDOW / ChipSynth.SAMPLE_RATE);
    }

    /** Fast Fourier transform done in place. */
    private static void transform(float[] real, float[] imaginary) {
        for (int i = 1, j = 0; i < WINDOW; i++) {
            int bit = WINDOW >> 1;
            for (; (j & bit) != 0; bit >>= 1) {
                j ^= bit;
            }
            j |= bit;
            if (i < j) {
                float swap = real[i];
                real[i] = real[j];
                real[j] = swap;
            }
        }
        for (int size = 2; size <= WINDOW; size <<= 1) {
            double angle = -2 * Math.PI / size;
            for (int k = 0; k < size / 2; k++) {
                float cos = (float) Math.cos(angle * k), sin = (float) Math.sin(angle * k);
                for (int a = k; a < WINDOW; a += size) {
                    int b = a + size / 2;
                    float re = real[b] * cos - imaginary[b] * sin, im = real[b] * sin + imaginary[b] * cos;
                    real[b] = real[a] - re;
                    imaginary[b] = imaginary[a] - im;
                    real[a] += re;
                    imaginary[a] += im;
                }
            }
        }
    }

    /**
     * @param position sample being played
     * @param bands receives {@link #BANDS} strengths between 0 and 1, from low to high notes
     */
    public void readBands(int position, float[] bands) {
        int s = Math.min(levels.length - 1, position / slot);
        for (int band = 0; band < BANDS; band++) {
            bands[band] = spectra[s * BANDS + band] / 100f;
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
        return waves.length + levels.length * 4 + spectra.length;
    }
}
