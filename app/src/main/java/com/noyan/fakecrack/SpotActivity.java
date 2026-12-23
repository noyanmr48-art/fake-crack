package com.noyan.fakecrack;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

/** The user taps where the fingerprint icon is; that spot is never covered. */
public class SpotActivity extends Activity {
    @SuppressWarnings("deprecation")
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
        TextView text = new TextView(this);
        text.setText("Tap exactly where the fingerprint icon appears");
        text.setTextSize(20);
        text.setTextColor(Color.WHITE);
        text.setBackgroundColor(Color.BLACK);
        text.setGravity(Gravity.CENTER);
        text.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        text.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_UP) {
                getSharedPreferences("crack", MODE_PRIVATE).edit()
                        .putFloat("fx", e.getRawX())
                        .putFloat("fy", e.getRawY())
                        .apply();
                Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
                finish();
            }
            return true;
        });
        setContentView(text);
    }
}
