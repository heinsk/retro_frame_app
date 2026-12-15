package com.marco.retro.audio;

import java.util.Random;

/** Turns a {@link Tune} into samples with the simple waves of 80s sound chips. */
final class ChipSynth {
    static final int SAMPLE_RATE = 22050;
    private static final int ATTACK = SAMPLE_RATE / 200;
    private static final int BAR = 16;

    private final float[] mix;
    private final int step;
    private final Random noise = new Random(1);

    private ChipSynth(Tune tune) {
        step = SAMPLE_RATE * 60 / tune.bpm / 4;
        mix = new float[step * BAR * tune.chords.length];
    }

    /** @return one seamless loop of 16 bit mono samples; tails wrap to the beginning. */
    static short[] render(Tune tune) {
        ChipSynth synth = new ChipSynth(tune);
        for (int bar = 0; bar < tune.chords.length; bar++) {
            synth.bar(tune, bar);
        }
        return synth.normalized();
    }

    private void bar(Tune tune, int bar) {
        int start = bar * BAR;
        int[] chord = tune.chords[bar];
        for (int i = 0; i < BAR; i += 2) {
            // Bass alternating between two octaves.
            triangle(start + i, chord[0] + (i % 4 == 0 ? 0 : 12), 2, .34f);
        }
        for (int i = 0; i < BAR; i += tune.arpeggioSteps) {
            int k = tune.arpeggio[(i / tune.arpeggioSteps) % tune.arpeggio.length];
            square(start + i, chord[1 + k % 3] + 12 * (k / 3), tune.arpeggioSteps, tune.arpeggioVolume, .25f, 5);
        }
        for (int[] note : tune.melody[bar]) {
            square(start + note[0], note[1], note[2], .13f, .5f, 1.5f);
            // A quieter repetition gives an echo.
            square(start + note[0] + 3, note[1], note[2], .039f, .5f, 1.5f);
        }
        for (int i = 0; i < BAR; i += 2) {
            if (i % 8 == 0) {
                kick(start + i);
            }
            if (i % 8 == 4) {
                noise(start + i, 2, .18f, 28);
            }
            noise(start + i, 1, .05f, 90);
        }
    }

    private static double frequency(int note) {
        return 440 * Math.pow(2, (note - 69) / 12.0);
    }

    private void add(int at, int i, double value) {
        mix[(at * step + i) % mix.length] += (float) value;
    }

    private static double envelope(int i, int length) {
        return Math.min(1, Math.min(i, length - 1 - i) / (double) (ATTACK - 1));
    }

    private void square(int at, int note, int steps, float volume, float duty, float decay) {
        int length = step * steps;
        double cycles = frequency(note) / SAMPLE_RATE;
        double fade = Math.exp(-decay / (double) SAMPLE_RATE), level = volume;
        for (int i = 0; i < length; i++) {
            add(at, i, ((i * cycles) % 1 < duty ? level : -level) * envelope(i, length));
            level *= fade;
        }
    }

    private void triangle(int at, int note, int steps, float volume) {
        int length = step * steps;
        double cycles = frequency(note) / SAMPLE_RATE;
        for (int i = 0; i < length; i++) {
            add(at, i, (4 * Math.abs((i * cycles) % 1 - .5) - 1) * envelope(i, length) * volume);
        }
    }

    private void kick(int at) {
        for (int i = 0; i < step * 3; i++) {
            double t = i / (double) SAMPLE_RATE;
            add(at, i, Math.sin(2 * Math.PI * (50 * t + 3 * (1 - Math.exp(-30 * t)))) * Math.exp(-18 * t) * .5);
        }
    }

    private void noise(int at, int steps, float volume, float decay) {
        double fade = Math.exp(-decay / (double) SAMPLE_RATE), level = volume;
        for (int i = 0; i < step * steps; i++) {
            add(at, i, (noise.nextFloat() * 2 - 1) * level);
            level *= fade;
        }
    }

    private short[] normalized() {
        float peak = 0;
        for (float value : mix) {
            peak = Math.max(peak, Math.abs(value));
        }
        short[] samples = new short[mix.length];
        for (int i = 0; i < mix.length; i++) {
            samples[i] = (short) (mix[i] / peak * .8f * Short.MAX_VALUE);
        }
        return samples;
    }
}
