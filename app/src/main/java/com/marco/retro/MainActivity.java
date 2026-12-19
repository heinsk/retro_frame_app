package com.marco.retro;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.media.AudioManager;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.Toast;
import com.marco.retro.audio.MusicChoice;
import com.marco.retro.audio.MusicPlayer;
import com.marco.retro.diagnostics.SessionRecorder;
import com.marco.retro.player.Playlist;
import com.marco.retro.scene.SceneCatalog;
import com.marco.retro.scene.SoundSource;
import com.marco.retro.scene.Strings;
import com.marco.retro.settings.FrameSettings;
import com.marco.retro.stats.SystemMonitor;
import com.marco.retro.ui.FrameView;
import com.marco.retro.ui.GestureController;
import com.marco.retro.ui.IntroView;
import com.marco.retro.ui.SelectionScreen;
import com.marco.retro.ui.SettingsDialog;
import java.util.Random;

/** Single activity of the app: it switches between intro, selection screen and animations. */
public final class MainActivity extends Activity implements GestureController.Listener {
    private FrameView frame;
    private FrameSettings settings;
    private SessionRecorder recorder;
    private SystemMonitor monitor;
    private final MusicPlayer music = new MusicPlayer();
    private final Random random = new Random();
    private int tune = MusicChoice.OFF;
    /** True while the animations are on screen and moving. */
    private boolean animating;
    /** Selection screen while it is visible; null while animations play. */
    private SelectionScreen selection;
    private boolean reportOpen;
    /** True until the opening animation ends. */
    private boolean introPlaying;
    private boolean resumed;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        settings = new FrameSettings(this);
        SceneCatalog.useStrings(new Strings() {
            @Override
            public String get(int id) {
                return getString(id);
            }
        });
        monitor = new SystemMonitor(this);
        SceneCatalog.useResources(monitor);
        SceneCatalog.useSound(new SoundSource() {
            @Override
            public float read(float[] wave) {
                return music.read(wave);
            }

            @Override
            public boolean readBands(float[] bands) {
                return music.readBands(bands);
            }
        });
        frame = new FrameView(this);
        frame.setOnTouchListener(new GestureController(this, this));
        frame.setOnSceneChange(new Runnable() {
            @Override
            public void run() {
                if (animating) {
                    playMusic();
                }
            }
        });
        // The volume buttons control the music even while it is silent.
        setVolumeControlStream(AudioManager.STREAM_MUSIC);
        applySettings();
        recorder = new SessionRecorder(this, frame);
        showIntro(recorder.takeReport());
    }

    private void showIntro(final String report) {
        introPlaying = true;
        setContentView(new IntroView(this, versionName(), new Runnable() {
            @Override
            public void run() {
                introPlaying = false;
                showSelection(true);
                showReport(report);
                if (resumed && !reportOpen) {
                    selection.resume();
                }
            }
        }));
    }

    private String versionName() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException impossible) {
            // The package asked for is the one that is running.
            throw new IllegalStateException(impossible);
        }
    }

    /** Shows how the previous session ended; the countdown waits until it is closed. */
    private void showReport(String report) {
        if (report == null) {
            return;
        }
        reportOpen = true;
        new AlertDialog.Builder(this)
                .setTitle(R.string.report_title)
                .setMessage(report)
                .setPositiveButton(android.R.string.ok, null)
                .setOnDismissListener(new DialogInterface.OnDismissListener() {
                    @Override
                    public void onDismiss(DialogInterface dialog) {
                        reportOpen = false;
                        if (resumed && selection != null) {
                            selection.resume();
                        }
                    }
                })
                .show();
    }

    private void showSelection(boolean autoStart) {
        final String[] names = sceneKeys();
        selection = new SelectionScreen(this, settings.selection(names),
                settings.music() != MusicChoice.OFF, autoStart,
                new SelectionScreen.Listener() {
                    @Override
                    public void onSelectionChanged(boolean[] selected, boolean withMusic) {
                        // An empty choice is not kept: the automatic start needs something to play.
                        for (boolean chosen : selected) {
                            if (chosen) {
                                settings.setSelection(names, selected);
                                break;
                            }
                        }
                        saveMusic(withMusic);
                    }

                    @Override
                    public void onStartAnimations(boolean[] selected, boolean withMusic) {
                        onSelectionChanged(selected, withMusic);
                        showAnimations(selected);
                    }
                });
        setContentView(selection.view());
    }

    private void showAnimations(boolean[] selected) {
        selection = null;
        frame.setPlaylist(Playlist.of(selected));
        setContentView(frame);
        if (resumed) {
            startAnimations();
        }
        Toast.makeText(this, R.string.gesture_help, Toast.LENGTH_LONG).show();
    }

    /** Checking plays the melody of each animation, unless the menu chose something else. */
    private void saveMusic(boolean withMusic) {
        if (!withMusic) {
            settings.setMusic(MusicChoice.OFF);
        } else if (settings.music() == MusicChoice.OFF) {
            settings.setMusic(MusicChoice.BY_ANIMATION);
        }
    }

    private void startAnimations() {
        animating = true;
        frame.resume();
        recorder.start();
        playMusic();
    }

    private void stopAnimations() {
        animating = false;
        music.stop();
        recorder.stop();
        frame.pause();
    }

    private void playMusic() {
        String animation = getResources().getResourceEntryName(SceneCatalog.get(frame.sceneIndex()).nameRes);
        tune = MusicChoice.tuneFor(settings.music(), animation.substring("scene_".length()), tune, random);
        music.play(tune);
    }

    /** Stable identifiers of the animations, used to save the selection. */
    private String[] sceneKeys() {
        String[] keys = new String[SceneCatalog.size()];
        for (int i = 0; i < keys.length; i++) {
            keys[i] = getResources().getResourceEntryName(SceneCatalog.get(i).nameRes);
        }
        return keys;
    }

    @Override
    public void onNext() {
        frame.next();
    }

    @Override
    public void onPrevious() {
        frame.previous();
    }

    @Override
    public void onMenu() {
        new SettingsDialog(this, settings, new Runnable() {
            @Override
            public void run() {
                applySettings();
                hideSystemBars();
            }
        }, new Runnable() {
            @Override
            public void run() {
                stopAnimations();
                showSelection(false);
                hideSystemBars();
            }
        }, new Runnable() {
            @Override
            public void run() {
                playMusic();
                hideSystemBars();
            }
        }, frame.isPinned(), new Runnable() {
            @Override
            public void run() {
                frame.setPinned(!frame.isPinned());
                hideSystemBars();
            }
        }).show();
    }

    private void applySettings() {
        frame.setIntervalSeconds(settings.intervalSeconds());
        frame.setShowClock(settings.showClock());
    }

    private void hideSystemBars() {
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            hideSystemBars();
        }
    }

    @Override
    protected void onDestroy() {
        monitor.close();
        music.close();
        recorder.close();
        super.onDestroy();
    }

    @Override
    protected void onResume() {
        super.onResume();
        resumed = true;
        if (introPlaying) {
            return;
        }
        if (selection == null) {
            startAnimations();
        } else if (!reportOpen) {
            selection.resume();
        }
    }

    @Override
    protected void onPause() {
        resumed = false;
        if (!introPlaying) {
            if (selection == null) {
                stopAnimations();
            } else {
                selection.pause();
            }
        }
        super.onPause();
    }
}
