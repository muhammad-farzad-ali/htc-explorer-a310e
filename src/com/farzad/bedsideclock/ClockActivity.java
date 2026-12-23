package com.farzad.bedsideclock;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Fullscreen bedside clock. Keeps the screen on and shows over the lock screen.
 * Tap the clock to reveal brightness controls; Home or Back leaves the clock.
 */
public class ClockActivity extends Activity {
    private static final int BRIGHTNESS_STEP = 15;
    private static final int BRIGHTNESS_MIN = 5;
    private static final int CONTROLS_TIMEOUT_MS = 5000;

    private final Handler handler = new Handler();
    private static final String[] ROTATION_LABELS = {"360°", "90°", "180°", "270°"};

    private ClockView clockView;
    private LinearLayout controls;
    private TextView brightnessLabel;
    private TextView rotationLabel;
    private SharedPreferences prefs;
    private int brightness;
    private int rotationSteps;

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            clockView.updateTime();
            handler.postDelayed(this, 1000);
        }
    };

    private final Runnable hideControls = new Runnable() {
        @Override
        public void run() {
            controls.setVisibility(View.GONE);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                | WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN);
        setContentView(R.layout.activity_clock);

        clockView = (ClockView) findViewById(R.id.clock_view);
        controls = (LinearLayout) findViewById(R.id.controls);
        brightnessLabel = (TextView) findViewById(R.id.brightness_label);
        rotationLabel = (TextView) findViewById(R.id.rotation_label);

        prefs = getSharedPreferences("clock", MODE_PRIVATE);
        setRotation(prefs.getInt("rotation", 0), false);

        findViewById(R.id.btn_rotate).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setRotation(rotationSteps + 1, true);
                handler.removeCallbacks(hideControls);
                handler.postDelayed(hideControls, CONTROLS_TIMEOUT_MS);
            }
        });

        clockView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (controls.getVisibility() == View.VISIBLE) {
                    controls.setVisibility(View.GONE);
                } else {
                    controls.setVisibility(View.VISIBLE);
                    handler.removeCallbacks(hideControls);
                    handler.postDelayed(hideControls, CONTROLS_TIMEOUT_MS);
                }
            }
        });

        findViewById(R.id.btn_dim).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changeBrightness(-BRIGHTNESS_STEP);
            }
        });
        findViewById(R.id.btn_bright).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changeBrightness(BRIGHTNESS_STEP);
            }
        });

        putSystemSetting(Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL);
        brightness = Settings.System.getInt(getContentResolver(),
                Settings.System.SCREEN_BRIGHTNESS, 100);
        brightness = Math.max(BRIGHTNESS_MIN, Math.min(255, brightness));
        applyBrightness();
    }

    private void setRotation(int steps, boolean persist) {
        rotationSteps = ((steps % 4) + 4) % 4;
        clockView.setRotationSteps(rotationSteps);
        String label = ROTATION_LABELS[rotationSteps];
        rotationLabel.setText(label);
        if (persist) {
            prefs.edit().putInt("rotation", rotationSteps).commit();
            Toast.makeText(this, label, Toast.LENGTH_SHORT).show();
        }
    }

    private void changeBrightness(int delta) {
        brightness = Math.max(BRIGHTNESS_MIN, Math.min(255, brightness + delta));
        putSystemSetting(Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL);
        putSystemSetting(Settings.System.SCREEN_BRIGHTNESS, brightness);
        applyBrightness();
        handler.removeCallbacks(hideControls);
        handler.postDelayed(hideControls, CONTROLS_TIMEOUT_MS);
    }

    /** Writing Settings.System needs WRITE_SETTINGS; on newer Android it may be denied. */
    private void putSystemSetting(String name, int value) {
        try {
            Settings.System.putInt(getContentResolver(), name, value);
        } catch (SecurityException ignored) {
            // The window brightness override still works without the setting.
        }
    }

    private void applyBrightness() {
        WindowManager.LayoutParams lp = getWindow().getAttributes();
        lp.screenBrightness = brightness / 255f;
        getWindow().setAttributes(lp);
        brightnessLabel.setText(String.valueOf(brightness));
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.post(tick);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(tick);
        handler.removeCallbacks(hideControls);
    }
}
