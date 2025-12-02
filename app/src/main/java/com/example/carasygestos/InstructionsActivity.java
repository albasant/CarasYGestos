package com.example.carasygestos;

import android.content.Intent; // <--- NUEVO
import android.media.MediaPlayer;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class InstructionsActivity extends AppCompatActivity {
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
        setContentView(R.layout.activity_instructions);

        // Se mantiene el ID del botón que ahora se usará como ÚNICO botón de navegación
        Button btnBackHomeFromInstructions = findViewById(R.id.btnBackHomeFromInstructions);

        btnBackHomeFromInstructions.setOnClickListener(v -> {
            playButton(); // <--- Llamada al sonido
            // Lógica para volver al menú principal
            Intent intent = new Intent(InstructionsActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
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