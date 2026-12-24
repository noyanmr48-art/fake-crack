package com.noyan.fakecrack;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.os.Build;
import android.os.IBinder;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.WindowManager;

public class OverlayService extends Service {
    private static final String STOP = "stop";
    private CrackView view;
    private ControlDot dot;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && STOP.equals(intent.getAction())) {
            stopSelf();
            return START_NOT_STICKY;
        }
        showNotification();
        removeViews();
        addViews();
        return START_NOT_STICKY;
    }

    private void showNotification() {
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(
                new NotificationChannel("crack", "Prank", NotificationManager.IMPORTANCE_LOW));
        PendingIntent stop = PendingIntent.getService(this, 0,
                new Intent(this, OverlayService.class).setAction(STOP),
                PendingIntent.FLAG_IMMUTABLE);
        Notification n = new Notification.Builder(this, "crack")
                .setSmallIcon(android.R.drawable.ic_menu_close_clear_cancel)
                .setContentTitle("DARK TAP is running")
                .setContentText("Tap to stop")
                .setContentIntent(stop)
                .setOngoing(true)
                .build();
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(1, n);
        }
    }

    @SuppressWarnings("deprecation")
    private void addViews() {
        WindowManager wm = getSystemService(WindowManager.class);
        Point size = new Point();
        wm.getDefaultDisplay().getRealSize(size);

        WindowManager.LayoutParams p = new WindowManager.LayoutParams(
                size.x, size.y,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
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

        // A small touchable control sits in the clear bottom strip: press and hold to stop.
        DisplayMetrics dm = getResources().getDisplayMetrics();
        int dotSize = (int) (0.4f * dm.ydpi);
        WindowManager.LayoutParams dp = new WindowManager.LayoutParams(
                dotSize, dotSize,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        dp.gravity = Gravity.BOTTOM | Gravity.END;
        dp.x = 24;
        dp.y = 24;
        dot = new ControlDot(this, this::stopSelf);
        wm.addView(dot, dp);
    }

    private void removeViews() {
        WindowManager wm = getSystemService(WindowManager.class);
        if (view != null) {
            wm.removeView(view);
            view = null;
        }
        if (dot != null) {
            wm.removeView(dot);
            dot = null;
        }
    }

    @Override
    public void onDestroy() {
        removeViews();
        super.onDestroy();
    }
}
