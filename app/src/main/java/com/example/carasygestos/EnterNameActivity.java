package com.example.carasygestos;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class EnterNameActivity extends AppCompatActivity {

    private MediaPlayer mpButton;
    private EditText etPlayerName;
    private int finalScore;
    private ScoreDatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // --- Inicialización de MediaPlayer ---
        try {
            mpButton = MediaPlayer.create(this, R.raw.boton);
        } catch (Exception e) {
            Log.e("SOUND", "Error initializing MediaPlayers: " + e.getMessage());
        }
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_enter_name);

        etPlayerName = findViewById(R.id.etPlayerName);
        Button btnSave = findViewById(R.id.btnSaveName);

        db = new ScoreDatabaseHelper(this);

        finalScore = getIntent().getIntExtra("score", 0);

        btnSave.setOnClickListener(v -> {
            playButton(); // <--- Llamada al sonido
            saveScore();
        });
    }

    private void saveScore() {
        String name = etPlayerName.getText().toString().trim();
        if (name.isEmpty()) {
            Toast.makeText(this, "Escribe tu nombre", Toast.LENGTH_SHORT).show();
            return;
        }

        db.insertScore(name, finalScore);
        Toast.makeText(this, "¡Puntuación guardada!", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(EnterNameActivity.this, ScoresActivity.class);
        startActivity(intent);
        finish();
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
        // no close necessary, SQLiteOpenHelper handles it
    }
}