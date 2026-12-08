# Ergebnis: idee-erfassen – Erste Ideensammlung

Datum: 08.12.2026 · Skill: `idee-erfassen` · Pull Request: #4

## Ausgangslage

Arbeitsweise, nichtfunktionale Anforderungen und Technologie-Stack sind festgelegt (zuletzt
[2026-12-08-entscheidung-dokumentieren-technologie-stack.md](2026-12-08-entscheidung-dokumentieren-technologie-stack.md)).
Das Brainstorming war noch leer. In dieser Sitzung wurden die ersten Ideen gesammelt, ohne Bewertung.

## Ergebnisse

Sieben Ideen in [docs/brainstorming.md](../brainstorming.md):

| Nr. | Titel | Kern |
|-----|-------|------|
| I-001 | To-do-Liste je Elternteil mit Kategorien | Getrennte Listen pro Elternteil, Kategorien wie Haushalt, Kinder, Schule, Gesundheit, Behörden/Finanzen, Einkauf |
| I-002 | Einkaufsliste mit Bildern, auch für Kinder bedienbar | Eine gemeinsame Liste; Kinder fügen per Bild hinzu, abgehakt wird auf dem Handy eines Erwachsenen |
| I-003 | Jahres-Ferienplaner mit Betreuungsübersicht | Schulferien automatisch, Hort-/Kita-Schließzeiten pro Kind manuell, Urlaub der Eltern, Betreuungslücken sichtbar |
| I-004 | Akku-Anzeige: Wie voll ist jeder gerade? | Jeder stellt seinen Füllstand selbst ein (beim Heimkommen am Tablet), alle sehen alle |
| I-005 | Wochenkalender mit Bildern für Kinder | Auf dem Küchen-Tablet, Bilder statt Text, Bearbeiten nur über Button, Woche grob, Tag mit Details (Abholen, Essen) |
| I-006 | Rezepte mit Zutaten: Essenswunsch und Einkaufsliste | Alle wünschen per Antippen, nach Bestätigung durch Erwachsene werden ausgewählte Zutaten auf die Einkaufsliste gesetzt; Import aus dem Internet interessant |
| I-007 | Vorratsübersicht per Foto vom Kassenzettel (Zukunft) | Kassenzettel fotografieren, App weiß, was im Haus ist; ausdrücklich für später |

Querbezüge: I-006 baut auf I-002 auf, I-007 auf I-006 und I-002. I-005 zeigt Essen (I-006) und könnte Ferien und
Schließtage (I-003) anzeigen.

## Entscheidungen

Fachliche Festlegungen von Melanie innerhalb der Ideen (keine Priorisierung):

- **Das Kinder-Tablet hängt in der Küche** und ist das gemeinsame Familiengerät. Kinderfunktionen (I-002, I-004,
  I-005, I-006) laufen dort. Es gilt NFA-54.
- **I-001:** Im ersten Schritt getrennte Listen je Elternteil. Gemeinsame Sicht und Zuweisen erst später.
- **I-002:** Eine gemeinsame Liste. Die Abhak-Ansicht muss zunächst nicht kinderfreundlich sein.
- **I-003:** Schulferien automatisch übernehmen. Schließzeiten von Hort und Kita werden manuell und pro Kind gepflegt.
- **I-004:** Jeder sieht alle Akkus. Vorerst nur der Füllstand, ohne Grund.
- **I-005:** Kinder dürfen bearbeiten, aber nur bewusst über einen Bearbeiten-Button. Kein einfaches Verschieben.
- **I-006:** Zutaten kommen erst nach Bestätigung auf die Einkaufsliste, und zwar nur die von Hand ausgewählten.

## Offene Punkte

- Bei I-001, I-002, I-003, I-006 und I-007 sind **Problem und Beispiel von Claude angenommen** (typische Fälle).
  Melanie kann sie im Pull Request korrigieren.
- **I-003:** Sollen weitere Betreuungspersonen (Großeltern, Ferienbetreuung) eingetragen werden können?
- **I-007:** Wie erfährt die App, dass etwas verbraucht ist? Wofür wird die Vorratsübersicht vor allem genutzt?
  Die Texterkennung müsste ohne Cloud laufen (NFA-20).
- Aus dem vorherigen Ergebnisdokument weiterhin offen: Entscheidungen zu Datenbank, Hosting zu Hause und
  Erreichbarkeit von unterwegs (NFA-28).

## Nächster Schritt

Nach Merge von PR #4: „Starte `backlog-priorisieren` für die Ideen I-001 bis I-007.“
