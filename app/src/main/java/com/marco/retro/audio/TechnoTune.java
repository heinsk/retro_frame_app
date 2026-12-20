package com.marco.retro.audio;

/** Recipe of an 80s techno pop loop of four bars. */
final class TechnoTune implements Score {
    final String name;
    final int bpm, root, bass, arpeggio, hook;
    final boolean minor, soft;
    /** Scale degree of the chord of each bar. */
    final int[] degrees;
    final long seed;

    TechnoTune(String name, int bpm, int root, boolean minor, int[] degrees, int bass, int arpeggio, int hook,
            boolean soft, long seed) {
        this.name = name;
        this.bpm = bpm;
        this.root = root;
        this.minor = minor;
        this.degrees = degrees;
        this.bass = bass;
        this.arpeggio = arpeggio;
        this.hook = hook;
        this.soft = soft;
        this.seed = seed;
    }

    @Override
    public short[] render() {
        return TechnoSynth.render(this);
    }

    private static int[] d(int a, int b, int c, int e) {
        return new int[] {a, b, c, e};
    }

    static final TechnoTune[] ALL = {
            new TechnoTune("resources", 112, 45, true, d(0, 5, 2, 6), 0, 0, 3, true, 4),
            new TechnoTune("sunset", 112, 48, false, d(0, 4, 5, 3), 1, 1, 0, false, 12),
            new TechnoTune("starfield", 114, 40, true, d(0, 5, 6, 4), 2, 2, 3, true, 9),
            new TechnoTune("oscilloscope", 118, 43, true, d(0, 3, 6, 2), 3, 3, 1, true, 21),
            new TechnoTune("equalizer", 126, 41, true, d(0, 6, 5, 6), 0, 1, 2, false, 8),
            new TechnoTune("tunnel", 128, 38, true, d(0, 0, 5, 6), 2, 0, 4, false, 13),
            new TechnoTune("city", 118, 46, false, d(5, 3, 0, 4), 1, 2, 0, false, 17),
            new TechnoTune("circuit", 124, 47, true, d(0, 5, 3, 6), 3, 0, 2, false, 29),
            new TechnoTune("space_flight", 116, 41, false, d(0, 2, 3, 4), 2, 1, 3, false, 31),
            new TechnoTune("cockpit", 122, 40, true, d(0, 5, 2, 6), 0, 3, 1, false, 37),
            new TechnoTune("cassette", 116, 48, false, d(0, 5, 1, 4), 1, 0, 4, false, 41),
            new TechnoTune("assistant", 112, 45, false, d(3, 4, 2, 5), 1, 2, 3, true, 43),
            new TechnoTune("math_plots", 114, 43, false, d(0, 4, 5, 2), 3, 1, 1, true, 47),
            new TechnoTune("arcade", 128, 48, false, d(0, 3, 4, 4), 0, 3, 2, false, 53),
            new TechnoTune("maze", 116, 38, true, d(0, 3, 5, 4), 2, 3, 0, true, 59),
            new TechnoTune("shapes", 118, 50, false, d(0, 2, 5, 3), 1, 1, 1, false, 61),
            new TechnoTune("summer", 112, 43, false, d(0, 5, 3, 4), 1, 1, 2, false, 71),
            new TechnoTune("terminal", 116, 45, true, d(0, 5, 3, 4), 3, 0, 1, true, 73),
            new TechnoTune("charts", 120, 47, false, d(0, 4, 5, 3), 1, 2, 0, false, 79),
            new TechnoTune("brawler", 126, 40, true, d(0, 5, 6, 0), 0, 0, 4, false, 67),
            new TechnoTune("neon_car", 118, 43, true, d(0, 3, 5, 4), 2, 2, 1, false, 83),
            new TechnoTune("night_arcade", 132, 45, false, d(0, 5, 4, 3), 0, 3, 4, false, 89),
            new TechnoTune("vinyl", 108, 44, false, d(0, 2, 5, 4), 1, 1, 2, true, 97),
    };
}
