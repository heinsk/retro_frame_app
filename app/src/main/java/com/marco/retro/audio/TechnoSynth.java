package com.marco.retro.audio;

import java.util.Random;

/**
 * Turns a {@link TechnoTune} into samples: four on the floor drums, a synth
 * bass, soft chords that breathe with the kick, an arpeggio and a hook that
 * repeats. Everything is mixed into one buffer, so it needs little memory.
 */
final class TechnoSynth {
    private static final int RATE = ChipSynth.SAMPLE_RATE;
    private static final int BAR = 16;
    private static final int[] MINOR = {0, 2, 3, 5, 7, 8, 10}, MAJOR = {0, 2, 4, 5, 7, 9, 11};
    /** Bass lines as {sixteenth note, semitones above the root}: octaves, off beat, rolling and gallop. */
    private static final int[][][] BASS = {
            {{0, 0}, {2, 12}, {4, 0}, {6, 12}, {8, 0}, {10, 12}, {12, 0}, {14, 12}},
            {{2, 0}, {3, 0}, {6, 0}, {7, 12}, {10, 0}, {11, 0}, {14, 0}, {15, 12}},
            {{1, 0}, {2, 0}, {3, 12}, {5, 0}, {6, 0}, {7, 12}, {9, 0}, {10, 0}, {11, 12}, {13, 0}, {14, 0}, {15, 12}},
            {{0, 0}, {2, 0}, {3, 0}, {4, 12}, {6, 0}, {8, 0}, {10, 0}, {11, 0}, {12, 12}, {14, 7}}};
    /** Order of the chord notes in the arpeggio; 3 is the first one an octave higher. */
    private static final int[][] ARPEGGIOS = {{0, 1, 2, 3}, {0, 2, 1, 2}, {3, 2, 1, 0}, {0, 1, 3, 2}};
    /** Rhythm of the hook as {start, length} in sixteenth notes. */
    private static final int[][][] HOOKS = {
            {{0, 3}, {3, 3}, {6, 2}, {10, 2}, {12, 4}},
            {{0, 2}, {2, 2}, {4, 4}, {10, 2}, {12, 2}, {14, 2}},
            {{0, 2}, {3, 2}, {6, 2}, {8, 3}, {11, 3}, {14, 2}},
            {{0, 6}, {6, 6}, {12, 4}},
            {{2, 2}, {4, 2}, {6, 4}, {10, 3}, {13, 3}}};

    private final TechnoTune tune;
    private final float[] mix;
    private final int step;
    private final Random noise = new Random(1);

    private TechnoSynth(TechnoTune tune) {
        this.tune = tune;
        step = RATE * 60 / tune.bpm / 4;
        mix = new float[step * BAR * tune.degrees.length];
    }

    /** @return one seamless loop of 16 bit mono samples; tails wrap to the beginning. */
    static short[] render(TechnoTune tune) {
        TechnoSynth synth = new TechnoSynth(tune);
        synth.compose();
        return synth.normalized();
    }

    private int note(int degree) {
        int[] scale = tune.minor ? MINOR : MAJOR;
        return tune.root + 12 * (degree / 7) + scale[degree % 7];
    }

    private void compose() {
        Random random = new Random(tune.seed);
        int[][] rhythm = HOOKS[tune.hook];
        // The hook is a shape in scale steps above the chord, repeated on every bar.
        int[] shape = new int[rhythm.length];
        int height = 2 * random.nextInt(2) + 2;
        for (int i = 0; i < shape.length; i++) {
            shape[i] = height;
            height = Math.max(0, Math.min(7, height + new int[] {-2, -1, 1, 2, 0}[random.nextInt(5)]));
        }
        for (int bar = 0; bar < tune.degrees.length; bar++) {
            int start = bar * BAR, degree = tune.degrees[bar];
            int low = note(degree) - (degree > 4 ? 12 : 0);
            for (int[] bass : BASS[tune.bass]) {
                saw(start + bass[0], low + bass[1], 1, .30f, 7, .22f, false);
            }
            for (int third = 0; third < 3; third++) {
                saw(start, note(degree + 2 * third) + 12, BAR, .045f, .4f, .09f, true);
            }
            for (int i = 0; i < BAR; i++) {
                int k = ARPEGGIOS[tune.arpeggio][i % 4];
                square(start + i, note(degree + 2 * (k % 3)) + 12 + 12 * (k / 3), 1, .028f, .25f, 14);
            }
            for (int i = 0; i < rhythm.length; i++) {
                // The last bar answers the hook by ending somewhere else.
                int turn = bar == 3 && i >= rhythm.length - 2 ? (i == rhythm.length - 1 ? -shape[i] : -1) : 0;
                lead(start + rhythm[i][0], note(degree + Math.max(0, shape[i] + turn)) + 12, rhythm[i][1]);
            }
            drums(start);
        }
    }

    private void drums(int start) {
        float power = tune.soft ? .6f : 1f;
        for (int beat = 0; beat < BAR; beat += 4) {
            kick(start + beat, .52f * power);
            noise(start + beat + 2, 2, .10f * power, 22);
        }
        for (int i = 1; i < BAR; i += 2) {
            noise(start + i, 1, .03f * power, 80);
        }
        clap(start + 4, .17f * power);
        clap(start + 12, .17f * power);
    }

    private static double frequency(int note) {
        return 440 * Math.pow(2, (note - 69) / 12.0);
    }

    private static double envelope(int i, int length, int attack) {
        return Math.min(1, Math.min(i, length - 1 - i) / (double) attack);
    }

    private void add(int at, int i, double value) {
        mix[(at * step + i) % mix.length] += (float) value;
    }

    /** Lowers a note right after every kick, the pumping sound of dance music. */
    private double duck(int at, int i) {
        double beat = ((at * step + i) % (step * 4)) / (double) (step * 4);
        return .35 + .65 * Math.min(1, beat * 2.2);
    }

    /** Two detuned sawtooth waves through a low pass filter. */
    private void saw(int at, int note, int steps, float volume, float decay, float brightness, boolean breathe) {
        int length = step * steps;
        double one = frequency(note) / RATE, two = one * 1.006;
        double fade = Math.exp(-decay / (double) RATE), level = volume, filtered = 0;
        for (int i = 0; i < length; i++) {
            double wave = (i * one) % 1 + (i * two + .5) % 1 - 1;
            filtered += brightness * (wave - filtered);
            add(at, i, filtered * level * envelope(i, length, 90) * (breathe ? duck(at, i) : 1));
            level *= fade;
        }
    }

    private void square(int at, int note, int steps, float volume, float duty, float decay) {
        int length = step * steps;
        double cycles = frequency(note) / RATE;
        double fade = Math.exp(-decay / (double) RATE), level = volume, filtered = 0;
        for (int i = 0; i < length; i++) {
            filtered += .5 * (((i * cycles) % 1 < duty ? level : -level) - filtered);
            add(at, i, filtered * envelope(i, length, 60));
            level *= fade;
        }
    }

    /** The voice of the hook, with two echoes a dotted eighth apart. */
    private void lead(int at, int note, int steps) {
        int length = step * steps;
        double one = frequency(note) / RATE, two = one * 1.004;
        double fade = Math.exp(-2.5 / RATE), level = .085, filtered = 0;
        for (int i = 0; i < length; i++) {
            double wave = ((i * one) % 1 < .5 ? 1 : -1) + ((i * two) % 1 < .5 ? 1 : -1);
            filtered += .28 * (wave - filtered);
            double value = filtered * level * envelope(i, length, 160);
            add(at, i, value);
            add(at + 3, i, value * .35);
            add(at + 6, i, value * .14);
            level *= fade;
        }
    }

    private void kick(int at, float volume) {
        for (int i = 0; i < step * 3; i++) {
            double t = i / (double) RATE;
            add(at, i, Math.sin(2 * Math.PI * (48 * t + 3.2 * (1 - Math.exp(-32 * t)))) * Math.exp(-13 * t)
                    * Math.min(1, i / 30.0) * volume);
        }
    }

    private void noise(int at, int steps, float volume, float decay) {
        double fade = Math.exp(-decay / (double) RATE), level = volume, previous = 0;
        for (int i = 0; i < step * steps; i++) {
            double value = noise.nextFloat() * 2 - 1;
            // The difference of two samples keeps only the bright part.
            add(at, i, (value - previous) * .6 * level);
            previous = value;
            level *= fade;
        }
    }

    private void clap(int at, float volume) {
        double fade = Math.exp(-24.0 / RATE), level = volume, filtered = 0;
        for (int i = 0; i < step * 2; i++) {
            filtered += .45 * (noise.nextFloat() * 2 - 1 - filtered);
            boolean gap = i < 660 && i % 220 > 150;
            add(at, i, gap ? 0 : filtered * level * 1.6);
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
