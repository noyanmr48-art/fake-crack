package com.noyan.fakecrack;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.SystemClock;
import android.view.View;

/** Draws an ink stain that slowly spreads from the screen corners. */
public class CrackView extends View {
    private static final float DELAY = 5f;   // seconds before it starts
    private static final float SPREAD = 60f; // seconds to cover the screen

    private final long start = SystemClock.uptimeMillis();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();

    public CrackView(Context context) {
        super(context);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float s = (SystemClock.uptimeMillis() - start) / 1000f - DELAY;
        if (s < 0) {
            postInvalidateDelayed((long) (-s * 1000));
            return;
        }
        float p = (float) Math.pow(Math.min(s / SPREAD, 1f), 1.25);
        int w = getWidth();
        int h = getHeight();
        float d = (float) Math.hypot(w, h);

        layer(canvas, p + 0.015f, w, h, d, 24, Color.argb(140, 90, 30, 200));
        layer(canvas, p + 0.008f, w, h, d, 10, Color.argb(215, 10, 20, 110));
        layer(canvas, p, w, h, d, 0, Color.BLACK);

        if (s > SPREAD * 0.25f) {
            paint.setColor(Color.argb(180, 0, 255, 120));
            canvas.drawRect(w * 0.71f, 0, w * 0.71f + 4, h, paint);
        }
        if (s > SPREAD * 0.5f) {
            paint.setColor(Color.argb(150, 255, 0, 200));
            canvas.drawRect(w * 0.78f, 0, w * 0.78f + 3, h, paint);
        }
        if (p < 1f) {
            postInvalidateDelayed(33);
        } else {
            canvas.drawColor(Color.BLACK);
        }
    }

    private void layer(Canvas c, float p, int w, int h, float d, float extra, int color) {
        paint.setColor(color);
        blob(c, 0, 0, p * d * 1.35f + extra, 1.3);
        if (p > 0.18f) blob(c, w, h * 0.62f, (p - 0.18f) * d * 0.75f + extra, 4.1);
        if (p > 0.4f) blob(c, w * 0.15f, h, (p - 0.4f) * d * 0.9f + extra, 2.2);
    }

    private void blob(Canvas c, float cx, float cy, float r, double seed) {
        path.reset();
        for (int i = 0; i <= 120; i++) {
            double a = i / 120.0 * Math.PI * 2;
            double k = 1 + 0.16 * Math.sin(a * 3 + seed) + 0.09 * Math.sin(a * 7 + seed * 2)
                    + 0.04 * Math.sin(a * 17 + seed * 5);
            float x = cx + (float) (Math.cos(a) * r * k);
            float y = cy + (float) (Math.sin(a) * r * k);
            if (i == 0) path.moveTo(x, y);
            else path.lineTo(x, y);
        }
        path.close();
        c.drawPath(path, paint);
    }
}
