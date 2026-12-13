package com.marco.retro.ui;

import android.content.Context;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

/**
 * Translates touches into actions: tap or swipe right goes forward, swipe left
 * goes back and a long press opens the menu.
 */
public final class GestureController implements View.OnTouchListener {
    /** Actions triggered by gestures. */
    public interface Listener {
        void onNext();

        void onPrevious();

        void onMenu();
    }

    private static final int SWIPE_DP = 40;

    private final Listener listener;
    private final GestureDetector longPress;
    private final float swipePixels;
    private float downX;

    public GestureController(Context context, final Listener listener) {
        this.listener = listener;
        this.swipePixels = SWIPE_DP * context.getResources().getDisplayMetrics().density;
        this.longPress = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public void onLongPress(MotionEvent event) {
                listener.onMenu();
            }
        });
    }

    @Override
    public boolean onTouch(View view, MotionEvent event) {
        longPress.onTouchEvent(event);
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            downX = event.getX();
        } else if (event.getActionMasked() == MotionEvent.ACTION_UP) {
            float distance = event.getX() - downX;
            boolean shortTouch = event.getEventTime() - event.getDownTime()
                    < ViewConfiguration.getLongPressTimeout();
            if (distance < -swipePixels) {
                listener.onPrevious();
            } else if (distance > swipePixels || shortTouch) {
                listener.onNext();
            }
        }
        return true;
    }
}
