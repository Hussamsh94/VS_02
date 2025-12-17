package de.fh;

public class Launcher {

    public static void main(String[] args) throws InterruptedException {
        int[] values = {108, 76, 12, 60, 36};
        int basePort = 8000;
        int count = values.length;

        GcdNode[] nodes = new GcdNode[count];

        // 1. Setup
        for (int i = 0; i < count; i++) {
            nodes[i] = new GcdNode(basePort + i, values[i]);
        }

        // 2. Ring bauen
        for (int i = 0; i < count; i++) {
            int leftIndex = (i - 1 + count) % count;
            int rightIndex = (i + 1) % count;
            nodes[i].setNeighbors(basePort + leftIndex, basePort + rightIndex);
        }

        // 3. Starten
        for (GcdNode node : nodes) {
            new Thread(node::start).start();
        }

        System.out.println("--- System gestartet. Überwache auf Terminierung... ---");

        // 4. INTELLIGENTE TERMINIERUNG (Polling)
        // Statt Thread.sleep(5000) prüfen wir, ob die Werte stabil sind.

        boolean isTerminated = false;
        int stableSeconds = 0;
        String lastState = "";

        while (!isTerminated) {
            Thread.sleep(1000); // Check jede Sekunde

            // Zustand aller Nodes abfragen
            StringBuilder currentState = new StringBuilder();
            boolean allEqual = true;
            int firstVal = nodes[0].getMyValue();

            for (GcdNode node : nodes) {
                int val = node.getMyValue();
                currentState.append(val).append("|");
                if (val != firstVal) allEqual = false;
            }

            String currentString = currentState.toString();
            System.out.println("Netzwerk-Zustand: " + currentString);

            // Logik: Hat sich was geändert?
            if (currentString.equals(lastState)) {
                stableSeconds++;
            } else {
                stableSeconds = 0; // Reset, es gab Bewegung!
            }
            lastState = currentString;

            // Abbruchbedingung:
            // 1. Seit 2 Sekunden keine Änderung (stabil)
            // 2. UND alle haben den gleichen Wert (Konvergenz erreicht)
            if (stableSeconds >= 2 && allEqual) {
                System.out.println("--- Terminierung erkannt! (Stabil & Gleich) ---");
                isTerminated = true;
            }
        }

        System.out.println("Endergebnis (ggT): " + nodes[0].getMyValue());
        System.exit(0);
    }
}