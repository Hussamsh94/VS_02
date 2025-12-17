package de.fh;

/**
 * Repräsentiert eine Datenaustausch-Nachricht (DTO) innerhalb des verteilten Systems.
 * <p>
 * Diese Klasse kapselt den Sender und den aktuellen Wert für die Übertragung
 * über TCP-Sockets. Sie implementiert eine einfache, manuelle JSON-Serialisierung.
 * </p>
 */
class Message {

    /** Der Port des sendenden Knotens (zur Identifikation). */
    int senderPort;

    /** Der aktuelle Zahlenwert (GCD-Kandidat) des Senders. */
    int value;

    /**
     * Erstellt eine neue Nachricht.
     *
     * @param senderPort Der Port des Absenders.
     * @param value      Der zu übertragende Wert.
     */
    public Message(int senderPort, int value) {
        this.senderPort = senderPort;
        this.value = value;
    }

    /**
     * Serialisiert das Objekt in einen JSON-ähnlichen String.
     * Format: {@code {"senderPort": <int>, "value": <int>}}
     *
     * @return Der serialisierte JSON-String.
     */
    public String toJson() {
        return String.format("{\"senderPort\": %d, \"value\": %d}", senderPort, value);
    }

    /**
     * Deserialisiert einen JSON-String zurück in ein Message-Objekt.
     * <p>
     * <b>Warnung:</b> Diese Methode nutzt einfaches String-Parsing und ist nicht robust
     * gegenüber Formatabweichungen. Nicht für den produktiven Einsatz mit komplexem JSON geeignet.
     * </p>
     *
     * @param json Der rohe JSON-String.
     * @return Das geparste Message-Objekt.
     * @throws NumberFormatException Wenn die Zahlen im JSON nicht korrekt formatiert sind.
     * @throws ArrayIndexOutOfBoundsException Wenn das JSON-Format unerwartet ist.
     */
    public static Message fromJson(String json) {
        String content = json.replace("{", "").replace("}", "").replace("\"", "");
        String[] parts = content.split(",");
        int port = Integer.parseInt(parts[0].split(":")[1].trim());
        int val = Integer.parseInt(parts[1].split(":")[1].trim());
        return new Message(port, val);
    }
}