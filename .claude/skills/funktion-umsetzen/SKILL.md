---
name: funktion-umsetzen
description: Setzt eine spezifizierte Funktion aus dem Backlog um – Feature-Branch, kleine Commits, Tests, Pull Request und Status-Pflege. Verwenden, wenn Melanie eine Funktion bauen, implementieren, programmieren oder "umsetzen" lassen möchte.
---

# Funktion umsetzen

Ziel: Eine Funktion, die ihre Akzeptanzkriterien erfüllt, als reviewbarer Pull Request.

## Kontext laden

Der Kontext wird nach jedem Skill geleert. Lies deshalb zuerst `docs/arbeitsweise.md` und das neueste
Ergebnisdokument in `docs/ergebnisse/` (auf `main` und in offenen Pull Requests), um anzuknüpfen.

## Voraussetzungen prüfen

- Es gibt eine Spezifikation in `docs/spezifikationen/` mit Status „abgestimmt“.
  Fehlt sie, **nicht** loslegen, sondern `feature-spezifizieren` vorschlagen. Ausnahme: Melanie sagt ausdrücklich,
  dass sie ohne Spezifikation umsetzen will – dann die Annahmen in der PR-Beschreibung auflisten.
- Wird eine noch nicht getroffene technische Grundsatzentscheidung nötig (Framework, Speicherung, Hosting),
  zuerst mit `entscheidung-dokumentieren` festhalten und von Melanie bestätigen lassen.

## Ablauf

1. **Plan**: Kurz zusammenfassen, welche Teile entstehen und wie die Akzeptanzkriterien geprüft werden.
   Bei großen Funktionen in mehrere Pull Requests schneiden.
2. **Branch** von aktuellem `main`: `feature/<kurzname>`.
3. **Status** im Backlog auf „in Arbeit“ setzen (im selben Branch).
4. **Umsetzen** in kleinen Commits nach Conventional Commits (`feat: …`, `test: …`, `refactor: …`).
   - Code, Bezeichner und Kommentare auf Englisch, Texte der Oberfläche auf Deutsch.
   - Jede Akzeptanzbedingung mit einem automatisierten Test abdecken, wo sinnvoll möglich.
   - Die nichtfunktionalen Anforderungen (`docs/nichtfunktionale-anforderungen.md`) einhalten.
   - Keine echten Familiendaten, keine Zugangsdaten im Code; Testdaten erfunden.
5. **Prüfen**: Tests und Linter laufen lassen; die App starten und den Hauptablauf selbst durchspielen.
6. **Pull Request** nach `main`, Beschreibung auf Deutsch:

   ```markdown
   ## Was
   ## Warum
   Spezifikation: docs/spezifikationen/<NNN>-<kurzname>.md
   ## Wie testen
   Schritte, die Melanie selbst nachvollziehen kann.
   ## Akzeptanzkriterien
   - [x] …
   ## Offene Punkte / Annahmen
   ```

   Backlog-Status auf „im Review“ setzen.
7. **Nach dem Merge** (wenn Melanie Bescheid gibt): Status auf „erledigt“ in einem kleinen `docs/…`-PR, falls nicht
   schon im Feature-PR enthalten, und Melanie an `git pull` erinnern.

## Abschluss

1. Link zum Pull Request, kurze Anleitung zum Ausprobieren, offene Punkte.
2. **Ergebnisdokument schreiben** nach der Vorlage in `docs/ergebnisse/README.md`:
   `docs/ergebnisse/JJJJ-MM-TT-funktion-umsetzen-<kurzname>.md`, im selben Branch und Pull Request committen
   (`docs: add result summary for funktion-umsetzen`).
3. **Kontext leeren**: Melanie den Link zum Ergebnisdokument nennen und darauf hinweisen, dass jetzt der Kontext
   geleert werden soll (neuer Chat bzw. `/clear`). Den empfohlenen nächsten Schritt als Satz zum Kopieren mitgeben,
   z. B. „Starte `feature-spezifizieren` für Backlog #1“. Danach in dieser Sitzung keine neue Aufgabe mehr beginnen.
