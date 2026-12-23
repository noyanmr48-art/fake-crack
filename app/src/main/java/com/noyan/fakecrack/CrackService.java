package com.noyan.fakecrack;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;

/**
 * Only used to draw the stain: an accessibility overlay may cover the status bar
 * fully opaque while touches still pass through. It reads no screen content.
 */
public class CrackService extends AccessibilityService {
    static CrackService instance;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private CrackView view;

    @Override
    protected void onServiceConnected() {
        instance = this;
    }

    @SuppressWarnings("deprecation")
    void start() {
        stop();
        WindowManager wm = getSystemService(WindowManager.class);
        Point size = new Point();
        wm.getDefaultDisplay().getRealSize(size);
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(
                size.x, size.y,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                        | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
                PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.LEFT;
        if (Build.VERSION.SDK_INT >= 28) {
            p.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }
        if (Build.VERSION.SDK_INT >= 30) {
            p.setFitInsetsTypes(0);
        }
        view = new CrackView(this);
        wm.addView(view, p);
        // Safety: remove it by itself 30 s after the screen is fully black.
        handler.postDelayed(this::stop, 95_000);
    }

    void stop() {
        handler.removeCallbacksAndMessages(null);
        if (view != null) {
            getSystemService(WindowManager.class).removeView(view);
            view = null;
        }
    }

    @Override
    protected boolean onKeyEvent(KeyEvent event) {
        int key = event.getKeyCode();
        if (view != null && (key == KeyEvent.KEYCODE_VOLUME_DOWN
                || key == KeyEvent.KEYCODE_VOLUME_UP)) {
            stop();
            return true;
        }
        return false;
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
    }

    @Override
    public void onInterrupt() {
    }

    @Override
    public boolean onUnbind(Intent intent) {
        stop();
        instance = null;
        return false;
    }
}
