package com.noyan.fakecrack;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.view.MotionEvent;
import android.view.View;

/**
 * A small, almost invisible button placed inside the clear bottom strip.
 * Press and hold it for two seconds to stop the prank -- no special
 * permission needed, and it does not block touches anywhere else on screen.
 */
public class ControlDot extends View {
    interface Listener {
        void onHeldDown();
    }

    private final Runnable fire;
    private final Listener listener;

    @SuppressLint("ClickableViewAccessibility")
    public ControlDot(Context context, Listener listener) {
        super(context);
        this.listener = listener;
        setBackgroundColor(Color.argb(18, 255, 255, 255)); // faint, so it can be found
        fire = listener::onHeldDown;
        setOnTouchListener((v, e) -> {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    postDelayed(fire, 2000);
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    removeCallbacks(fire);
                    return true;
            }
            return false;
        });
    }
}
