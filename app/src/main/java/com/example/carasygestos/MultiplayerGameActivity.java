package com.example.carasygestos;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;

public class MultiplayerGameActivity extends AppCompatActivity {

    private static final String TAG = "MPDEBUG";
    private static final long CARD_MS = 20_000L;
    private static final long ROUND_MS = 100_000L;

    // --- MediaPlayers ---
    private MediaPlayer mpButton, mpSuccess, mpGameOver, mpTimer;

    // tvCardWord añadido
    private TextView tvSessionId, tvTurn, tvCardIdx, tvTimerCard, tvTimerRound, tvScoreA, tvScoreB, tvCardWord;
    private ImageView ivCard;
    private Button btnPalomita, btnChooseOrder, btnStartTurn, btnBackHomeMP;

    private String sessionId;
    private boolean amHost = false;
    private String myRole;

    private FirebaseDatabase database;
    private DatabaseReference sessionRef;

    private SessionState stateLocal = new SessionState();

    private CountDownTimer cardTimer;
    private CountDownTimer roundTimer;

    private ValueEventListener sessionListener;

    // Lista de cartas extendida (91 cartas)
    private final Card[] ALL_CARDS = {
            new Card(R.drawable.aguila, "aguila"),
            new Card(R.drawable.ardilla, "ardilla"),
            new Card(R.drawable.audifonos, "audifonos"),
            new Card(R.drawable.avion, "avion"),
            new Card(R.drawable.bailar, "bailar"),
            new Card(R.drawable.ballena, "ballena"),
            new Card(R.drawable.baseball, "baseball"),
            new Card(R.drawable.basquet, "basquet"),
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
            new Card(R.drawable.moto, "motociclismo"),
            new Card(R.drawable.nadar, "natacion"),
            new Card(R.drawable.padel, "padel"),
            new Card(R.drawable.patinar, "patinaje"),
            new Card(R.drawable.pesas, "pesas"),
            new Card(R.drawable.pieza, "pieza"),
            new Card(R.drawable.plato, "plato"),
            new Card(R.drawable.polo, "polo"),
            new Card(R.drawable.salto, "salto"),
            new Card(R.drawable.silla, "silla"),
            new Card(R.drawable.skate, "skateboard"),
            new Card(R.drawable.sujetador, "sujetador"),
            new Card(R.drawable.volley, "volleybol"),
            new Card(R.drawable.yoga, "yoga"),
            new Card(R.drawable.vaso, "vaso"),
            new Card(R.drawable.tirar, "tiro"),
            new Card(R.drawable.teclado, "teclado"),
            new Card(R.drawable.tennis, "tennis"),

            // --- Nuevas Cartas Añadidas ---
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
            new Card(R.drawable.skateboard, "skateboard"),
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // --- Inicialización de MediaPlayers ---
        try {
            mpButton = MediaPlayer.create(this, R.raw.boton);
            mpSuccess = MediaPlayer.create(this, R.raw.success);
            mpGameOver = MediaPlayer.create(this, R.raw.gameover);
            if (mpTimer != null) mpTimer.setLooping(true);
        } catch (Exception e) {
            Log.e(TAG, "Error inicializando MediaPlayers: " + e.getMessage());
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_multiplayer_game);

        tvSessionId = findViewById(R.id.tvSessionId);
        tvTurn = findViewById(R.id.tvTurnInfo);
        tvCardIdx = findViewById(R.id.tvCardIdx);
        tvTimerCard = findViewById(R.id.tvTimerCard);
        tvTimerRound = findViewById(R.id.tvTimerRound);
        tvScoreA = findViewById(R.id.tvScoreA);
        tvScoreB = findViewById(R.id.tvScoreB);
        ivCard = findViewById(R.id.ivCardMulti);
        // NUEVO: Inicializar el TextView para la palabra
        tvCardWord = findViewById(R.id.tvCardWord);
        btnPalomita = findViewById(R.id.btnPalomita);
        btnChooseOrder = findViewById(R.id.btnChooseOrder);
        btnStartTurn = findViewById(R.id.btnStartTurn);
        btnBackHomeMP = findViewById(R.id.btnBackHomeMP);

        database = FirebaseDatabase.getInstance();

        String mode = getIntent().getStringExtra("mode");
        sessionId = getIntent().getStringExtra("sessionId");

        if (mode != null && mode.equals("host")) {
            amHost = true;
            myRole = "A";
        } else {
            amHost = false;
            myRole = "B";
        }

        if (sessionId == null || sessionId.isEmpty()) {
            Toast.makeText(this, "No hay sessionId", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        tvSessionId.setText("Sesión: " + sessionId);
        sessionRef = database.getReference("sessions").child(sessionId);

        btnPalomita.setOnClickListener(v -> {
            playButton();
            onPalomitaPressed();
        });
        btnChooseOrder.setOnClickListener(v -> {
            playButton();
            onChooseOrderClicked();
        });
        btnStartTurn.setOnClickListener(v -> {
            playButton();
            onStartTurnClicked();
        });

        btnBackHomeMP.setOnClickListener(v -> {
            playButton();
            cancelTimers();
            Intent intent = new Intent(MultiplayerGameActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });


        // Si entras como guest, intentamos asegurar guest (por seguridad)
        if (!amHost) {
            sessionRef.child("guest").get().addOnSuccessListener(snapshot -> {
                if (!snapshot.exists() || snapshot.getValue() == null) {
                    sessionRef.child("guest").setValue("GUEST");
                    Log.d(TAG, "Guest marcado en DB");
                } else {
                    Log.d(TAG, "Guest ya existe en DB");
                }
            }).addOnFailureListener(e -> Log.w(TAG, "No pude confirmar guest: " + e.getMessage()));
        }

        setupListener();
    }

    // Método para sonidos
    private void playButton() {
        if (mpButton != null) mpButton.start();
    }


    private void setupListener() {
        sessionListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                SessionState s = snapshot.getValue(SessionState.class);
                if (s == null) {
                    Log.w(TAG, "SessionState es nulo (snapshot vacío)");
                    return;
                }
                // Manejo de sonido de Game Over
                if ("finished".equals(s.state) && !"finished".equals(stateLocal.state)) {
                    cancelTimers();
                    if (mpGameOver != null) mpGameOver.start();
                }

                stateLocal = s;
                runOnUiThread(() -> {
                    syncUI();
                    handleState();
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "DB err: " + error.getMessage());
            }
        };
        sessionRef.addValueEventListener(sessionListener);
    }

    private void syncUI() {
        tvTurn.setText("Turno: " + (stateLocal.currentTurn != null && stateLocal.currentTurn.equals("A") ? "Equipo A" : "Equipo B"));
        tvScoreA.setText("A: " + stateLocal.scoreA);
        tvScoreB.setText("B: " + stateLocal.scoreB);
        tvCardIdx.setText("Carta: " + (stateLocal.currentCardIdx + 1) + "/5");

        int cardResIndex = getCurrentCardIndex();
        String cardName = "";

        if (cardResIndex >= 0 && cardResIndex < ALL_CARDS.length) {
            ivCard.setImageResource(ALL_CARDS[cardResIndex].imageId);
            cardName = ALL_CARDS[cardResIndex].answer.toUpperCase();
        } else {
            ivCard.setImageResource(android.R.color.transparent);
            cardName = "--";
        }

        // MOSTRAR LA PALABRA DE LA CARTA
        tvCardWord.setText(cardName);

        boolean myTurnNow = stateLocal.state != null && stateLocal.state.equals("running") && stateLocal.currentTurn.equals(myRole);
        btnPalomita.setEnabled(myTurnNow);

        boolean canChooseOrder = stateLocal.state != null && stateLocal.state.equals("choosing_order") && !stateLocal.currentTurn.equals(myRole);
        btnChooseOrder.setEnabled(canChooseOrder);

        btnStartTurn.setEnabled(amHost && stateLocal.state != null && stateLocal.state.equals("choosing_order") && orderReadyForCurrentTurn());
    }

    private void handleState() {
        if (stateLocal.state != null && stateLocal.state.equals("running")) {
            startTimersUsingTimestamps();
        } else {
            cancelTimers();
            tvTimerCard.setText("Carta: --");
            tvTimerRound.setText("Ronda: --");
        }

        if (stateLocal.state != null && stateLocal.state.equals("finished")) {
            cancelTimers();
            Toast.makeText(this, "Ronda finalizada. A: " + stateLocal.scoreA + " B: " + stateLocal.scoreB, Toast.LENGTH_LONG).show();
        }
    }

    private int getCurrentCardIndex() {
        ArrayList<Integer> order;
        if (stateLocal.currentTurn != null && stateLocal.currentTurn.equals("A")) {
            order = (stateLocal.orderForA != null && !stateLocal.orderForA.isEmpty()) ? stateLocal.orderForA : stateLocal.cardsA;
        } else {
            order = (stateLocal.orderForB != null && !stateLocal.orderForB.isEmpty()) ? stateLocal.orderForB : stateLocal.cardsB;
        }

        if (order == null || stateLocal.currentCardIdx < 0 || stateLocal.currentCardIdx >= order.size()) return -1;
        return order.get(stateLocal.currentCardIdx);
    }

    private void onPalomitaPressed() {
        if (stateLocal == null || ! "running".equals(stateLocal.state)) return;
        if (!stateLocal.currentTurn.equals(myRole)) return;

        if (mpSuccess != null) mpSuccess.start();

        if (myRole.equals("A")) stateLocal.scoreA++;
        else stateLocal.scoreB++;

        stateLocal.currentCardIdx++;
        if (stateLocal.currentCardIdx >= 5) {
            if (stateLocal.currentTurn.equals("A")) {
                stateLocal.currentTurn = "B";
                stateLocal.currentCardIdx = 0;
                stateLocal.state = "choosing_order";
                stateLocal.cardEndTs = 0;
                stateLocal.roundEndTs = 0;
            } else {
                stateLocal.state = "finished";
            }
            sessionRef.setValue(stateLocal);
        } else {
            long now = System.currentTimeMillis();
            stateLocal.cardEndTs = now + CARD_MS;
            sessionRef.setValue(stateLocal);
        }
    }

    private void onChooseOrderClicked() {
        ArrayList<Integer> pool = stateLocal.currentTurn != null && stateLocal.currentTurn.equals("A") ? stateLocal.cardsA : stateLocal.cardsB;
        if (pool == null || pool.size() < 5) {
            Toast.makeText(this, "Aún no hay 5 cartas", Toast.LENGTH_SHORT).show();
            return;
        }
        ArrayList<Integer> order = new ArrayList<>(pool);
        Collections.shuffle(order);

        if (stateLocal.currentTurn != null && stateLocal.currentTurn.equals("A")) {
            sessionRef.child("orderForA").setValue(order);
        } else {
            sessionRef.child("orderForB").setValue(order);
        }
        Toast.makeText(this, "Orden enviado (aleatorio). Host debe iniciar turno.", Toast.LENGTH_SHORT).show();
    }

    private void onStartTurnClicked() {
        if (!amHost) return;
        if (stateLocal.currentTurn != null && stateLocal.currentTurn.equals("A") && (stateLocal.orderForA == null || stateLocal.orderForA.size() < 5)) {
            Toast.makeText(this, "Esperando orderForA", Toast.LENGTH_SHORT).show();
            return;
        }
        if (stateLocal.currentTurn != null && stateLocal.currentTurn.equals("B") && (stateLocal.orderForB == null || stateLocal.orderForB.size() < 5)) {
            Toast.makeText(this, "Esperando orderForB", Toast.LENGTH_SHORT).show();
            return;
        }
        long now = System.currentTimeMillis();
        stateLocal.state = "running";
        stateLocal.currentCardIdx = 0;
        stateLocal.cardEndTs = now + CARD_MS;
        stateLocal.roundEndTs = now + ROUND_MS;
        sessionRef.setValue(stateLocal);
    }

    private void startTimersUsingTimestamps() {
        cancelTimers();
        if (mpTimer != null && !mpTimer.isPlaying()) mpTimer.start();

        long now = System.currentTimeMillis();
        long cardMs = Math.max(0, stateLocal.cardEndTs - now);
        long roundMs = Math.max(0, stateLocal.roundEndTs - now);

        tvTimerCard.setText("Carta: " + (cardMs/1000) + "s");
        tvTimerRound.setText("Ronda: " + (roundMs/1000) + "s");

        roundTimer = new CountDownTimer(roundMs, 500) {
            @Override
            public void onTick(long millisUntilFinished) {
                tvTimerRound.setText("Ronda: " + (millisUntilFinished/1000) + "s");
            }

            @Override
            public void onFinish() {
                tvTimerRound.setText("Ronda: 0s");
                if (amHost) {
                    if (stateLocal.currentTurn.equals("A")) {
                        stateLocal.currentTurn = "B";
                        stateLocal.currentCardIdx = 0;
                        stateLocal.state = "choosing_order";
                        stateLocal.cardEndTs = 0;
                        stateLocal.roundEndTs = 0;
                        sessionRef.setValue(stateLocal);
                    } else {
                        stateLocal.state = "finished";
                        sessionRef.setValue(stateLocal);
                    }
                }
            }
        }.start();

        cardTimer = new CountDownTimer(cardMs, 500) {
            @Override
            public void onTick(long millisUntilFinished) {
                tvTimerCard.setText("Carta: " + (millisUntilFinished/1000) + "s");
            }

            @Override
            public void onFinish() {
                tvTimerCard.setText("Carta: 0s");
                if (amHost) {
                    stateLocal.currentCardIdx++;
                    if (stateLocal.currentCardIdx >= 5) {
                        if (stateLocal.currentTurn.equals("A")) {
                            stateLocal.currentTurn = "B";
                            stateLocal.currentCardIdx = 0;
                            stateLocal.state = "choosing_order";
                            stateLocal.cardEndTs = 0;
                            stateLocal.roundEndTs = 0;
                            sessionRef.setValue(stateLocal);
                        } else {
                            stateLocal.state = "finished";
                            sessionRef.setValue(stateLocal);
                        }
                    } else {
                        long now2 = System.currentTimeMillis();
                        stateLocal.cardEndTs = now2 + CARD_MS;
                        sessionRef.setValue(stateLocal);
                    }
                }
            }
        }.start();
    }

    private void cancelTimers() {
        if (cardTimer != null) { cardTimer.cancel(); cardTimer = null; }
        if (roundTimer != null) { roundTimer.cancel(); roundTimer = null; }

        if (mpTimer != null && mpTimer.isPlaying()) {
            mpTimer.pause();
            mpTimer.seekTo(0);
        }
    }

    private boolean orderReadyForCurrentTurn() {
        if (stateLocal.currentTurn != null && stateLocal.currentTurn.equals("A")) {
            return stateLocal.orderForA != null && stateLocal.orderForA.size() == 5;
        } else {
            return stateLocal.orderForB != null && stateLocal.orderForB.size() == 5;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cancelTimers();
        if (sessionRef != null && sessionListener != null) {
            sessionRef.removeEventListener(sessionListener);
            sessionListener = null;
        }

        // Liberación de recursos de MediaPlayers
        if (mpButton != null) mpButton.release();
        if (mpSuccess != null) mpSuccess.release();
        if (mpGameOver != null) mpGameOver.release();
        if (mpTimer != null) {
            if (mpTimer.isPlaying()) mpTimer.stop();
            mpTimer.release();
        }
    }

    // POJO Card local (Clase interna para manejar las imágenes)
    private static class Card {
        final int imageId;
        final String answer;
        Card(int imageId, String answer) { this.imageId = imageId; this.answer = answer; }
    }
}