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
 * Draws an ink stain that spreads from the screen corners until the whole screen
 * is black, except a strip left clear at the top (with a jagged, torn-paper edge
 * so the cut looks natural) and a plain strip left clear at the bottom.
 */
public class CrackView extends View {
    private static final float DELAY = 5f;   // seconds before it starts
    private static final float SPREAD = 20f; // seconds to cover the screen

    private final long start = SystemClock.uptimeMillis();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path blobPath = new Path();
    private final Path topClear = new Path();
    private final Path bottomClear = new Path();
    private final float topBand;    // kept clear near the clock, jagged edge
    private final float bottomBand; // kept clear near the bottom, straight edge

    public CrackView(Context context) {
        super(context);
        DisplayMetrics dm = context.getResources().getDisplayMetrics();
        topBand = 0.75f * dm.ydpi;
        bottomBand = 0.5f * dm.ydpi;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        topClear.reset();
        topClear.moveTo(0, 0);
        int steps = 48;
        for (int i = 0; i <= steps; i++) {
            float x = w * i / (float) steps;
            double t = i / (float) steps * Math.PI * 2;
            float jag = (float) (0.3 * Math.sin(t * 3 + 2.4)
                    + 0.18 * Math.sin(t * 8 + 1.1)
                    + 0.09 * Math.sin(t * 19 + 5.0));
            topClear.lineTo(x, topBand * (1 + jag));
        }
        topClear.lineTo(w, 0);
        topClear.close();

        bottomClear.reset();
        bottomClear.addRect(0, h - bottomBand, w, h, Path.Direction.CW);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.clipOutPath(topClear);
        canvas.clipOutPath(bottomClear);

        float s = (getDrawingTime() - start) / 1000f - DELAY;
        if (s < 0) {
            postInvalidateDelayed((long) (-s * 1000));
            return;
        }
        float p = (float) Math.pow(Math.min(s / SPREAD, 1f), 1.25);
        int w = getWidth();
        int h = getHeight();
        float d = (float) Math.hypot(w, h);

        if (p >= 1f) {
            canvas.drawColor(Color.BLACK);
            return;
        }
        paint.setColor(Color.BLACK);
        blob(canvas, 0, 0, p * d * 1.35f, 1.3);
        if (p > 0.18f) blob(canvas, w, h * 0.62f, (p - 0.18f) * d * 0.75f, 4.1);
        if (p > 0.4f) blob(canvas, w * 0.15f, h, (p - 0.4f) * d * 0.9f, 2.2);

        postInvalidateOnAnimation();
    }

    private void blob(Canvas c, float cx, float cy, float r, double seed) {
        blobPath.reset();
        for (int i = 0; i <= 360; i++) {
            double a = i / 360.0 * Math.PI * 2;
            double k = 1 + 0.16 * Math.sin(a * 3 + seed) + 0.09 * Math.sin(a * 7 + seed * 2)
                    + 0.04 * Math.sin(a * 17 + seed * 5);
            float x = cx + (float) (Math.cos(a) * r * k);
            float y = cy + (float) (Math.sin(a) * r * k);
            if (i == 0) blobPath.moveTo(x, y);
            else blobPath.lineTo(x, y);
        }
        blobPath.close();
        c.drawPath(blobPath, paint);
    }
}
