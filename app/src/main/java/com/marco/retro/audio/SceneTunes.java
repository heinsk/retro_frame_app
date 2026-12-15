package com.marco.retro.audio;

/** One original melody per animation, matching its mood. */
final class SceneTunes {
    /** Names of the animations, in the order of {@link #ALL}. */
    static final String[] NAMES;
    static final Score[] ALL;

    /** Chiptune melodies kept from the first set. */
    private static final Score MATRIX =
            new Tune(104, new int[][] {{33, 57, 60, 64}, {33, 57, 60, 64}, {34, 58, 62, 65}, {33, 57, 60, 64}},
                    1, new int[] {0, 1, 2, 1}, .045f, Tune.DRIVE, new int[][][] {
                    {{0, 69, 3}, {3, 65, 3}, {6, 69, 2}}, {{10, 67, 2}, {12, 64, 4}},
                    {{0, 65, 3}, {3, 64, 3}, {6, 67, 2}}, {{10, 64, 2}, {12, 67, 4}}});
    private static final Score CHRISTMAS =
            new Tune(126, new int[][] {{36, 60, 64, 67}, {33, 57, 60, 64}, {41, 65, 69, 72}, {43, 67, 71, 74}},
                    2, new int[] {0, 1, 2, 3, 2, 1}, .055f, Tune.PULSE, new int[][][] {
                    {{0, 76, 2}, {2, 76, 2}, {4, 79, 4}, {8, 76, 2}, {10, 79, 2}, {12, 84, 4}}, {{0, 81, 3}, {3, 79, 1}, {4, 76, 4}, {8, 72, 4}, {12, 76, 4}},
                    {{0, 77, 2}, {2, 81, 2}, {4, 84, 4}, {8, 81, 2}, {10, 77, 2}, {12, 81, 4}}, {{0, 79, 4}, {4, 83, 2}, {6, 81, 2}, {8, 79, 8}}});

    static {
        TechnoTune[] techno = TechnoTune.ALL;
        NAMES = new String[techno.length + 2];
        ALL = new Score[NAMES.length];
        NAMES[0] = "matrix";
        ALL[0] = MATRIX;
        NAMES[1] = "christmas";
        ALL[1] = CHRISTMAS;
        for (int i = 0; i < techno.length; i++) {
            NAMES[i + 2] = techno[i].name;
            ALL[i + 2] = techno[i];
        }
    }

    private SceneTunes() {
    }
}
