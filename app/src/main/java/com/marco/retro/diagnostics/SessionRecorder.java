package com.marco.retro.diagnostics;

import com.marco.retro.R;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Debug;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import java.util.ArrayList;
import java.util.List;

/**
 * Records what the app was doing, so that a freeze or crash on a real device can
 * be explained afterwards. A session that does not end through {@link #stop()}
 * leaves a report that is shown on the next launch.
 */
public final class SessionRecorder {
    /** Information the recorder needs from the screen. */
    public interface Source {
        String sceneName();

        long lastFrameAt();

        int sceneChanges();

        void redraw();
    }

    private static final long PERIOD = 3000;
    private static final long FROZEN_AFTER = 6000;
    private static final String RUNNING = "running";
    private static final String STATE = "state";
    private static final String PROBLEM = "problem";

    private final SharedPreferences store;
    private final Source source;
    private final Context context;
    private final Thread.UncaughtExceptionHandler previousHandler;
    private Thread monitor;
    private long startedAt;
    private static final int HISTORY_SIZE = 14;
    /** Native memory seen last in each of the most recent scenes. */
    private final List<String> history = new ArrayList<String>();
    private int recordedChanges = -1;
    /** Set when the app dies of an error; from then on the report must not be replaced by a freeze note. */
    private volatile boolean crashed;

    public SessionRecorder(Context context, Source source) {
        this.store = context.getSharedPreferences("session", Context.MODE_PRIVATE);
        this.source = source;
        this.context = context.getApplicationContext();
        previousHandler = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override
            public void uncaughtException(Thread thread, Throwable error) {
                crashed = true;
                String trace = Log.getStackTraceString(error);
                store.edit().putString(PROBLEM, "ERROR in " + thread.getName() + "\n"
                        + trace.substring(0, Math.min(1500, trace.length()))).commit();
                previousHandler.uncaughtException(thread, error);
            }
        });
    }

    /** Restores the previous error handler, which releases this screen. */
    public void close() {
        Thread.setDefaultUncaughtExceptionHandler(previousHandler);
    }

    /** @return the report of an abnormal end of the previous session, or null. */
    public String takeReport() {
        String problem = store.getString(PROBLEM, null);
        boolean interrupted = store.getBoolean(RUNNING, false);
        String state = store.getString(STATE, "");
        store.edit().clear().commit();
        if (problem == null && !interrupted) {
            return null;
        }
        return state + "\n" + (problem == null ? context.getString(R.string.report_silent) : problem);
    }

    public void start() {
        startedAt = SystemClock.uptimeMillis();
        store.edit().putBoolean(RUNNING, true).commit();
        monitor = new Thread("session-monitor") {
            @Override
            public void run() {
                watch();
            }
        };
        monitor.start();
    }

    /** Marks a normal end of the session. */
    public void stop() {
        if (monitor != null) {
            monitor.interrupt();
            monitor = null;
        }
        store.edit().putBoolean(RUNNING, false).commit();
    }

    private void watch() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                Thread.sleep(PERIOD);
                save();
            }
        } catch (InterruptedException expected) {
            // stop() was called.
        }
    }

    private void remember(String scene, long megabytes) {
        String entry = "\n" + scene + ": " + megabytes;
        if (source.sceneChanges() == recordedChanges && !history.isEmpty()) {
            history.set(history.size() - 1, entry);
            return;
        }
        recordedChanges = source.sceneChanges();
        history.add(entry);
        if (history.size() > HISTORY_SIZE) {
            history.remove(0);
        }
    }

    private String historyText() {
        StringBuilder text = new StringBuilder();
        for (String entry : history) {
            text.append(entry);
        }
        return text.toString();
    }

    private void save() {
        if (crashed) {
            return;
        }
        Runtime runtime = Runtime.getRuntime();
        long now = SystemClock.uptimeMillis();
        remember(source.sceneName(), Debug.getNativeHeapAllocatedSize() / 1048576);
        SharedPreferences.Editor editor = store.edit().putString(STATE, context.getString(R.string.report_state,
                source.sceneName(), (now - startedAt) / 1000, source.sceneChanges(),
                (runtime.totalMemory() - runtime.freeMemory()) / 1048576, runtime.maxMemory() / 1048576,
                Debug.getNativeHeapAllocatedSize() / 1048576, Debug.getPss() / 1024, historyText()));
        long silent = now - source.lastFrameAt();
        if (silent > FROZEN_AFTER && !crashed) {
            StringBuilder trace = new StringBuilder(context.getString(R.string.report_frozen, silent / 1000));
            for (StackTraceElement element : Looper.getMainLooper().getThread().getStackTrace()) {
                if (trace.length() < 1500) {
                    trace.append(element).append('\n');
                }
            }
            editor.putString(PROBLEM, trace.toString());
            source.redraw();
        }
        editor.commit();
    }
}
