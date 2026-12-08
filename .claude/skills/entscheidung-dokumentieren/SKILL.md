---
name: entscheidung-dokumentieren
description: Hält eine technische oder grundsätzliche Projektentscheidung als nummerierte Datei in docs/entscheidungen/ fest (Kontext, Optionen, Entscheidung, Konsequenzen). Verwenden bei Wahl von Technologie, Framework, Datenspeicherung, Hosting, Sicherheit/Datenschutz oder wenn Melanie eine Entscheidung festhalten möchte.
---

# Entscheidung dokumentieren

Ziel: Später nachvollziehen können, **warum** etwas so gemacht wurde – auch in einer neuen Claude-Sitzung.

## Kontext laden

Der Kontext wird nach jedem Skill geleert. Lies deshalb zuerst `docs/arbeitsweise.md` und das neueste
Ergebnisdokument in `docs/ergebnisse/` (auf `main` und in offenen Pull Requests), um anzuknüpfen.

## Wann

- Neue Technologie, Bibliothek mit großer Tragweite, Datenspeicherung, Hosting, Anmeldung, Datenschutz.
- Wenn eine frühere Entscheidung geändert wird.
- Nicht für Kleinigkeiten, die sich leicht wieder ändern lassen.

## Ablauf

1. **Bestehende Entscheidungen lesen** in `docs/entscheidungen/`, um Widersprüche oder Ersetzungen zu erkennen,
   und `docs/nichtfunktionale-anforderungen.md`: Jede Option gegen die relevanten NFA-IDs prüfen.
2. **Optionen aufbereiten**: 2–3 realistische Optionen mit Vor- und Nachteilen, verständlich auch ohne
   Technik-Detailwissen. Kriterien für dieses Projekt besonders beachten: Datenschutz von Familiendaten,
   Kosten, Bedienbarkeit auf dem Handy, Wartungsaufwand.
3. **Empfehlung** mit Begründung geben, dann **Melanie entscheiden lassen**.
4. **Datei anlegen**: `docs/entscheidungen/<NNNN>-<kurzname>.md`, nächste freie Nummer, vierstellig:

   ```markdown
   # <NNNN> – <Titel>

   Datum: TT.MM.JJJJ · Status: vorgeschlagen | angenommen | ersetzt durch <NNNN>

   ## Kontext
   ## Betrachtete Optionen
   ## Entscheidung
   ## Konsequenzen
   Positive und negative Folgen, was dadurch einfacher/schwerer wird.
   ```

   Wird eine ältere Entscheidung ersetzt, dort den Status auf „ersetzt durch <NNNN>“ ändern.
5. **Git**: Branch `docs/entscheidung-<kurzname>`, Commit `docs: record decision <NNNN> <title in English>`, Push,
   Pull Request auf Deutsch. Status „angenommen“ erst nach Melanies Zustimmung.

## Abschluss

1. Ein Satz zur Entscheidung und der Link zum Pull Request.
2. **Ergebnisdokument schreiben** nach der Vorlage in `docs/ergebnisse/README.md`:
   `docs/ergebnisse/JJJJ-MM-TT-entscheidung-dokumentieren-<kurzname>.md`, im selben Branch und Pull Request committen
   (`docs: add result summary for entscheidung-dokumentieren`).
3. **Kontext leeren**: Melanie den Link zum Ergebnisdokument nennen und darauf hinweisen, dass jetzt der Kontext
   geleert werden soll (neuer Chat bzw. `/clear`). Den empfohlenen nächsten Schritt als Satz zum Kopieren mitgeben,
   z. B. „Starte `feature-spezifizieren` für Backlog #1“. Danach in dieser Sitzung keine neue Aufgabe mehr beginnen.
