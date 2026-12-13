package com.marco.retro.settings;

import android.content.Context;
import android.content.SharedPreferences;

/** Persistent user preferences. */
public final class FrameSettings {
    private static final String FILE = "marco";
    private static final String KEY_SECONDS = "seconds";
    private static final String KEY_CLOCK = "clock";
    private static final int DEFAULT_SECONDS = 30;

    private final SharedPreferences preferences;

    public FrameSettings(Context context) {
        preferences = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public int intervalSeconds() {
        return preferences.getInt(KEY_SECONDS, DEFAULT_SECONDS);
    }

    public void setIntervalSeconds(int seconds) {
        preferences.edit().putInt(KEY_SECONDS, seconds).apply();
    }

    public boolean showClock() {
        return preferences.getBoolean(KEY_CLOCK, true);
    }

    public void setShowClock(boolean show) {
        preferences.edit().putBoolean(KEY_CLOCK, show).apply();
    }
}
