package de.fh;

import com.google.gson.Gson;

/**
 * Nachricht für den Datenaustausch. Nutzt jetzt die Google Gson Library.
 */
public class Message {

    int senderPort;
    int value;

    // Statische Gson-Instanz für Performance (Thread-safe)
    private static final Gson gson = new Gson();

    public Message(int senderPort, int value) {
        this.senderPort = senderPort;
        this.value = value;
    }

    /**
     * Serialisiert dieses Objekt zu JSON mit Gson.
     */
    public String toJson() {
        return gson.toJson(this);
    }

    /**
     * Erstellt ein Objekt aus JSON mit Gson.
     */
    public static Message fromJson(String json) {
        return gson.fromJson(json, Message.class);
    }
}