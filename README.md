# Familienplaner

Eine Anwendung zur Unterstützung bei familienrelevanten Organisationsthemen.

Zuerst wird gesammelt und priorisiert (Brainstorming), danach werden die Funktionen
mit dem größten Nutzen nach und nach umgesetzt.

## Dokumentation

- [Arbeitsweise](docs/arbeitsweise.md) – wie wir mit Git, Branches und Pull Requests arbeiten
- [Brainstorming](docs/brainstorming.md) – gesammelte Ideen, ungefiltert
- [Nichtfunktionale Anforderungen](docs/nichtfunktionale-anforderungen.md) – Leitplanken für das ganze Projekt
- [Backlog](docs/backlog.md) – priorisierte Funktionen
- [Spezifikationen](docs/spezifikationen/) – fachliche Beschreibung je Funktion
- [Ergebnisse](docs/ergebnisse/) – Ergebnisdokument nach jedem Skill-Durchlauf
- [Entscheidungen](docs/entscheidungen/) – wichtige Architektur- und Technikentscheidungen

## Entwicklung

Technik: Java 21 / Spring Boot (Server), Angular (Oberfläche als PWA), PostgreSQL – siehe
[Entscheidung 0001](docs/entscheidungen/0001-technologie-stack.md) und [0002](docs/entscheidungen/0002-datenbank.md).

### Voraussetzungen

- Java 21 und Maven 3.9
- Docker Desktop (für die Datenbank und die automatischen Tests)
- Node.js ist **nicht** nötig: Maven lädt beim ersten Build eine eigene Kopie nach `frontend/node`.

### Erster Start

1. `.env.example` nach `.env` kopieren und bei `DB_PASSWORD` ein eigenes Passwort eintragen.
   Die Datei `.env` wird nie committet.
2. Datenbank starten: `docker compose up -d`
3. Bauen und alle Tests ausführen: `mvn verify`
   (Server-Tests starten ihre eigene PostgreSQL in Docker; dazu kommen die Tests und die Formatprüfung der Oberfläche.)
4. App starten: `mvn spring-boot:run "-Dspring-boot.run.profiles=dev"` und <http://localhost:8080> öffnen.
   Beim allerersten Aufruf erscheint „Familie einrichten“.

Das Profil `dev` erlaubt die Anmeldung über `http://` ohne HTTPS – nur für den eigenen Rechner. Im Betrieb zu Hause
läuft die App hinter HTTPS (NFA-22); wie genau, klärt die Hosting-Entscheidung.

### Nützliches

| Befehl | Wofür |
|--------|-------|
| `mvn verify "-Dskip.frontend=true"` | nur Server bauen und testen (schneller) |
| `cd frontend && npm start` | Oberfläche mit automatischem Neuladen auf <http://localhost:4200>; der Server muss auf Port 8080 laufen |
| `cd frontend && npm run test:ci` | nur Tests der Oberfläche |
| `cd frontend && npm run format` | Oberflächen-Code einheitlich formatieren |
| `docker compose down` | Datenbank stoppen (die Daten bleiben erhalten) |

### Aufbau

- `src/main/java/de/familienplaner/` – Server, nach Fachbereichen: `setup` (Ersteinrichtung), `auth` (Anmeldung,
  Sitzungen, Rechte), `family` (Familienmitglieder), `common` (Fehler, Auslieferung der Oberfläche)
- `src/main/resources/db/migration/` – Datenbankschema (Flyway), jede Änderung als neues nummeriertes Skript
- `src/test/java/` – automatische Tests gegen eine echte PostgreSQL
- `frontend/src/app/` – Oberfläche: `core` (Server-Aufrufe, Anmeldestatus), `shared` (wiederverwendbare Bausteine),
  `features` (Seiten)
