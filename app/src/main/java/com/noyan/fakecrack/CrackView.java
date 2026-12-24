package com.noyan.fakecrack;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.view.View;

/**
 * Draws a black band from the top and another from the bottom, each growing to about
 * half an inch, with a jagged (not straight) inner edge, like a torn strip of paper.
 */
public class CrackView extends View {
    private static final float DELAY = 5f;    // seconds before it starts
    private static final float SPREAD = 20f;  // seconds to reach full height

    private final long start = SystemClock.uptimeMillis();
    private final Paint paint = new Paint();
    private final Path top = new Path();
    private final Path bottom = new Path();
    private final float maxBand; // half an inch, in pixels

    public CrackView(Context context) {
        super(context);
        paint.setColor(Color.BLACK);
        DisplayMetrics dm = context.getResources().getDisplayMetrics();
        maxBand = 0.5f * dm.ydpi;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float s = (getDrawingTime() - start) / 1000f - DELAY;
        if (s < 0) {
            postInvalidateDelayed((long) (-s * 1000));
            return;
        }
        float p = (float) Math.pow(Math.min(s / SPREAD, 1f), 1.25);
        int w = getWidth();
        float h = p * maxBand;

        jaggedBand(top, w, h, 0f, 1, 1.0);
        jaggedBand(bottom, w, h, getHeight(), -1, 7.0);
        canvas.drawPath(top, paint);
        canvas.drawPath(bottom, paint);

        if (p < 1f) {
            postInvalidateOnAnimation();
        }
    }

    /** edgeY from top: the band fills [0,edgeY]; from bottom: fills [edgeY,height]. */
    private void jaggedBand(Path path, int w, float h, float baseY, int dir, double seed) {
        path.reset();
        path.moveTo(0, baseY);
        int steps = 48;
        for (int i = 0; i <= steps; i++) {
            float x = w * i / (float) steps;
            double t = i / (float) steps * Math.PI * 2;
            float jag = (float) (0.22 * Math.sin(t * 3 + seed)
                    + 0.14 * Math.sin(t * 7 + seed * 2)
                    + 0.08 * Math.sin(t * 17 + seed * 5));
            float edgeY = baseY + dir * h * (1 + jag);
            path.lineTo(x, edgeY);
        }
        path.lineTo(w, baseY);
        path.close();
    }
}
