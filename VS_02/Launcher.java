package de.fh;

/**
 * Bootstrapping-Klasse zur Simulation des verteilten Systems in einer lokalen JVM.
 * <p>
 * Diese Klasse instanziiert mehrere {@link GcdNode}-Objekte, konfiguriert ihre
 * Nachbarschaftsbeziehungen (Ring-Topologie) und startet sie in separaten Threads.
 * </p>
 */
public class Launcher {

    /**
     * Einstiegspunkt der Anwendung.
     *
     * @param args Kommandozeilenargumente (werden hier ignoriert).
     * @throws InterruptedException Wenn der Hauptthread während des Wartens unterbrochen wird.
     */
    public static void main(String[] args) throws InterruptedException {
        // Konfiguration: Werte für die GCD-Berechnung
        int[] values = {108, 76, 12, 60, 36};
        int basePort = 8000;
        int count = values.length;

        GcdNode[] nodes = new GcdNode[count];

        // 1. Instanziierung der Knoten
        for (int i = 0; i < count; i++) {
            nodes[i] = new GcdNode(basePort + i, values[i]);
        }

        // 2. Konfiguration der Ring-Topologie
        for (int i = 0; i < count; i++) {
            // Berechnet Indizes mit Wrap-Around für den Ring
            int leftIndex = (i - 1 + count) % count;
            int rightIndex = (i + 1) % count;

            nodes[i].setNeighbors(basePort + leftIndex, basePort + rightIndex);
        }

        // 3. Starten der Knoten in separaten Threads
        for (GcdNode node : nodes) {
            new Thread(node::start).start();
        }

        System.out.println("--- System Started. Waiting for convergence ---");

        // 4. Warten auf Konvergenz (Simulierte Laufzeit)
        Thread.sleep(5000);

        System.out.println("--- Time's up. Checking results ---");
    }
}