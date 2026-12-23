package com.noyan.fakecrack;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.SystemClock;
import android.view.View;

/** Draws an ink stain that slowly spreads, leaving the fingerprint spot uncovered. */
public class CrackView extends View {
    private static final float DELAY = 5f;   // seconds before it starts
    private static final float SPREAD = 20f; // seconds to cover the screen

    private final long start = SystemClock.uptimeMillis();
    private final Paint paint = new Paint();           // no anti-alias: cheaper per frame
    private final Paint linePaint = new Paint();
    private final Path[] blobs = {unitBlob(1.3), unitBlob(4.1), unitBlob(2.2)};
    private final Path hole = new Path();
    private final float fx, fy, holeRadius;

    public CrackView(Context context) {
        super(context);
        paint.setColor(Color.BLACK);
        SharedPreferences prefs = context.getSharedPreferences("crack", Context.MODE_PRIVATE);
        fx = prefs.getFloat("fx", -1);
        fy = prefs.getFloat("fy", -1);
        holeRadius = 42 * context.getResources().getDisplayMetrics().density;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        hole.reset();
        // Until the spot is set, assume an in-display sensor near the bottom centre.
        hole.addCircle(fx < 0 ? w * 0.5f : fx, fy < 0 ? h * 0.87f : fy, holeRadius,
                Path.Direction.CW);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        // getDrawingTime() is the frame's own time, so each step is even.
        float s = (getDrawingTime() - start) / 1000f - DELAY;
        if (s < 0) {
            postInvalidateDelayed((long) (-s * 1000));
            return;
        }
        float p = (float) Math.pow(Math.min(s / SPREAD, 1f), 1.25);
        int w = getWidth();
        int h = getHeight();
        float d = (float) Math.hypot(w, h);

        canvas.clipOutPath(hole);
        if (p >= 1f) {
            canvas.drawColor(Color.BLACK);
            return;
        }
        blob(canvas, blobs[0], 0, 0, p * d * 1.35f);
        if (p > 0.18f) blob(canvas, blobs[1], w, h * 0.62f, (p - 0.18f) * d * 0.75f);
        if (p > 0.4f) blob(canvas, blobs[2], w * 0.15f, h, (p - 0.4f) * d * 0.9f);

        if (s > SPREAD * 0.25f) {
            linePaint.setColor(Color.argb(180, 0, 255, 120));
            canvas.drawRect(w * 0.71f, 0, w * 0.71f + 4, h, linePaint);
        }
        if (s > SPREAD * 0.5f) {
            linePaint.setColor(Color.argb(150, 255, 0, 200));
            canvas.drawRect(w * 0.78f, 0, w * 0.78f + 3, h, linePaint);
        }
        postInvalidateOnAnimation();
    }

    private void blob(Canvas c, Path shape, float cx, float cy, float r) {
        c.save();
        c.translate(cx, cy);
        c.scale(r, r);
        c.drawPath(shape, paint);
        c.restore();
    }

    /** Built once at a large size, then scaled down to radius 1. */
    private static Path unitBlob(double seed) {
        Path path = new Path();
        for (int i = 0; i <= 360; i++) {
            double a = i / 360.0 * Math.PI * 2;
            double k = 1 + 0.16 * Math.sin(a * 3 + seed) + 0.09 * Math.sin(a * 7 + seed * 2)
                    + 0.04 * Math.sin(a * 17 + seed * 5);
            float x = (float) (Math.cos(a) * k);
            float y = (float) (Math.sin(a) * k);
            if (i == 0) path.moveTo(x, y);
            else path.lineTo(x, y);
        }
        path.close();
        return path;
    }
}
