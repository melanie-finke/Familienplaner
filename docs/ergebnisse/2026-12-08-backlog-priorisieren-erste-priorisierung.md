# Ergebnis: backlog-priorisieren – Erste Priorisierung

Datum: 08.12.2026 · Skill: `backlog-priorisieren` · Pull Request: #5

## Ausgangslage

Im Brainstorming standen sieben Ideen (I-001 bis I-007), der Backlog war leer (siehe
[2026-12-08-idee-erfassen-erste-ideen.md](2026-12-08-idee-erfassen-erste-ideen.md)). In dieser Sitzung wurden alle
Ideen nach Nutzen und Aufwand bewertet und in eine Reihenfolge gebracht.

## Ergebnisse

[docs/backlog.md](../backlog.md) mit acht Einträgen und Begründung der Reihenfolge:

| # | Funktion | Idee | Nutzen | Aufwand |
|---|----------|------|--------|---------|
| 1 | Grundgerüst: Familienmitglieder, Rollen, Anmeldung, Küchen-Tablet | – | hoch | mittel |
| 2 | Jahres-Ferienplaner mit Betreuungsübersicht | I-003 | hoch | hoch |
| 3 | To-do-Liste je Elternteil mit Kategorien | I-001 | hoch | gering |
| 4 | Einkaufsliste mit Bildern | I-002 | hoch | mittel |
| 5 | Akku-Anzeige | I-004 | mittel | gering |
| 6 | Wochenkalender mit Bildern für Kinder | I-005 | hoch | hoch |
| 7 | Rezepte mit Essenswunsch (ohne Internet-Import) | I-006 | mittel | mittel |
| 8 | Vorratsübersicht per Kassenzettel | I-007 | gering | hoch |

Alle Einträge haben den Status „offen“.

## Entscheidungen

- **Grundgerüst als eigener Eintrag #1** (Melanie): Familienmitglieder, Rollen (NFA-10/11), Anmeldung (NFA-22) und
  das gemeinsame Küchen-Tablet werden als Basis zuerst gebaut, statt in der ersten Fachfunktion mit.
- **Ferienplaner als erste Fachfunktion** (Melanie): trotz hohem Aufwand vorgezogen, weil Urlaub und Betreuung für
  das kommende Jahr jetzt geplant werden.
- **Danach die To-do-Liste** (Melanie): als Quick Win vor der Einkaufsliste. Claudes Vorschlag war, die
  Einkaufsliste zuerst zu bauen.
- Die übrige Reihenfolge (Einkaufsliste, Akku-Anzeige, Wochenkalender, Rezepte, Vorratsübersicht) folgt Claudes
  Vorschlag.

## Offene Punkte

- Vor der **Umsetzung** des Grundgerüsts fehlen die Entscheidungen zu Datenbank, Hosting zu Hause und
  Erreichbarkeit von unterwegs (NFA-28). Das Spezifizieren geht schon vorher.
- **I-003:** Sollen weitere Betreuungspersonen (Großeltern, Ferienbetreuung) eingetragen werden können? Klären
  in der Spezifikation.
- **I-006:** Der Import von Rezepten aus dem Internet ist vorerst ausgeklammert.
- Aus dem vorherigen Ergebnisdokument: Annahmen zu Problem und Beispiel bei I-001, I-002, I-003, I-006, I-007.

## Nächster Schritt

Nach Merge von PR #5: „Starte `feature-spezifizieren` für Backlog #1 (Grundgerüst).“
