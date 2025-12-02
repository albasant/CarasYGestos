package com.example.carasygestos;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.Transaction;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

public class MultiPlayerActivity extends AppCompatActivity {

    private static final String TAG = "MPDEBUG";

    private EditText etSessionId;
    private TextView tvMySession;
    private Button btnCreate, btnJoin;

    private FirebaseDatabase database;
    private DatabaseReference sessionsRef;

    // Constants
    private static final int CARDS_PER_TEAM = 5;
    private final int TOTAL_CARDS = 99; // ajustar si cambias ALL_CARDS

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_multiplayer_setup);

        etSessionId = findViewById(R.id.etSessionId);
        tvMySession = findViewById(R.id.tvMySession);
        btnCreate = findViewById(R.id.btnCreateSession);
        btnJoin = findViewById(R.id.btnJoinSession);

        database = FirebaseDatabase.getInstance();
        sessionsRef = database.getReference("sessions");

        Log.d(TAG, "MultiPlayerActivity onCreate");

        btnCreate.setOnClickListener(v -> {
            Log.d(TAG, "btnCreate clicked");
            createSession();
        });

        btnJoin.setOnClickListener(v -> {
            String id = etSessionId.getText().toString().trim();
            if (id.isEmpty()) {
                Toast.makeText(this, "Ingresa sessionId", Toast.LENGTH_SHORT).show();
                return;
            }
            attemptJoinSession(id);
        });
    }

    private void attemptJoinSession(String sessionId) {
        Log.d(TAG, "Attempt join session: " + sessionId);
        sessionsRef.child(sessionId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Toast.makeText(MultiPlayerActivity.this, "Sesión no existe", Toast.LENGTH_SHORT).show();
                    Log.d(TAG, "Sesión no existe: " + sessionId);
                    return;
                }

                // Intentamos asignar guest con una transacción (solo si guest == null)
                DatabaseReference guestRef = sessionsRef.child(sessionId).child("guest");
                guestRef.runTransaction(new Transaction.Handler() {
                    @Override
                    public Transaction.Result doTransaction(MutableData currentData) {
                        if (currentData.getValue() != null) {
                            // ya hay guest
                            return Transaction.abort();
                        }
                        currentData.setValue("GUEST");
                        return Transaction.success(currentData);
                    }

                    @Override
                    public void onComplete(DatabaseError error, boolean committed, DataSnapshot currentData) {
                        if (error != null) {
                            runOnUiThread(() ->
                                    Toast.makeText(MultiPlayerActivity.this, "Error DB: " + error.getMessage(), Toast.LENGTH_LONG).show()
                            );
                            Log.e(TAG, "Transaction error: " + error.getMessage());
                            return;
                        }
                        if (!committed) {
                            runOnUiThread(() ->
                                    Toast.makeText(MultiPlayerActivity.this, "Sesión ya tiene invitado", Toast.LENGTH_SHORT).show()
                            );
                            Log.d(TAG, "Join aborted - guest exists");
                            return;
                        }

                        // todo ok, abrir activity como guest
                        Log.d(TAG, "Join committed - entering as guest: " + sessionId);
                        Intent i = new Intent(MultiPlayerActivity.this, MultiplayerGameActivity.class);
                        i.putExtra("mode", "guest");
                        i.putExtra("sessionId", sessionId);
                        startActivity(i);
                    }
                });
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Log.e(TAG, "Check session cancelled: " + error.getMessage());
                Toast.makeText(MultiPlayerActivity.this, "Error comprobando sesión: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void createSession() {
        String sessionId = genSessionId();
        Log.d(TAG, "Creating session id: " + sessionId);
        Toast.makeText(this, "Creando sesión...", Toast.LENGTH_SHORT).show();

        // pick random cards for each team (indices)
        ArrayList<Integer> picksA = pickRandomIndices(CARDS_PER_TEAM);
        ArrayList<Integer> picksB = pickRandomIndices(CARDS_PER_TEAM);

        // build initial state
        SessionState initial = new SessionState();
        initial.host = "HOST";
        initial.guest = null;
        initial.state = "choosing_order";
        initial.cardsA = picksA;
        initial.cardsB = picksB;
        initial.currentTurn = "A";
        initial.currentCardIdx = 0;
        initial.scoreA = 0;
        initial.scoreB = 0;
        initial.roundEndTs = 0L;
        initial.cardEndTs = 0L;

        sessionsRef.child(sessionId).setValue(initial)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Session created in DB: " + sessionId);
                    tvMySession.setText("Código de sesión: " + sessionId);
                    Toast.makeText(MultiPlayerActivity.this, "Sesión creada. Pasa el código al otro equipo", Toast.LENGTH_LONG).show();
                    // abrir pantalla de juego como host
                    Intent i = new Intent(MultiPlayerActivity.this, MultiplayerGameActivity.class);
                    i.putExtra("mode", "host");
                    i.putExtra("sessionId", sessionId);
                    startActivity(i);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error creando sesión: " + e.getMessage(), e);
                    Toast.makeText(MultiPlayerActivity.this, "Error creando sesión: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private String genSessionId() {
        String chars = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
        Random r = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) sb.append(chars.charAt(r.nextInt(chars.length())));
        return sb.toString();
    }

    private ArrayList<Integer> pickRandomIndices(int count) {
        ArrayList<Integer> pool = new ArrayList<>();
        for (int i = 0; i < TOTAL_CARDS; i++) pool.add(i);
        Collections.shuffle(pool);
        return new ArrayList<>(pool.subList(0, Math.min(count, pool.size())));
    }
}
