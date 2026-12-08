# Ergebnis: entscheidung-dokumentieren – Datenbank

Datum: 08.12.2026 · Skill: `entscheidung-dokumentieren` · Pull Request: siehe Branch `docs/entscheidung-datenbank`

## Ausgangslage

Melanie wollte mit `funktion-umsetzen` Backlog #1 (Grundgerüst) starten. Die Prüfung der Voraussetzungen ergab
zwei Lücken (siehe [2026-12-08-feature-spezifizieren-grundgeruest.md](2026-12-08-feature-spezifizieren-grundgeruest.md)):
Spezifikation 001 stand nach dem Merge von PR #6 noch auf „Entwurf“, und die Entscheidung zur Datenbank fehlte.
Deshalb wurde zuerst `entscheidung-dokumentieren` durchgeführt.

## Ergebnisse

- Entscheidung [0002 – Datenbank](../entscheidungen/0002-datenbank.md), Status **angenommen**.
- [Spezifikation 001](../spezifikationen/001-grundgeruest.md) auf Status **abgestimmt** gesetzt.
- [Backlog](../backlog.md) #1 auf **spezifiziert** gesetzt, mit Link auf Spezifikation 001; Begründungstext
  aktualisiert.

## Entscheidungen

- **Spezifikation 001 ist abgestimmt.** Melanie hat das mit dem Merge von PR #6 bestätigt.
- **PostgreSQL** als Datenbank, betrieben zu Hause neben dem Spring-Boot-Server – robusteste und am besten
  unterstützte Lösung für Spring; dafür ein zweiter Dienst. SQLite (ein Programm, eine Datei) und H2 (Risiko
  inkompatibler Dateiformate) wurden verworfen.
- **Spring Data JPA + Flyway**, optimistisches Sperren für gleichzeitige Änderungen (NFA-41), Tests gegen echtes
  PostgreSQL mit Testcontainers.
- **Fotos in der Datenbank**, damit Löschen (NFA-32) und spätere Sicherungen (NFA-30) vollständig sind.

## Offene Punkte

- **Hosting zu Hause** (Hardware, gemeinsamer Start von App und Datenbank, HTTPS-Zertifikat, Erreichbarkeit von
  unterwegs nach NFA-28) – vor der ersten Inbetriebnahme mit `entscheidung-dokumentieren` festhalten. Für die
  Entwicklung des Grundgerüsts nicht blockierend.
- Für Entwicklung und Tests wird Docker auf Melanies Rechner benötigt.
- Weiter offen aus Spezifikation 001: Notfall-Zugang am Server, Symbolauswahl, Sitzungsdauer 30 Tage.

## Nächster Schritt

Nach Merge dieses Pull Requests: „Starte `funktion-umsetzen` für Backlog #1 (Grundgerüst).“
