package com.marco.retro.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import com.marco.retro.R;
import com.marco.retro.settings.FrameSettings;

/** Menu to change the rotation interval and toggle the clock. */
public final class SettingsDialog {
    private static final int[] SECONDS = {15, 30, 60, 300, 600};

    private final Context context;
    private final FrameSettings settings;
    private final Runnable onChange;

    public SettingsDialog(Context context, FrameSettings settings, Runnable onChange) {
        this.context = context;
        this.settings = settings;
        this.onChange = onChange;
    }

    public void show() {
        String[] items = {
                context.getString(R.string.menu_interval),
                context.getString(settings.showClock() ? R.string.menu_hide_clock : R.string.menu_show_clock)
        };
        new AlertDialog.Builder(context)
                .setTitle(R.string.app_name)
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (which == 0) {
                            showIntervals();
                        } else {
                            settings.setShowClock(!settings.showClock());
                            onChange.run();
                        }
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
