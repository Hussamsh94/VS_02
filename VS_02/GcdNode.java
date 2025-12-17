package de.fh;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GcdNode {

    private int myValue;
    private final int myPort;
    private int leftNeighborPort;
    private int rightNeighborPort;
    private final boolean isRunning = true;

    private final ExecutorService executor = Executors.newCachedThreadPool();

    public GcdNode(int port, int initialValue) {
        this.myPort = port;
        this.myValue = initialValue;
    }

    // WICHTIG: Neuer Getter, damit der Launcher prüfen kann, ob wir fertig sind
    public synchronized int getMyValue() {
        return myValue;
    }

    public void setNeighbors(int left, int right) {
        this.leftNeighborPort = left;
        this.rightNeighborPort = right;
    }

    public void start() {
        // System.out.println("Node " + myPort + " started with " + myValue);
        executor.submit(this::startServer);

        try { Thread.sleep(1000); } catch (InterruptedException e) {}

        sendToNeighbors(myValue);
    }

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

    private void handleConnection(Socket socket) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            String jsonLine = in.readLine();
            if (jsonLine != null) {
                // Gson erledigt das Parsen in Message.java
                Message msg = Message.fromJson(jsonLine);
                processAlgorithm(msg.value);
            }
        } catch (IOException e) {
            // Fehler beim Lesen ignorieren
        }
    }

    private synchronized void processAlgorithm(int y) {
        if (y < myValue) {
            System.out.println("Node " + myPort + ": Update! " + myValue + " -> " + y + " berechnen...");

            // ggT Logik
            int newValue = ((myValue - 1) % y) + 1;
            this.myValue = newValue;

            System.out.println("Node " + myPort + ": Neuer Wert = " + myValue);
            sendToNeighbors(this.myValue);
        }
    }

    private void sendToNeighbors(int value) {
        Message msg = new Message(myPort, value);
        sendMessage(leftNeighborPort, msg);
        sendMessage(rightNeighborPort, msg);
    }

    private void sendMessage(int targetPort, Message msg) {
        executor.submit(() -> {
            try (Socket socket = new Socket("localhost", targetPort);
                 PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {
                // Gson toJson wird hier implizit aufgerufen
                out.println(msg.toJson());
            } catch (IOException e) {
                // Nachbar evtl. noch nicht bereit
            }
        });
    }
}