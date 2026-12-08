# 0002 – Datenbank

Datum: 08.12.2026 · Status: angenommen

## Kontext

Für die Umsetzung des Grundgerüsts ([Spezifikation 001](../spezifikationen/001-grundgeruest.md)) muss der
Java-Server ([Entscheidung 0001](0001-technologie-stack.md)) Familienmitglieder, Zugangsdaten, Küchen-Tablets,
Einstellungen und Fotos dauerhaft speichern. Diese Folgeentscheidung war in 0001 schon angekündigt.

Maßgebliche nichtfunktionale Anforderungen ([nichtfunktionale-anforderungen.md](../nichtfunktionale-anforderungen.md)):

- **NFA-20**: Alle Daten liegen zu Hause, nicht bei Cloud-Anbietern.
- **NFA-32**: Daten einzelner Personen lassen sich vollständig löschen.
- **NFA-31**: Export in offenen Formaten, kein Lock-in.
- **NFA-41**: Änderungen mehrerer Familienmitglieder gehen nicht verloren.
- **NFA-70, NFA-71, NFA-72**: geringe Kosten, kaum Pflege, quelloffen.
- **NFA-83**: Server und Fachlogik in Java, für Melanie verständlich.
- **NFA-30, NFA-33** (⏸): Sicherungen kommen später, sollen aber einfach nachrüstbar sein.

Aus 0001 kommt außerdem der Wunsch, dass zu Hause möglichst nur ein Programm läuft.

## Betrachtete Optionen

### A) PostgreSQL (eigener Datenbankdienst neben der App)

- ➕ Standard für Spring Boot: beste Unterstützung durch Spring Data JPA, Hibernate und Flyway.
- ➕ Sehr robust, auch bei gleichzeitigen Änderungen (NFA-41); quelloffen (NFA-72).
- ➕ Tests gegen eine echte PostgreSQL-Datenbank (Testcontainers); bewährte Werkzeuge für Export und Sicherung.
- ➕ Für Melanie als Java-Entwicklerin vertraut (NFA-83).
- ➖ Ein zweiter Dienst zu Hause und etwas mehr Arbeitsspeicher (ca. 100–200 MB).
- ➖ Wechsel auf eine neue Hauptversion braucht alle paar Jahre einen Umzug per Dump und Restore; kleine Updates
  laufen automatisch.

### B) SQLite (eine Datei, läuft in der App mit)

- ➕ Genau ein Programm; die Datenbank ist eine einzige Datei, kaum Pflege, sehr stabiles Dateiformat.
- ➕ Leistung für eine Familie völlig ausreichend.
- ➖ Hibernate unterstützt SQLite nur über einen Community-Dialekt; einige Datentypen (Datum/Zeit) als Text.
- ➖ Nur ein Schreibzugriff gleichzeitig (für eine Familie unkritisch).

### C) H2 (eingebettete Java-Datenbank als Datei)

- ➕ Reines Java, ein Programm, gute Spring-Unterstützung.
- ➖ Dateiformat hat sich zwischen Versionen bereits inkompatibel geändert (1.4 → 2.x); Updates können Export und
  Import erfordern (widerspricht NFA-71). Eher für Tests als für dauerhafte Daten gedacht.

Claudes Empfehlung war Option A.

## Entscheidung

Melanie hat sich für **Option A – PostgreSQL** entschieden:

- **Datenbank**: PostgreSQL in einer aktuellen, langfristig unterstützten Hauptversion, betrieben zu Hause neben
  dem Spring-Boot-Server. Beide werden gemeinsam gestartet (z. B. mit einem Befehl); die genaue Ausgestaltung
  folgt in der Hosting-Entscheidung.
- **Zugriff**: Spring Data JPA (Hibernate).
- **Schema**: versioniert mit **Flyway**; jede Änderung am Datenmodell ist ein nummeriertes SQL-Skript im Repo.
- **Gleichzeitige Änderungen** (NFA-41): Erkennung über Versionsnummern je Datensatz (optimistisches Sperren);
  Konflikte werden gemeldet, nicht stillschweigend überschrieben.
- **Fotos** der Familienmitglieder liegen **in der Datenbank** (nicht als Dateien im Ordner). So entfernt das
  Löschen einer Person auch ihr Foto vollständig (NFA-32), und eine spätere Sicherung umfasst alles (NFA-30).
- **Tests**: automatisierte Tests laufen gegen eine echte PostgreSQL-Datenbank (Testcontainers), nicht gegen eine
  Ersatzdatenbank, damit Tests und Betrieb sich gleich verhalten.
- **Zugangsdaten** der Datenbank kommen aus der Umgebung bzw. einer lokalen Konfigurationsdatei außerhalb des Repos.

## Konsequenzen

Positiv:

- Bewährter, gut dokumentierter Standardweg ohne Sonderlösungen; die Fachlogik bleibt einfach (NFA-83).
- Robuste Grundlage für alle späteren Funktionen mit mehreren gleichzeitigen Nutzern (NFA-41).
- Löschen und Sichern sind vollständig, weil alle Daten inklusive Fotos an einem Ort liegen (NFA-32, NFA-30).
- Export in offene Formate (NFA-31) und spätere Sicherungen (NFA-30, NFA-33) lassen sich mit Standardwerkzeugen
  (z. B. `pg_dump`) umsetzen.

Negativ / schwerer:

- Zu Hause laufen zwei Dienste statt einem; das Ziel „nur ein Programm“ aus 0001 wird zu „ein Startbefehl“
  abgeschwächt.
- Für die Entwicklung und die Tests wird Docker benötigt (Testcontainers bzw. lokale Datenbank).
- Ein Wechsel der PostgreSQL-Hauptversion braucht alle paar Jahre einen geplanten Umzug der Daten.
- Fotos vergrößern die Datenbank; sie sollten deshalb beim Hochladen verkleinert
  werden (Details in der Umsetzung).

Folgeentscheidung: Server-Hardware und Hosting zu Hause inkl. Erreichbarkeit von unterwegs (NFA-28).
