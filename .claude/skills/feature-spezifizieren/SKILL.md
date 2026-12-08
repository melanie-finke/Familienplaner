---
name: feature-spezifizieren
description: Arbeitet einen Backlog-Eintrag im Dialog zu einer fachlichen Spezifikation aus (Ziel, User Stories, Abläufe, Regeln, Akzeptanzkriterien, Abgrenzung) und legt sie unter docs/spezifikationen/ ab. Verwenden, bevor eine Funktion umgesetzt wird, oder wenn Melanie eine Funktion genauer beschreiben, durchdenken oder spezifizieren möchte.
---

# Feature fachlich spezifizieren

Ziel: Vor dem Programmieren ist klar und von Melanie bestätigt, **was** die Funktion leisten soll – aus Sicht
der Familie, nicht der Technik. Technische Entscheidungen gehören in `entscheidung-dokumentieren`.

## Kontext laden

Der Kontext wird nach jedem Skill geleert. Lies deshalb zuerst `docs/arbeitsweise.md` und das neueste
Ergebnisdokument in `docs/ergebnisse/` (auf `main` und in offenen Pull Requests), um anzuknüpfen.

## Ablauf

1. **Grundlage lesen**: Backlog-Eintrag in `docs/backlog.md`, zugehörige Idee in `docs/brainstorming.md`,
   vorhandene Spezifikationen in `docs/spezifikationen/` (Überschneidungen und Abhängigkeiten erkennen) und
   `docs/nichtfunktionale-anforderungen.md` (betroffene NFA-IDs in der Spezifikation unter „Fachliche Regeln“ nennen).
2. **Im Dialog klären** – in kleinen Runden, höchstens 3 Fragen auf einmal, mit Vorschlägen statt offener Fragen,
   wo möglich:
   - Wer nutzt die Funktion, in welcher Situation, auf welchem Gerät (Handy unterwegs, PC zu Hause)?
   - Was ist der wichtigste Ablauf von Anfang bis Ende?
   - Welche Regeln gelten (Fristen, Wiederholungen, Zuständigkeiten, Sichtbarkeit für Kinder)?
   - Was passiert in Sonderfällen (vergessen, verschoben, mehrere Kinder)?
   - Was gehört ausdrücklich **nicht** zur ersten Version?
3. **Spezifikation schreiben**: `docs/spezifikationen/<NNN>-<kurzname>.md`, `NNN` = Backlog-Nummer, dreistellig.

   ```markdown
   # <NNN> – <Funktion>

   Stand: TT.MM.JJJJ · Status: Entwurf | abgestimmt · Backlog: #<n> · Idee: I-00X

   ## Ziel
   Ein bis drei Sätze: welches Problem gelöst wird und woran man merkt, dass es gelöst ist.

   ## Nutzer und Situationen

   ## User Stories
   - Als <Rolle> möchte ich <Ziel>, damit <Nutzen>.

   ## Abläufe
   Hauptablauf als nummerierte Schritte, danach Sonderfälle.

   ## Fachliche Regeln

   ## Akzeptanzkriterien
   - [ ] Gegeben … wenn … dann …

   ## Nicht Teil dieser Version

   ## Offene Fragen
   ```

4. **Abstimmen**: Melanie liest den Entwurf im Pull Request. Erst wenn sie zustimmt, Status auf „abgestimmt“ und im
   Backlog Status „spezifiziert“ sowie den Link in der Spalte „Spezifikation“ setzen.
5. **Datenschutz**: Beispiele mit erfundenen Daten.
6. **Git**: Branch `docs/spec-<kurzname>`, Commit `docs: add specification for <feature>`, Push, Pull Request auf Deutsch.

## Abschluss

1. Liste die offenen Fragen auf und nenne den Link zum Pull Request.
2. **Ergebnisdokument schreiben** nach der Vorlage in `docs/ergebnisse/README.md`:
   `docs/ergebnisse/JJJJ-MM-TT-feature-spezifizieren-<kurzname>.md`, im selben Branch und Pull Request committen
   (`docs: add result summary for feature-spezifizieren`).
3. **Kontext leeren**: Melanie den Link zum Ergebnisdokument nennen und darauf hinweisen, dass jetzt der Kontext
   geleert werden soll (neuer Chat bzw. `/clear`). Den empfohlenen nächsten Schritt als Satz zum Kopieren mitgeben,
   z. B. „Starte `feature-spezifizieren` für Backlog #1“. Danach in dieser Sitzung keine neue Aufgabe mehr beginnen.
