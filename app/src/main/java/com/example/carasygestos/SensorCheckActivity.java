package com.example.carasygestos;

import android.content.Intent;
import android.graphics.Rect;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class SensorCheckActivity extends AppCompatActivity implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor accelerometer;

    private ImageView ivSphere;
    private View targetBox;
    private TextView tvHint;
    private Button btnCancel;

    private float posX, posY;
    private float centerX, centerY; // center of play area
    private float sphereHalfWidth, sphereHalfHeight;

    private Rect targetRect = new Rect();

    // smoothing
    private float velocityX = 0f;
    private float velocityY = 0f;

    private Handler handler = new Handler();
    private boolean isInside = false;
    private long insideSince = 0;

    // require to be inside for this many milliseconds
    private static final long REQUIRED_INSIDE_MS = 800;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sensor_check);

        ivSphere = findViewById(R.id.ivSphere);
        targetBox = findViewById(R.id.targetBox);
        tvHint = findViewById(R.id.tvHint);
        btnCancel = findViewById(R.id.btnCancelSensor);

        btnCancel.setOnClickListener(v -> finish());

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }

        // wait until layout done to get positions and sizes
        final View root = findViewById(R.id.sensor_root);
        root.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override public void onGlobalLayout() {
                root.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                // initial sphere center is center of play area
                int[] playLoc = new int[2];
                ivSphere.getRootView().getLocationOnScreen(playLoc);

                sphereHalfWidth = ivSphere.getWidth() / 2f;
                sphereHalfHeight = ivSphere.getHeight() / 2f;

                // position sphere at center of screen (approximately)
                posX = root.getWidth() / 2f - sphereHalfWidth;
                posY = root.getHeight() / 2f - sphereHalfHeight;
                ivSphere.setX(posX);
                ivSphere.setY(posY);

                // compute target rect in screen coordinates
                int[] tLoc = new int[2];
                targetBox.getLocationOnScreen(tLoc);
                int left = tLoc[0];
                int top = tLoc[1];
                int right = left + targetBox.getWidth();
                int bottom = top + targetBox.getHeight();
                targetRect.set(left, top, right, bottom);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME);
        } else {
            Toast.makeText(this, "Acelerómetro no disponible", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    // SENSOR
    @Override
    public void onSensorChanged(SensorEvent event) {
        // event.values[0] -> x (left/right), [1] -> y (up/down)
        float ax = event.values[0];
        float ay = event.values[1];

        // simple physics: accelerate velocity inversely to sensor axis
        velocityX = velocityX * 0.8f - ax * 1.2f;
        velocityY = velocityY * 0.8f + ay * 1.2f;

        posX += velocityX;
        posY += velocityY;

        // keep within screen
        View root = findViewById(R.id.sensor_root);
        float maxX = root.getWidth() - ivSphere.getWidth();
        float maxY = root.getHeight() - ivSphere.getHeight();
        if (posX < 0) { posX = 0; velocityX = 0; }
        if (posY < 0) { posY = 0; velocityY = 0; }
        if (posX > maxX) { posX = maxX; velocityX = 0; }
        if (posY > maxY) { posY = maxY; velocityY = 0; }

        ivSphere.setX(posX);
        ivSphere.setY(posY);

        // check intersection: sphere center point
        int[] sphereLoc = new int[2];
        ivSphere.getLocationOnScreen(sphereLoc);
        float centerScreenX = sphereLoc[0] + sphereHalfWidth;
        float centerScreenY = sphereLoc[1] + sphereHalfHeight;

        if (targetRect.contains((int)centerScreenX, (int)centerScreenY)) {
            if (!isInside) {
                isInside = true;
                insideSince = System.currentTimeMillis();
                tvHint.setText("¡Sostén ahí...!");
                // visual feedback
                targetBox.setAlpha(1f);
            } else {
                long now = System.currentTimeMillis();
                if (now - insideSince >= REQUIRED_INSIDE_MS) {
                    // success!
                    onSuccess();
                }
            }
        } else {
            if (isInside) {
                isInside = false;
                tvHint.setText("Mueve el celular suavemente hasta que la esfera quede dentro");
                targetBox.setAlpha(0.9f);
            }
        }
    }

    private void onSuccess() {
        // small feedback then start SinglePlayerActivity
        tvHint.setText("¡Listo! Iniciando juego...");
        sensorManager.unregisterListener(this);
        handler.postDelayed(() -> {
            Intent i = new Intent(SensorCheckActivity.this, SinglePlayerActivity.class);
            startActivity(i);
            finish();
        }, 350);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) { /* no-op */ }
}
