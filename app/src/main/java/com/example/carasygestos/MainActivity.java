package com.example.carasygestos;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private MediaPlayer mpButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // --- Inicialización de MediaPlayer ---
        try {
            mpButton = MediaPlayer.create(this, R.raw.boton);
        } catch (Exception e) {
            Log.e("SOUND", "Error initializing MediaPlayers: " + e.getMessage());
        }
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnSingle = findViewById(R.id.btnSingle);
        Button btnMulti = findViewById(R.id.btnMulti);
        Button btnScores = findViewById(R.id.btnScores);
        Button btnInstructions = findViewById(R.id.btnInstructions);

        btnSingle.setOnClickListener(v -> {
            playButton();
            startActivity(new Intent(MainActivity.this, SensorCheckActivity.class));
        });
        btnMulti.setOnClickListener(v -> {
            playButton();
            startActivity(new Intent(MainActivity.this, MultiPlayerActivity.class));
        });
        btnScores.setOnClickListener(v -> {
            playButton();
            startActivity(new Intent(MainActivity.this, ScoresActivity.class));
        });
        btnInstructions.setOnClickListener(v -> {
            playButton();
            startActivity(new Intent(MainActivity.this, InstructionsActivity.class));
        });
    }

    private void playButton() {
        if (mpButton != null) {
            mpButton.seekTo(0);
            mpButton.start();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // --- Liberación de MediaPlayer ---
        if (mpButton != null) {
            mpButton.release();
            mpButton = null;
        }
    }
}