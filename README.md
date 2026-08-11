# 6-Karten-Golf (SoPra Einzelprojekt)

Eine Desktop-Implementierung des Kartenspiels **6-Karten-Golf** für 2–4 Spieler,
umgesetzt im Rahmen des Software-Praktikums (SoPra) der TU Dortmund mit dem
Board Game Work (BGW) Framework. Ziel des Spiels: durch gezieltes Tauschen und
Aufdecken von Karten die niedrigste Punktzahl im eigenen 2×3-Karten-Raster erreichen.

## Features

- Vollständige Spiellogik für 2 bis 4 Spieler nach den offiziellen Golf-Regeln
- Zug-für-Zug-Ablauf inkl. Nachziehen, Ablegen, Aufdecken und Kartentausch
- Erkennung vollständiger Reihen/Spalten (werden automatisch entfernt)
- Automatische Auslösung und Auswertung der letzten Runde bei Spielende
- Punkteberechnung nach Spielende für alle Spieler
- Vollständige Aktions-Historie über ein Log-System
- Grafische Oberfläche (mehrere Szenen: Startmenü, Spielfeld) mit dem BGW-Framework
- Testmodus mit reduziertem Kartendeck für einfacheres, deterministisches Testen

## Tech-Stack

| Bereich | Technologie |
|---|---|
| Sprache | Kotlin |
| Framework | Board Game Work (BGW-GUI, BGW-NET) |
| Build | Gradle (Kotlin DSL) |
| Codequalität | Detekt (statische Codeanalyse) |
| Tests | JUnit 5, Kotlin Test |

## Architektur

Das Projekt folgt einer klassischen Entity-Service-GUI-Trennung:

```
src/main/kotlin/
├── entity/    # Reine Datenklassen: Game, Player, Card, CardSuit, CardValue, LogMessage
├── service/   # Spiellogik
│   ├── RootService.kt              # Zentraler Zugriffspunkt auf Spielzustand & Services
│   ├── GameService.kt              # Spielstart, Rundenwechsel, Punkteberechnung
│   ├── PlayerActionService.kt      # Spielzüge: ziehen, ablegen, aufdecken, tauschen
│   └── Refreshable.kt              # Observer-Mechanismus für UI-Updates
└── gui/       # BGW-Szenen (Startmenü, Spielfeld, Kartenladen)
```

Statusänderungen werden über den `Refreshable`-Mechanismus an die GUI-Schicht
kommuniziert, sodass Spiellogik und Darstellung sauber getrennt bleiben.

## Setup & Ausführen

```bash
./gradlew run
```

Tests ausführen:

```bash
./gradlew test
```

Codequalität prüfen (Detekt):

```bash
./gradlew detekt
```

## Wichtige Links (SoPra TU Dortmund)

* Aktuelle Informationen zu diesem SoPra: https://sopra.cs.tu-dortmund.de/wiki/sopra/26B/start
* Beispielprojekt Kartenspiel War: https://sopra-gitlab.cs.tu-dortmund.de/internal/bgw-war
* Beispielprojekt Mau-Mau: https://sopra-gitlab.cs.tu-dortmund.de/internal/bgw-maumau
* Weitere Links: https://sopra.cs.tu-dortmund.de/wiki/infos/links/

## Status

Einzelprojekt im Software-Praktikum (SoPra), TU Dortmund. Wurde später durch das
Gruppenprojekt (Cascadia-Implementierung) abgelöst.
