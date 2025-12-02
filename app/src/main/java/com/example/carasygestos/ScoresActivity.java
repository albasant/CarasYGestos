package com.example.carasygestos;

import android.content.Intent; // <--- NUEVO
import android.media.MediaPlayer;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class ScoresActivity extends AppCompatActivity {

    private MediaPlayer mpButton;
    private static final int SCORE_COUNT = 10;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // --- Inicialización de MediaPlayer ---
        try {
            mpButton = MediaPlayer.create(this, R.raw.boton);
        } catch (Exception e) {
            Log.e("SOUND", "Error initializing MediaPlayers: " + e.getMessage());
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scores);

        // Eliminamos la referencia a btnBack. Ahora solo usamos btnBackHome.
        Button btnBackHome = findViewById(R.id.btnBackHome); // ID de tu botón "Inicio" en el XML

        btnBackHome.setOnClickListener(v -> { // <--- LÓGICA MODIFICADA: Ahora va al menú principal.
            playButton();
            Intent intent = new Intent(ScoresActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        ListView listView = findViewById(R.id.listScores);

        // ... (Resto de la lógica de carga de puntuaciones) ...

        ScoreDatabaseHelper db = new ScoreDatabaseHelper(this);
        ArrayList<ScoreDatabaseHelper.ScoreModel> top = db.getTopScores(SCORE_COUNT);

        ArrayList<String> list = new ArrayList<>();
        for (int i = 0; i < SCORE_COUNT; i++) {
            if (i < top.size()) {
                ScoreDatabaseHelper.ScoreModel s = top.get(i);
                list.add((i + 1) + ". " + s.name + " - " + s.score);
            } else {
                list.add((i + 1) + ". --- - 0");
            }
        }

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, list);

        listView.setAdapter(adapter);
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
        if (mpButton != null) {
            mpButton.release();
            mpButton = null;
        }
    }
}