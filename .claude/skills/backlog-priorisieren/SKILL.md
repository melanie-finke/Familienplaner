---
name: backlog-priorisieren
description: Bewertet Ideen aus docs/brainstorming.md nach Nutzen und Aufwand und pflegt die priorisierte Liste in docs/backlog.md. Verwenden, wenn Melanie priorisieren, bewerten, den Backlog aktualisieren oder wissen möchte, was als Nächstes umgesetzt werden soll.
---

# Backlog priorisieren

Ziel: Eine klare Reihenfolge, was den größten Nutzen für die Familie bringt. **Melanie entscheidet** –
Claude schlägt vor und begründet.

## Kontext laden

Der Kontext wird nach jedem Skill geleert. Lies deshalb zuerst `docs/arbeitsweise.md` und das neueste
Ergebnisdokument in `docs/ergebnisse/` (auf `main` und in offenen Pull Requests), um anzuknüpfen.

## Ablauf

1. **Lesen**: `docs/brainstorming.md` und `docs/backlog.md`. Ideen, die noch nicht im Backlog stehen, sind Kandidaten.
2. **Bewertungsvorschlag** pro Kandidat, jeweils hoch / mittel / gering mit einem Satz Begründung:
   - **Nutzen**: Wie oft tritt das Problem auf? Wie viele Familienmitglieder profitieren? Was passiert, wenn es
     schiefgeht (verpasste Frist, vergessener Termin)?
   - **Aufwand**: Grobe Einschätzung der Umsetzung. Hängt die Funktion von etwas ab, das es noch nicht gibt
     (z. B. Benutzerkonten, Kalender-Grundlage)? Dann Abhängigkeit nennen.
3. **Reihenfolge vorschlagen**: zuerst hoher Nutzen bei geringem/mittlerem Aufwand („Quick Wins“), dann hoher
   Nutzen mit hohem Aufwand. Grundlagen, von denen viele Funktionen abhängen, entsprechend früh einplanen.
4. **Mit Melanie abstimmen.** Vorschlag als kurze Tabelle zeigen und auf ihre Entscheidung warten. Nichts in den
   Backlog schreiben, was sie nicht bestätigt hat.
5. **Backlog aktualisieren** – Tabelle in `docs/backlog.md`, sortiert nach Priorität:

   | # | Funktion | Idee | Nutzen | Aufwand | Status | Spezifikation |
   |---|----------|------|--------|---------|--------|---------------|
   | 1 | Familienkalender | I-003 | hoch | mittel | offen | – |

   Status: offen · spezifiziert · in Arbeit · im Review · erledigt.
6. **Git**: Branch `docs/backlog-<datum>`, Commit `docs: update backlog priorities`, Push, Pull Request auf Deutsch
   mit der Begründung der Reihenfolge.

## Abschluss

1. Nenne die Top 3 und schlage vor, den ersten Eintrag mit `feature-spezifizieren` auszuarbeiten.
2. **Ergebnisdokument schreiben** nach der Vorlage in `docs/ergebnisse/README.md`:
   `docs/ergebnisse/JJJJ-MM-TT-backlog-priorisieren-<kurzname>.md`, im selben Branch und Pull Request committen
   (`docs: add result summary for backlog-priorisieren`).
3. **Kontext leeren**: Melanie den Link zum Ergebnisdokument nennen und darauf hinweisen, dass jetzt der Kontext
   geleert werden soll (neuer Chat bzw. `/clear`). Den empfohlenen nächsten Schritt als Satz zum Kopieren mitgeben,
   z. B. „Starte `feature-spezifizieren` für Backlog #1“. Danach in dieser Sitzung keine neue Aufgabe mehr beginnen.
