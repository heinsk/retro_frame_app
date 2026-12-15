package com.marco.retro.audio;

/** Score of an original four bar chiptune loop. Notes are MIDI numbers. */
public final class Tune {
    /** Bass lines as {sixteenth note, semitones above the root}. */
    static final int[][] PULSE = {{0, 0}, {2, 12}, {4, 0}, {6, 12}, {8, 0}, {10, 12}, {12, 0}, {14, 12}};
    static final int[][] DRIVE = {{0, 0}, {2, 0}, {4, 0}, {6, 0}, {8, 0}, {10, 0}, {12, 0}, {14, 0}};
    static final int[][] CALM = {{0, 0}, {8, 0}};

    final int bpm;
    /** One row per bar: bass root followed by the three notes of the chord. */
    final int[][] chords;
    /** Sixteenth notes that each arpeggio note lasts, the order of the notes and their volume. */
    final int arpeggioSteps;
    final int[] arpeggio;
    final float arpeggioVolume;
    final boolean drums;
    final int[][] bass;
    /** Melody of each bar as {start, note, length} in sixteenth notes. */
    final int[][][] melody;

    Tune(int bpm, int[][] chords, int arpeggioSteps, int[] arpeggio, float arpeggioVolume, boolean drums,
            int[][] bass, int[][][] melody) {
        this.bpm = bpm;
        this.chords = chords;
        this.arpeggioSteps = arpeggioSteps;
        this.arpeggio = arpeggio;
        this.arpeggioVolume = arpeggioVolume;
        this.melody = melody;
        this.drums = drums;
        this.bass = bass;
    }

    /** The tunes that can be chosen by name, in the order of the music menu. */
    static final Tune[] ALL = {
            // Synthwave sunset.
            new Tune(96, new int[][] {{45, 57, 60, 64}, {41, 53, 57, 60}, {48, 55, 60, 64}, {43, 55, 59, 62}},
                    2, new int[] {0, 1, 2, 3, 2, 1}, .07f, true, PULSE, new int[][][] {
                    {{0, 76, 6}, {6, 72, 2}, {8, 69, 8}}, {{0, 77, 6}, {6, 76, 2}, {8, 72, 8}},
                    {{0, 79, 4}, {4, 76, 4}, {8, 72, 8}}, {{0, 74, 6}, {6, 71, 2}, {8, 74, 4}, {12, 76, 4}}}),
            // Happy arcade.
            new Tune(138, new int[][] {{48, 55, 60, 64}, {43, 55, 59, 62}, {45, 57, 60, 64}, {41, 53, 57, 60}},
                    1, new int[] {0, 1, 2, 3}, .05f, true, PULSE, new int[][][] {
                    {{0, 72, 2}, {2, 76, 2}, {4, 79, 4}, {10, 76, 2}, {12, 79, 4}},
                    {{0, 74, 2}, {2, 79, 2}, {4, 83, 4}, {10, 81, 2}, {12, 79, 4}},
                    {{0, 81, 4}, {4, 76, 2}, {6, 72, 2}, {8, 76, 8}},
                    {{0, 77, 2}, {2, 81, 2}, {4, 84, 4}, {8, 81, 4}, {12, 79, 4}}}),
            // Night highway.
            new Tune(116, new int[][] {{38, 62, 65, 69}, {46, 58, 62, 65}, {41, 60, 65, 69}, {48, 60, 64, 67}},
                    1, new int[] {0, 2, 1, 3}, .05f, true, PULSE, new int[][][] {
                    {{0, 74, 3}, {3, 77, 3}, {6, 81, 6}, {12, 79, 4}}, {{0, 77, 3}, {3, 74, 3}, {6, 70, 6}, {12, 74, 4}},
                    {{0, 72, 3}, {3, 77, 3}, {6, 81, 4}, {10, 84, 6}}, {{0, 79, 6}, {6, 76, 2}, {8, 72, 4}, {12, 76, 4}}}),
    };
}
