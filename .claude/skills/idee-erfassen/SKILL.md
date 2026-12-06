---
name: idee-erfassen
description: Nimmt eine neue Idee für den Familienplaner im Dialog auf und trägt sie strukturiert in docs/brainstorming.md ein. Verwenden, wenn Melanie eine Idee, einen Wunsch, ein Problem oder einen Ärger aus dem Familienalltag nennt ("ich hätte gern…", "nervt mich…", "neue Idee").
---

# Idee erfassen

Ziel: Jede Idee landet vergleichbar und nachvollziehbar in `docs/brainstorming.md`.
Hier wird **nicht** bewertet oder priorisiert – das macht der Skill `backlog-priorisieren`.

## Ablauf

1. **Zuhören und nachfragen.** Fehlt etwas aus dieser Liste, stelle höchstens 2–3 kurze Fragen auf einmal:
   - **Problem**: Was kostet heute Zeit, Nerven oder wird vergessen?
   - **Wer** ist betroffen bzw. profitiert (Eltern, Kinder, Großeltern, alle)?
   - **Beispiel**: Eine konkrete Situation aus dem Alltag.
   - **Idee**: Wie könnte die App helfen? (darf vage sein)
2. **Duplikate prüfen.** Lies `docs/brainstorming.md`. Ist die Idee schon da, ergänze den bestehenden Eintrag statt einen neuen anzulegen und sag das.
3. **Eintrag schreiben** mit der nächsten freien Nummer (`I-001`, `I-002`, …) im Abschnitt „Ideen“:

   ```markdown
   ### I-00X – <kurzer Titel>
   - **Problem:** …
   - **Betroffen:** …
   - **Beispiel:** …
   - **Idee:** …
   - **Erfasst:** TT.MM.JJJJ
   ```

   Den Platzhalter `- …` unter „Ideen“ entfernen, sobald es den ersten echten Eintrag gibt.
4. **Datenschutz.** Keine echten Namen, Diagnosen, Adressen oder Dokumentinhalte ins Repo. Formuliere neutral
   („Kind 1“, „Facharzttermin“, „Antrag beim Amt“).
5. **Git** gemäß `docs/arbeitsweise.md`: Branch `docs/idee-<kurzname>` (bei mehreren Ideen in einer Sitzung:
   `docs/brainstorming-<datum>`), Commit `docs: add idea I-00X <title in English>`, Push, Pull Request auf Deutsch.

## Abschluss

Nenne die vergebene(n) Nummer(n) und den Link zum Pull Request. Frage, ob es weitere Ideen gibt.
