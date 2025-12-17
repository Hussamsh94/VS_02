package de.fh;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Ein Knoten in einem verteilten System zur Berechnung des größten gemeinsamen Teilers (GCD).
 * <p>
 * Jeder Knoten verwaltet einen lokalen Wert und kommuniziert mit seinem linken und rechten
 * Nachbarn in einer Ring-Topologie. Eingehende Nachrichten werden asynchron verarbeitet,
 * während der Zugriff auf den lokalen Wert synchronisiert erfolgt.
 * </p>
 */
public class GcdNode {

    private int myValue;
    private final int myPort;
    private int leftNeighborPort;
    private int rightNeighborPort;
    private final boolean isRunning = true;

    /** Thread-Pool zur asynchronen Verarbeitung eingehender Verbindungen und ausgehender Nachrichten. */
    private final ExecutorService executor = Executors.newCachedThreadPool();

    /**
     * Initialisiert einen neuen Knoten.
     *
     * @param port         Der Port, auf dem dieser Knoten auf Verbindungen lauscht.
     * @param initialValue Der Startwert dieses Knotens für die GCD-Berechnung.
     */
    public GcdNode(int port, int initialValue) {
        this.myPort = port;
        this.myValue = initialValue;
    }

    /**
     * Konfiguriert die Ring-Topologie für diesen Knoten.
     *
     * @param left  Port des linken Nachbarn.
     * @param right Port des rechten Nachbarn.
     */
    public void setNeighbors(int left, int right) {
        this.leftNeighborPort = left;
        this.rightNeighborPort = right;
    }

    /**
     * Startet den Lebenszyklus des Knotens.
     * <p>
     * Diese Methode startet den Server-Socket in einem separaten Thread, wartet kurz auf
     * die Initialisierung des Systems und führt dann den ersten Broadcast des eigenen Wertes durch.
     * </p>
     */
    public void start() {
        System.out.println("Node starting on port " + myPort + " with value " + myValue);

        executor.submit(this::startServer);

        // Kurze Wartezeit zur Stabilisierung des Netzwerks vor dem ersten Senden
        try { Thread.sleep(1000); } catch (InterruptedException e) { e.printStackTrace(); }

        System.out.println("Node " + myPort + ": Initial broadcast of " + myValue);
        sendToNeighbors(myValue);
    }

    /**
     * Startet die Hauptschleife des Servers.
     * Lauscht blockierend auf eingehende Verbindungen und delegiert die Verarbeitung an den Thread-Pool.
     */
    private void startServer() {
        try (ServerSocket serverSocket = new ServerSocket(myPort)) {
            while (isRunning) {
                Socket clientSocket = serverSocket.accept();
                executor.submit(() -> handleConnection(clientSocket));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Liest die Nachricht einer eingehenden Socket-Verbindung und stößt die algorithmische Verarbeitung an.
     *
     * @param socket Der verbundene Client-Socket.
     */
    private void handleConnection(Socket socket) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            String jsonLine = in.readLine();
            if (jsonLine != null) {
                Message msg = Message.fromJson(jsonLine);
                processAlgorithm(msg.value);
            }
        } catch (IOException e) {
            System.err.println("Error reading message: " + e.getMessage());
        }
    }

    /**
     * Führt den Kern-Algorithmus zur GCD-Berechnung aus.
     * <p>
     * Aktualisiert den lokalen Wert basierend auf dem empfangenen Wert {@code y},
     * falls {@code y} kleiner als der lokale Wert ist. Die Aktualisierung folgt der Regel:
     * {@code new = ((current - 1) % y) + 1}.
     * </p>
     * <p>
     * <b>Thread-Safety:</b> Diese Methode ist {@code synchronized}, um Race-Conditions bei
     * gleichzeitig eintreffenden Nachrichten von beiden Nachbarn zu verhindern.
     * </p>
     *
     * @param y Der vom Nachbarn empfangene Wert.
     */
    private synchronized void processAlgorithm(int y) {
        if (y < myValue) {
            System.out.println("Node " + myPort + ": Received " + y + " which is < " + myValue + ". Updating...");

            int newValue = ((myValue - 1) % y) + 1;
            this.myValue = newValue;

            System.out.println("Node " + myPort + ": New Value is " + myValue);
            sendToNeighbors(this.myValue);
        }
    }

    /**
     * Sendet den aktuellen Wert an beide konfigurierten Nachbarn.
     *
     * @param value Der zu sendende Wert.
     */
    private void sendToNeighbors(int value) {
        Message msg = new Message(myPort, value);
        sendMessage(leftNeighborPort, msg);
        sendMessage(rightNeighborPort, msg);
    }

    /**
     * Sendet eine Nachricht asynchron an einen spezifischen Ziel-Port.
     * Öffnet für jede Nachricht eine neue Socket-Verbindung (Ephemerer Client).
     *
     * @param targetPort Der Port des Empfängers.
     * @param msg        Das zu sendende Nachrichtenobjekt.
     */
    private void sendMessage(int targetPort, Message msg) {
        executor.submit(() -> {
            try (Socket socket = new Socket("localhost", targetPort);
                 PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {
                out.println(msg.toJson());
            } catch (IOException e) {
                // Ignoriert Verbindungsfehler (z.B. wenn Nachbar noch nicht gestartet ist)
            }
        });
    }
}