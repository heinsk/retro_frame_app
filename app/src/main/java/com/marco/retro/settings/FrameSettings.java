package com.marco.retro.settings;

import android.content.Context;
import android.content.SharedPreferences;
import com.marco.retro.audio.MusicChoice;
import java.util.HashSet;
import java.util.Set;

/** Persistent user preferences. */
public final class FrameSettings {
    private static final String FILE = "marco";
    private static final String KEY_SECONDS = "seconds";
    private static final String KEY_CLOCK = "clock";
    private static final String KEY_HIDDEN = "hidden";
    private static final String KEY_MUSIC = "music";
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

    /** @return the {@link MusicChoice}; silent until the user asks for music. */
    public int music() {
        return preferences.getInt(KEY_MUSIC, MusicChoice.OFF);
    }

    public void setMusic(int choice) {
        preferences.edit().putInt(KEY_MUSIC, choice).apply();
    }

    /**
     * Animations are saved by name and only the hidden ones, so new animations
     * appear selected and reordering the catalog does not change the choice.
     */
    public boolean[] selection(String[] names) {
        Set<String> hidden = preferences.getStringSet(KEY_HIDDEN, new HashSet<String>());
        boolean[] selected = new boolean[names.length];
        for (int i = 0; i < names.length; i++) {
            selected[i] = !hidden.contains(names[i]);
        }
        return selected;
    }

    public void setSelection(String[] names, boolean[] selected) {
        Set<String> hidden = new HashSet<String>();
        for (int i = 0; i < names.length; i++) {
            if (!selected[i]) {
                hidden.add(names[i]);
            }
        }
        preferences.edit().putStringSet(KEY_HIDDEN, hidden).apply();
    }
}
