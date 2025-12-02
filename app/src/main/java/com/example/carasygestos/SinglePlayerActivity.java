package com.example.carasygestos;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

public class SinglePlayerActivity extends AppCompatActivity {

    private MediaPlayer mpButton, mpSuccess, mpGameOver, mpTimer;

    private static final long GAME_DURATION_MS = 30000;
    private static final int SCORE_COUNT = 10;

    private TextView tvTimer, tvScore;
    private EditText etAnswer;
    private Button btnCheck, btnBack;
    private ImageView imageView;

    private int score = 0;
    private CountDownTimer timer;

    private final Card[] ALL_CARDS = {
            // --- Cartas Originales (Aseguradas) ---
            new Card(R.drawable.bailar, "bailar"),
            new Card(R.drawable.baseball, "baseball"),
            new Card(R.drawable.box, "box"),
            new Card(R.drawable.futbol, "futbol"),
            new Card(R.drawable.lampara, "lampara"),
            new Card(R.drawable.foco, "foco"),
            new Card(R.drawable.cancha, "cancha"),
            new Card(R.drawable.ciclismo, "ciclismo"),
            new Card(R.drawable.correr, "correr"),
            new Card(R.drawable.escalar, "escalar"),
            new Card(R.drawable.esquiar, "esquiar"),
            new Card(R.drawable.estirar, "estirar"),
            new Card(R.drawable.gimnasio, "gimnasio"),
            new Card(R.drawable.golf, "golf"),
            new Card(R.drawable.moto, "motociclismo"), // Originalmente 'moto'
            new Card(R.drawable.nadar, "natacion"),    // Originalmente 'nadar'
            new Card(R.drawable.padel, "padel"),
            new Card(R.drawable.patinar, "patinaje"),  // Originalmente 'patinar'
            new Card(R.drawable.pesas, "pesas"),
            new Card(R.drawable.pieza, "pieza"),
            new Card(R.drawable.plato, "plato"),
            new Card(R.drawable.polo, "polo"),
            new Card(R.drawable.salto, "salto"),
            new Card(R.drawable.silla, "silla"),
            new Card(R.drawable.skate, "skateboard"), // Originalmente 'skate'
            new Card(R.drawable.sujetador, "sujetador"),
            new Card(R.drawable.volley, "volleybol"), // Originalmente 'volley'
            new Card(R.drawable.yoga, "yoga"),
            new Card(R.drawable.vaso, "vaso"),
            new Card(R.drawable.tirar, "tiro"), // Originalmente 'tirar'
            new Card(R.drawable.teclado, "teclado"),
            new Card(R.drawable.tennis, "tennis"),

            // --- Nuevas Cartas Añadidas (animales, objetos, deportes) ---
            new Card(R.drawable.laptop, "laptop"),
            new Card(R.drawable.lemur, "lemur"),
            new Card(R.drawable.leon, "leon"),
            new Card(R.drawable.leopardo, "leopardo"),
            new Card(R.drawable.libro, "libro"),
            new Card(R.drawable.mariachi, "mariachi"),
            new Card(R.drawable.mariposa, "mariposa"),
            new Card(R.drawable.oso, "oso"),
            new Card(R.drawable.pajaro, "pajaro"),
            new Card(R.drawable.panda, "panda"),
            new Card(R.drawable.peluche, "peluche"),
            new Card(R.drawable.perro, "perro"),
            new Card(R.drawable.pesa, "pesa"),
            new Card(R.drawable.pez, "pez"),
            new Card(R.drawable.pinguino, "pinguino"),
            new Card(R.drawable.skateboard, "skateboard"), // Ya estaba, pero se asegura si es archivo diferente a 'skate'
            new Card(R.drawable.snowboard, "snowboard"),
            new Card(R.drawable.sombrero, "sombrero"),
            new Card(R.drawable.surf, "surf"),
            new Card(R.drawable.surfear, "surfear"),
            new Card(R.drawable.tablet, "tablet"),
            new Card(R.drawable.telefono, "telefono"),
            new Card(R.drawable.television, "television"),
            new Card(R.drawable.tiburon, "tiburon"),
            new Card(R.drawable.tigre, "tigre"),
            new Card(R.drawable.tortuga, "tortuga"),
            new Card(R.drawable.tren, "tren"),
            new Card(R.drawable.tucan, "tucan"),
            new Card(R.drawable.vaca, "vaca"),
            new Card(R.drawable.venado, "venado"),
            new Card(R.drawable.zorro, "zorro"),
            new Card(R.drawable.buho, "buho"),
            new Card(R.drawable.camion, "camion"),
            new Card(R.drawable.camioneta, "camioneta"),
            new Card(R.drawable.casco, "casco"),
            new Card(R.drawable.cebra, "cebra"),
            new Card(R.drawable.coche, "coche"),
            new Card(R.drawable.conejo, "conejo"),
            new Card(R.drawable.dado, "dado"),
            new Card(R.drawable.escudo, "escudo"),
            new Card(R.drawable.espada, "espada"),
            new Card(R.drawable.frasco, "frasco"),
            new Card(R.drawable.gato, "gato"),
            new Card(R.drawable.gaviota, "gaviota"),
            new Card(R.drawable.gorra, "gorra")
    };

    private ArrayList<Card> availableCards;
    private Card currentCard;

    private Random random = new Random();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_singleplayer);

        mpButton = MediaPlayer.create(this, R.raw.boton);
        mpSuccess = MediaPlayer.create(this, R.raw.success);
        mpGameOver = MediaPlayer.create(this, R.raw.gameover);
        mpTimer = MediaPlayer.create(this, R.raw.timer);
        mpTimer.setLooping(true);

        tvTimer = findViewById(R.id.tvTimer);
        tvScore = findViewById(R.id.tvScore);
        etAnswer = findViewById(R.id.etAnswer);
        btnCheck = findViewById(R.id.btnCheck);
        btnBack = findViewById(R.id.btnBackSingle);
        imageView = findViewById(R.id.imageViewCard);

        btnBack.setOnClickListener(v -> {
            playButton();
            finish();
        });

        btnCheck.setOnClickListener(v -> {
            playButton();
            validateAnswer();
        });

        startGame();
    }

    private void playButton() {
        if (mpButton != null) mpButton.start();
    }

    private void startGame() {
        score = 0;
        tvScore.setText("Puntuación: " + score);
        availableCards = new ArrayList<>(Arrays.asList(ALL_CARDS));

        loadNewImage();
        startTimer();
    }

    private void loadNewImage() {
        if (availableCards.isEmpty()) {
            if (timer != null) timer.cancel();
            endGame();
            return;
        }

        int randomIndex = random.nextInt(availableCards.size());
        currentCard = availableCards.get(randomIndex);
        imageView.setImageResource(currentCard.imageId);
        availableCards.remove(randomIndex);
    }

    private void validateAnswer() {
        String userInput = etAnswer.getText().toString().trim().toLowerCase();

        if (userInput.isEmpty()) {
            Toast.makeText(this, "Escribe una respuesta", Toast.LENGTH_SHORT).show();
            return;
        }

        if (userInput.equals(currentCard.answer)) {
            score++;
            tvScore.setText("Puntuación: " + score);
            mpSuccess.start();
            Toast.makeText(this, "¡Correcto!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "¡Incorrecto! Era: " + currentCard.answer, Toast.LENGTH_SHORT).show();
        }

        etAnswer.setText("");
        loadNewImage();
    }

    private void startTimer() {
        mpTimer.start();

        timer = new CountDownTimer(GAME_DURATION_MS, 1000) {
            @Override
            public void onTick(long ms) {
                tvTimer.setText("Tiempo: " + (ms / 1000));
            }

            @Override
            public void onFinish() {
                tvTimer.setText("Tiempo: 0");
                mpTimer.pause();
                mpGameOver.start();
                endGame();
            }
        }.start();
    }

    private void endGame() {
        Toast.makeText(this, "¡Fin del juego!", Toast.LENGTH_LONG).show();

        ScoreDatabaseHelper db = new ScoreDatabaseHelper(SinglePlayerActivity.this);
        if (isHighScore(score, db)) {
            Intent intent = new Intent(SinglePlayerActivity.this, EnterNameActivity.class);
            intent.putExtra("score", score);
            startActivity(intent);
        } else {
            Toast.makeText(this, "No entraste al Top 10", Toast.LENGTH_LONG).show();
        }

        finish();
    }

    private boolean isHighScore(int currentScore, ScoreDatabaseHelper db) {
        ArrayList<ScoreDatabaseHelper.ScoreModel> top = db.getTopScores(SCORE_COUNT);
        if (top.size() < SCORE_COUNT) return true;

        int lowest = top.get(top.size() - 1).score;
        return currentScore > lowest;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) timer.cancel();

        if (mpButton != null) mpButton.release();
        if (mpSuccess != null) mpSuccess.release();
        if (mpGameOver != null) mpGameOver.release();
        if (mpTimer != null) {
            mpTimer.stop();
            mpTimer.release();
        }
    }

    private static class Card {
        final int imageId;
        final String answer;

        Card(int imageId, String answer) {
            this.imageId = imageId;
            this.answer = answer;
        }
    }
}
