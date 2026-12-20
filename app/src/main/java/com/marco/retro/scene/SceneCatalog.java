package com.marco.retro.scene;

import com.marco.retro.R;
import com.marco.retro.stats.ResourceSnapshot;
import com.marco.retro.stats.ResourceSource;

/**
 * Ordered list of the available animations. To add one, create a
 * {@link Scene} implementation and register it here; nothing else changes.
 */
public final class SceneCatalog {
    /** Factory for one scene, plus the name shown on screen. */
    public abstract static class Entry {
        public final int nameRes;

        Entry(int nameRes) {
            this.nameRes = nameRes;
        }

        /** @return a new instance with fresh animation state. */
        public abstract Scene create();
    }

    /** Replaced by the real monitor when the app starts. */
    private static ResourceSource resources = new ResourceSource() {
        private final ResourceSnapshot empty = new ResourceSnapshot();

        @Override
        public ResourceSnapshot latest() {
            return empty;
        }
    };

    /** Replaced by the music player when the app starts. */
    private static SoundSource sound = new SoundSource() {
        @Override
        public float read(float[] wave) {
            return -1;
        }

        @Override
        public boolean readBands(float[] bands) {
            return false;
        }
    };

    private static final Entry[] ENTRIES = {
            new Entry(R.string.scene_resources) {
                @Override
                public Scene create() {
                    return new ResourceMonitorScene(resources);
                }
            },
            new Entry(R.string.scene_matrix) {
                @Override
                public Scene create() {
                    return new MatrixScene();
                }
            },
            new Entry(R.string.scene_sunset) {
                @Override
                public Scene create() {
                    return new SunsetScene();
                }
            },
            new Entry(R.string.scene_starfield) {
                @Override
                public Scene create() {
                    return new StarfieldScene();
                }
            },
            new Entry(R.string.scene_oscilloscope) {
                @Override
                public Scene create() {
                    return new OscilloscopeScene(sound);
                }
            },
            new Entry(R.string.scene_equalizer) {
                @Override
                public Scene create() {
                    return new EqualizerScene(sound);
                }
            },
            new Entry(R.string.scene_tunnel) {
                @Override
                public Scene create() {
                    return new TunnelScene();
                }
            },
            new Entry(R.string.scene_city) {
                @Override
                public Scene create() {
                    return new CityScene();
                }
            },
            new Entry(R.string.scene_circuit) {
                @Override
                public Scene create() {
                    return new CircuitScene();
                }
            },
            new Entry(R.string.scene_space_flight) {
                @Override
                public Scene create() {
                    return new SpaceFlightScene(sound);
                }
            },
            new Entry(R.string.scene_cockpit) {
                @Override
                public Scene create() {
                    return new CockpitScene();
                }
            },
            new Entry(R.string.scene_cassette) {
                @Override
                public Scene create() {
                    return new CassetteScene();
                }
            },
            new Entry(R.string.scene_assistant) {
                @Override
                public Scene create() {
                    return new AssistantScene();
                }
            },
            new Entry(R.string.scene_math_plots) {
                @Override
                public Scene create() {
                    return new MathPlotScene();
                }
            },
            new Entry(R.string.scene_arcade) {
                @Override
                public Scene create() {
                    return new ArcadeScene();
                }
            },
            new Entry(R.string.scene_maze) {
                @Override
                public Scene create() {
                    return new MazeScene();
                }
            },
            new Entry(R.string.scene_shapes) {
                @Override
                public Scene create() {
                    return new ShapesScene(sound);
                }
            },
            new Entry(R.string.scene_brawler) {
                @Override
                public Scene create() {
                    return new BrawlerScene();
                }
            },
            new Entry(R.string.scene_christmas) {
                @Override
                public Scene create() {
                    return new ChristmasScene();
                }
            },
            new Entry(R.string.scene_summer) {
                @Override
                public Scene create() {
                    return new SummerScene(sound);
                }
            },
            new Entry(R.string.scene_terminal) {
                @Override
                public Scene create() {
                    return new TerminalScene(sound);
                }
            },
            new Entry(R.string.scene_charts) {
                @Override
                public Scene create() {
                    return new ChartsScene(sound);
                }
            },
            new Entry(R.string.scene_neon_car) {
                @Override
                public Scene create() {
                    return new NeonCarScene();
                }
            },
            new Entry(R.string.scene_night_arcade) {
                @Override
                public Scene create() {
                    return new ArcadeNightScene();
                }
            },
            new Entry(R.string.scene_vinyl) {
                @Override
                public Scene create() {
                    return new VinylScene();
                }
            }
    };

    private SceneCatalog() {
    }

    /** Sets where the scenes take their texts from; call before creating scenes. */
    public static void useStrings(Strings strings) {
        CanvasScene.strings = strings;
    }

    /** Sets where the resource monitor gets its data; call before creating scenes. */
    public static void useResources(ResourceSource source) {
        resources = source;
    }

    /** Sets what the scenes that draw the music listen to; call before creating scenes. */
    public static void useSound(SoundSource source) {
        sound = source;
    }

    /** @return the opening animation, which is not part of the rotation. */
    public static Scene intro(String version) {
        return new IntroScene(version);
    }

    public static float introSeconds() {
        return IntroScene.SECONDS;
    }

    public static int size() {
        return ENTRIES.length;
    }

    public static Entry get(int index) {
        return ENTRIES[index];
    }
}
