package com.example.carasygestos;

import java.util.ArrayList;

// Esta clase define la estructura de datos que se guardará en Firebase.
// Es obligatoria para que snapshot.getValue(SessionState.class) funcione.
public class SessionState {
    public String host;
    public String guest;
    public String state; // "choosing_order", "running", "finished"
    public ArrayList<Integer> cardsA;
    public ArrayList<Integer> cardsB;
    public ArrayList<Integer> orderForA;
    public ArrayList<Integer> orderForB;
    public String currentTurn; // "A" o "B"
    public int currentCardIdx;
    public int scoreA;
    public int scoreB;
    public long roundEndTs; // Timestamp fin de ronda
    public long cardEndTs;  // Timestamp fin de carta

    // Constructor vacío requerido por Firebase
    public SessionState() {
    }
}