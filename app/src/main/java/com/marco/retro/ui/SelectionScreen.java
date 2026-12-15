package com.marco.retro.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import com.marco.retro.R;
import com.marco.retro.scene.SceneCatalog;

/**
 * Screen to choose which animations are played. It can start by itself after a
 * few seconds, so the frame keeps working when nobody touches it.
 */
public final class SelectionScreen {
    /** Receives the choice made by the user, or the saved one when time runs out. */
    public interface Listener {
        /** Called on every change, so the choice survives even if the app closes before starting. */
        void onSelectionChanged(boolean[] selected, boolean withMusic);

        void onStartAnimations(boolean[] selected, boolean withMusic);
    }

    private static final int COUNTDOWN_SECONDS = 10;
    private static final int BACKGROUND = 0xFF0D0221;
    private static final int CYAN = 0xFF2DE2E6;
    private static final int VIOLET = 0xFFB388FF;
    private static final int YELLOW = 0xFFFFD23C;

    private final Context context;
    private final Listener listener;
    private final CheckBox[] boxes = new CheckBox[SceneCatalog.size()];
    private final LinearLayout root;
    private final TextView status;
    private final Button start;
    private final CheckBox musicBox;
    private int secondsLeft;
    private boolean autoStart;

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            secondsLeft--;
            if (secondsLeft <= 0) {
                finish();
                return;
            }
            refresh();
            root.postDelayed(this, 1000);
        }
    };

    public SelectionScreen(Context context, boolean[] selected, boolean music, boolean autoStart,
            Listener listener) {
        this.context = context;
        this.listener = listener;
        this.autoStart = autoStart;
        // Any touch means somebody is choosing, so the countdown stops.
        root = new LinearLayout(context) {
            @Override
            public boolean dispatchTouchEvent(MotionEvent event) {
                cancelAutoStart();
                return super.dispatchTouchEvent(event);
            }
        };
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BACKGROUND);
        int padding = dp(24);
        root.setPadding(padding, padding, padding, padding);

        // The start button lives at the top, away from the system bar area and
        // from the countdown text, which changes while the screen is touched.
        start = startButton();
        LinearLayout titles = new LinearLayout(context);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.addView(label(R.string.app_name, CYAN, 22));
        titles.addView(label(R.string.selection_title, VIOLET, 16));
        LinearLayout header = new LinearLayout(context);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(titles, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        // Kept in from the edge: touches near the border fail on some old tablets.
        LinearLayout.LayoutParams startPlace = new LinearLayout.LayoutParams(dp(180), dp(64));
        startPlace.rightMargin = context.getResources().getDisplayMetrics().widthPixels / 8;
        header.addView(start, startPlace);
        root.addView(header);

        ScrollView scroll = new ScrollView(context);
        scroll.addView(grid(selected));
        root.addView(scroll, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        LinearLayout actions = new LinearLayout(context);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        actions.addView(button(R.string.selection_all, true));
        actions.addView(button(R.string.selection_none, false));
        musicBox = new CheckBox(context);
        musicBox.setText(R.string.selection_music);
        musicBox.setTextColor(CYAN);
        musicBox.setTextSize(16);
        musicBox.setMinHeight(dp(52));
        musicBox.setPadding(musicBox.getPaddingLeft(), 0, dp(12), 0);
        musicBox.setChecked(music);
        LinearLayout.LayoutParams musicPlace = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        musicPlace.leftMargin = dp(16);
        actions.addView(musicBox, musicPlace);
        status = new TextView(context);
        status.setTextColor(YELLOW);
        status.setGravity(Gravity.END);
        status.setSingleLine();
        actions.addView(status, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        root.addView(actions);
        musicBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton button, boolean checked) {
                save();
            }
        });
        refresh();
    }

    private Button startButton() {
        final Button button = new Button(context);
        button.setText(R.string.selection_start);
        button.setTextSize(18);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Confirm the touch first, then start on the next loop pass.
                button.setText(R.string.selection_starting);
                button.post(new Runnable() {
                    @Override
                    public void run() {
                        finish();
                    }
                });
            }
        });
        return button;
    }

    public View view() {
        return root;
    }

    /** Starts or continues the automatic start, unless the user already touched the screen. */
    public void resume() {
        pause();
        if (autoStart) {
            secondsLeft = COUNTDOWN_SECONDS;
            refresh();
            root.postDelayed(tick, 1000);
        }
    }

    public void pause() {
        root.removeCallbacks(tick);
    }

    private void cancelAutoStart() {
        if (autoStart) {
            autoStart = false;
            pause();
            refresh();
        }
    }

    private void finish() {
        pause();
        listener.onStartAnimations(selected(), musicBox.isChecked());
    }

    private boolean[] selected() {
        boolean[] selected = new boolean[boxes.length];
        for (int i = 0; i < boxes.length; i++) {
            selected[i] = boxes[i].isChecked();
        }
        return selected;
    }

    private void save() {
        listener.onSelectionChanged(selected(), musicBox.isChecked());
    }

    private View grid(boolean[] selected) {
        int columns = context.getResources().getConfiguration().screenWidthDp >= 600 ? 3 : 2;
        LinearLayout grid = new LinearLayout(context);
        grid.setOrientation(LinearLayout.VERTICAL);
        LinearLayout row = null;
        for (int i = 0; i < boxes.length; i++) {
            if (i % columns == 0) {
                row = new LinearLayout(context);
                row.setWeightSum(columns);
                grid.addView(row);
            }
            CheckBox box = new CheckBox(context);
            box.setText(SceneCatalog.get(i).nameRes);
            box.setTextColor(Color.WHITE);
            box.setTextSize(16);
            box.setMinHeight(dp(52));
            box.setChecked(selected[i]);
            box.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton button, boolean checked) {
                    refresh();
                    save();
                }
            });
            boxes[i] = box;
            row.addView(box, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        }
        return grid;
    }

    private TextView label(int text, int color, int size) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextColor(color);
        view.setTextSize(size);
        view.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        view.setPadding(0, 0, 0, dp(8));
        return view;
    }

    private Button button(int text, final boolean checked) {
        Button button = new Button(context);
        button.setText(text);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                for (CheckBox box : boxes) {
                    box.setChecked(checked);
                }
            }
        });
        return button;
    }

    /** Updates the message and only allows starting with at least one animation. */
    private void refresh() {
        if (status == null || start == null) {
            return;
        }
        int count = 0;
        for (CheckBox box : boxes) {
            if (box != null && box.isChecked()) {
                count++;
            }
        }
        start.setEnabled(count > 0);
        if (count == 0) {
            status.setText(R.string.selection_empty);
        } else if (autoStart && secondsLeft > 0) {
            status.setText(context.getString(R.string.selection_countdown, count, secondsLeft));
        } else {
            status.setText(context.getString(R.string.selection_count, count));
        }
    }

    private int dp(int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
