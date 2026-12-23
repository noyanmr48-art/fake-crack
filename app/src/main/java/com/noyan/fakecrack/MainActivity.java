package com.noyan.fakecrack;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(60, 60, 60, 60);

        Button start = new Button(this);
        start.setText("START");
        start.setOnClickListener(v -> {
            if (CrackService.instance == null) {
                Toast.makeText(this, "Turn ON \"Fake Crack\" in Accessibility, then press START",
                        Toast.LENGTH_LONG).show();
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
                return;
            }
            CrackService.instance.start();
            moveTaskToBack(true);
        });

        Button stop = new Button(this);
        stop.setText("STOP");
        stop.setOnClickListener(v -> {
            if (CrackService.instance != null) CrackService.instance.stop();
        });

        Button spot = new Button(this);
        spot.setText("SET FINGERPRINT SPOT");
        spot.setOnClickListener(v -> startActivity(new Intent(this, SpotActivity.class)));

        box.addView(spot);
        box.addView(start);
        box.addView(stop);
        setContentView(box);
    }
}
