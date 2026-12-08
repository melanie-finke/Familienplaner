# Ergebnis: funktion-umsetzen – Grundgerüst Teil 1

Datum: 08.12.2026 · Skill: `funktion-umsetzen` · Pull Request: #8 (Entwurf)

## Ausgangslage

Spezifikation [001](../spezifikationen/001-grundgeruest.md) war abgestimmt, die Datenbank entschieden
([0002](../entscheidungen/0002-datenbank.md)), siehe
[2026-12-08-entscheidung-dokumentieren-datenbank.md](2026-12-08-entscheidung-dokumentieren-datenbank.md).
Backlog #1 (Grundgerüst) sollte umgesetzt werden.

## Ergebnisse

- Backlog #1 in **zwei Pull Requests** geschnitten. Teil 1 steht in PR #8 auf Branch `feature/grundgeruest-familie`:
  - Projektgerüst: Spring Boot 3.5 / Java 21 / Maven, Angular-22-PWA in `frontend/` (über Maven gebaut und vom Server
    ausgeliefert), PostgreSQL über `compose.yaml`, Flyway-Skript `V1__family_and_authentication.sql`
  - Ersteinrichtung, Anmeldung mit Sitzungs-Cookie (30 Tage), Sperre nach 5 Fehlversuchen, Startpasswort-Zwang,
    Familienverwaltung mit Farbe/Symbol/Foto, Zurücksetzen durch den anderen Elternteil, Kinderansicht (Ablauf E)
  - Rechteprüfung im Server (Spring Security, CSRF-Schutz)
  - Server-Tests für 11 der 18 Akzeptanzkriterien (Testcontainers), Oberflächen-Tests (Vitest) und Formatprüfung
  - Anleitung zum Bauen, Testen und Starten im [README](../../README.md#entwicklung)
- Backlog #1 steht auf **in Arbeit**, bis auch Teil 2 fertig ist.

## Entscheidungen

- **Schnitt in zwei Teile:** Teil 1 Familie, Anmeldung und Kinderansicht; Teil 2 Küchen-Tablet. So bleibt jeder
  Pull Request reviewbar.
- **Umsetzung ohne lokalen Java-Build:** In Claudes Arbeitsumgebung (Cloud und Desktop-App) sind Maven Central und
  Docker Hub gesperrt. Melanie kann das als Nicht-Admin nicht freischalten. Deshalb hat sie entschieden: Claude
  schreibt den Server-Code ungetestet, Melanie baut lokal mit `mvn verify` und meldet die Fehler zurück.
- **Spring Boot 3.5 statt 4:** Claude kennt diese Schnittstellen sicher. Das ist wichtig, solange Claude nicht
  selbst kompilieren kann. Der Wechsel auf Spring Boot 4 folgt nach dem ersten grünen Build.
- **Symbol Pflicht, Foto zusätzlich** (Foto ersetzt in der Anzeige das Symbol); 20 Tier-Symbole als Emoji,
  12 Farben mit Kontrast ≥ 3 : 1.

## Offene Punkte

- **Erster Build von PR #8:** Melanie führt `mvn verify` aus und gibt die Ausgabe an Claude. Fehler werden im
  selben PR behoben. Erst danach wird der PR „bereit zum Review“.
- **Netzwerkfreigabe:** Der Org-Admin soll `repo.maven.apache.org`, `registry-1.docker.io` und
  `production.cloudflare.docker.com` erlauben (Organisationseinstellungen → Funktionen → Code-Ausführung).
  Danach kann Claude selbst bauen und testen.
- **Teil 2:** Küchen-Tablet (Freigabe, Widerruf, Familienmodus, Symbol + PIN, Inaktivitätszeit einstellbar,
  Server verweigert Elternfunktionen ohne PIN), NFA-54-Abnahme auf dem Familien-Tablet, Notfall-Zugang am Server.
- Wechsel auf Spring Boot 4 (eigener PR).
- Weiter offen aus Spezifikation 001: Hosting und HTTPS (Entscheidung), Sitzungsdauer 30 Tage bestätigen,
  Darstellung der Emoji-Symbole auf dem Familien-Tablet.

## Nächster Schritt

`mvn verify` auf dem Branch von PR #8 ausführen, dann mit der Ausgabe: „Starte `funktion-umsetzen` für Backlog #1
(Grundgerüst) – Build-Fehler aus PR #8 beheben“.
