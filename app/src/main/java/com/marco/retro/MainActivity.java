package com.marco.retro;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.Toast;
import com.marco.retro.diagnostics.SessionRecorder;
import com.marco.retro.settings.FrameSettings;
import com.marco.retro.ui.FrameView;
import com.marco.retro.ui.GestureController;
import com.marco.retro.ui.SettingsDialog;

/** Single screen of the app: it only wires the view, gestures and settings together. */
public final class MainActivity extends Activity implements GestureController.Listener {
    private FrameView frame;
    private FrameSettings settings;
    private SessionRecorder recorder;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        settings = new FrameSettings(this);
        frame = new FrameView(this);
        frame.setOnTouchListener(new GestureController(this, this));
        applySettings();
        setContentView(frame);
        recorder = new SessionRecorder(this, frame);
        String report = recorder.takeReport();
        if (report != null) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.report_title)
                    .setMessage(report)
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
        }
        Toast.makeText(this, R.string.gesture_help, Toast.LENGTH_LONG).show();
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
        }).show();
    }

    private void applySettings() {
        frame.setIntervalSeconds(settings.intervalSeconds());
        frame.setShowClock(settings.showClock());
    }

    private void hideSystemBars() {
        frame.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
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
    protected void onResume() {
        super.onResume();
        frame.resume();
        recorder.start();
    }

    @Override
    protected void onPause() {
        recorder.stop();
        frame.pause();
        super.onPause();
    }
}
