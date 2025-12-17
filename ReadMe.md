# Verteilte GGT-Berechnung (Ring-Topologie)

Dieses Projekt implementiert einen verteilten Algorithmus zur Berechnung des **Größten Gemeinsamen Teilers (GGT / GCD)** in einem Netzwerk. Das System simuliert eine Ring-Topologie, in der unabhängige Knoten über **TCP-Sockets** miteinander kommunizieren, um einen globalen Konsens (den GGT) zu finden.

## 📋 Projektübersicht

Das System besteht aus $N$ Knoten, die in einem logischen Ring angeordnet sind. Jeder Knoten besitzt initial einen Zahlenwert. Durch Nachrichtenaustausch und lokale Berechnungen konvergieren die Werte aller Knoten schrittweise gegen den GGT aller Initialwerte.

### Hauptmerkmale
* **Keine externen Abhängigkeiten:** Reines Java (JDK Standard Library).
* **Verteilte Architektur:** Jeder Knoten läuft unabhängig und kommuniziert nur via TCP/IP.
* **Asynchrone Verarbeitung:** Nutzung von `ExecutorService` für nicht-blockierende Nachrichtenverarbeitung.
* **Thread-Safety:** Synchronisierter Zugriff auf den lokalen Zustand der Knoten.
* **Manuelles Protokoll:** Eigene Implementierung einer simplen JSON-Serialisierung.

## 🛠 Komponenten

### 1. `Launcher.java`
Die Bootstrapping-Klasse. Sie dient der Simulation des verteilten Systems innerhalb einer einzigen JVM.
* Erstellt die Knoten-Instanzen.
* Konfiguriert die Nachbarschaftsbeziehungen (Ring: Links/Rechts).
* Startet die Knoten in separaten Threads.
* Wartet auf die Konvergenz des Algorithmus.

### 2. `GcdNode.java`
Repräsentiert einen einzelnen Teilnehmer im Ring.
* **Server-Rolle:** Lauscht auf einem zugewiesenen Port auf eingehende Nachrichten.
* **Client-Rolle:** Sendet Updates an die linken und rechten Nachbarn.
* **Logik:** Implementiert den GGT-Update-Algorithmus.

### 3. `Message.java`
Das Data Transfer Object (DTO).
* Kapselt `senderPort` und `value`.
* Beinhaltet eine manuelle Implementierung von `toJson()` und `fromJson()` zum Parsen der Netzwerk-Strings.

## 🧮 Der Algorithmus

Jeder Knoten führt folgende Logik aus, wenn er eine Nachricht mit dem Wert $y$ von einem Nachbarn empfängt und sein eigener Wert $M$ ist:

1.  **Prüfung:** Ist $y < M$?
    * Falls **Nein**: Ignorieren (System ist stabil oder eigener Wert ist bereits optimal).
    * Falls **Ja**: Update durchführen.
2.  **Berechnung:**
    $$M_{neu} = ((M - 1) \mod y) + 1$$
    *Diese Formel stellt sicher, dass das Ergebnis im Bereich $[1, y]$ liegt und mathematisch äquivalent zu einem Schritt des Euklidischen Algorithmus ist, jedoch für positive Ganzzahlen optimiert.*
3.  **Broadcast:** Der neue Wert $M_{neu}$ wird an den linken und rechten Nachbarn gesendet.

Das System konvergiert, wenn kein Knoten mehr Updates versendet.

## 🚀 Ausführung

### Voraussetzungen
* Java Development Kit (JDK) 8 oder höher.

### Kompilieren
Navigieren Sie in das `src`-Verzeichnis (oder das Root-Verzeichnis, je nach Struktur):

```bash
javac de/fh/*.java