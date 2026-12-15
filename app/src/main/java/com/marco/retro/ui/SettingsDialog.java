package com.marco.retro.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import com.marco.retro.R;
import com.marco.retro.audio.MusicChoice;
import com.marco.retro.settings.FrameSettings;

/** Menu to change the rotation interval, the clock, the animations and the music. */
public final class SettingsDialog {
    private static final int[] SECONDS = {15, 30, 60, 300, 600};
    /** Music options in the order of their labels, followed by one label per tune. */
    private static final int[] MUSIC = {
            MusicChoice.OFF, MusicChoice.BY_ANIMATION, MusicChoice.RANDOM, 0, 1, 2};
    private static final int[] MUSIC_LABELS = {
            R.string.music_off, R.string.music_by_animation, R.string.music_random, R.string.tune_sunset, R.string.tune_arcade,
            R.string.tune_highway};

    private final Context context;
    private final FrameSettings settings;
    private final Runnable onChange;
    private final Runnable onChooseScenes;
    private final Runnable onMusicChange;

    public SettingsDialog(Context context, FrameSettings settings, Runnable onChange,
            Runnable onChooseScenes, Runnable onMusicChange) {
        this.context = context;
        this.settings = settings;
        this.onChange = onChange;
        this.onChooseScenes = onChooseScenes;
        this.onMusicChange = onMusicChange;
    }

    public void show() {
        String[] items = {
                context.getString(R.string.menu_interval),
                context.getString(settings.showClock() ? R.string.menu_hide_clock : R.string.menu_show_clock),
                context.getString(R.string.menu_choose_scenes),
                context.getString(R.string.menu_music)
        };
        new AlertDialog.Builder(context)
                .setTitle(R.string.app_name)
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (which == 0) {
                            showIntervals();
                        } else if (which == 2) {
                            onChooseScenes.run();
                        } else if (which == 3) {
                            showMusic();
                        } else {
                            settings.setShowClock(!settings.showClock());
                            onChange.run();
                        }
                    }
                })
                .show();
    }

    private void showMusic() {
        String[] labels = new String[MUSIC.length];
        int current = 0;
        for (int i = 0; i < MUSIC.length; i++) {
            labels[i] = context.getString(MUSIC_LABELS[i]);
            if (MUSIC[i] == settings.music()) {
                current = i;
            }
        }
        new AlertDialog.Builder(context)
                .setTitle(R.string.menu_music)
                .setSingleChoiceItems(labels, current, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        settings.setMusic(MUSIC[which]);
                        onMusicChange.run();
                        dialog.dismiss();
                    }
                })
                .show();
    }

    private void showIntervals() {
        new AlertDialog.Builder(context)
                .setTitle(R.string.menu_interval)
                .setItems(R.array.interval_labels, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        settings.setIntervalSeconds(SECONDS[which]);
                        onChange.run();
                    }
                })
                .show();
    }
}
