Verteilte GGT-Berechnung (Java Sockets)
Ein minimalistisches, verteiltes System zur Berechnung des Größten Gemeinsamen Teilers (GGT) in einer Ring-Topologie.

🚀 Schnellstart
Das Projekt benötigt nur eine Standard-Java-Installation (JDK 8+).

📂 Projektstruktur
Launcher.java: Simuliert das Netzwerk. Erstellt 5 Knoten, verknüpft sie zum Ring und startet sie.

GcdNode.java: Ein einzelner Netzwerkknoten. Beinhaltet Server-Socket, Thread-Pool und die GGT-Logik.

Message.java: Datencontainer für den Austausch. Implementiert manuelles JSON-Parsing (ohne Libs).

⚙️ Funktionsweise
Knoten starten mit Initialwerten (z.B. 108, 76, 12...).

Jeder Knoten sendet seinen Wert an die Nachbarn.

Ist ein empfangener Wert kleiner als der eigene, wird der eigene Wert aktualisiert: neu = ((alt - 1) % empfangen) + 1.

Das System konvergiert, wenn alle Knoten denselben (GGT) Wert haben.