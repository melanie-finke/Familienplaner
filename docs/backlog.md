# Backlog

Priorisierte Funktionen, sortiert nach Priorität. Nutzen und Aufwand jeweils grob: hoch / mittel / gering.
Gepflegt mit dem Skill `backlog-priorisieren`.

| # | Funktion | Idee | Nutzen | Aufwand | Status | Spezifikation |
|---|----------|------|--------|---------|--------|---------------|
| 1 | Grundgerüst: Familienmitglieder, Rollen, Anmeldung, Küchen-Tablet | – | hoch | mittel | spezifiziert | [001](spezifikationen/001-grundgeruest.md) |
| 2 | Jahres-Ferienplaner mit Betreuungsübersicht | [I-003](brainstorming.md#i-003--jahres-ferienplaner-mit-betreuungsübersicht) | hoch | hoch | offen | – |
| 3 | To-do-Liste je Elternteil mit Kategorien | [I-001](brainstorming.md#i-001--to-do-liste-je-elternteil-mit-kategorien) | hoch | gering | offen | – |
| 4 | Einkaufsliste mit Bildern | [I-002](brainstorming.md#i-002--einkaufsliste-mit-bildern-auch-für-kinder-bedienbar) | hoch | mittel | offen | – |
| 5 | Akku-Anzeige | [I-004](brainstorming.md#i-004--akku-anzeige-wie-voll-ist-jeder-gerade) | mittel | gering | offen | – |
| 6 | Wochenkalender mit Bildern für Kinder | [I-005](brainstorming.md#i-005--wochenkalender-mit-bildern-für-kinder) | hoch | hoch | offen | – |
| 7 | Rezepte mit Essenswunsch (ohne Internet-Import) | [I-006](brainstorming.md#i-006--rezepte-mit-zutaten-essenswunsch-und-einkaufsliste) | mittel | mittel | offen | – |
| 8 | Vorratsübersicht per Kassenzettel | [I-007](brainstorming.md#i-007--vorratsübersicht-per-foto-vom-kassenzettel-zukunft) | gering | hoch | offen | – |

Status: offen · spezifiziert · in Arbeit · im Review · erledigt

## Begründung der Reihenfolge

1. **Grundgerüst** – Alle Funktionen brauchen Familienmitglieder mit den Rollen Elternteil und Kind (NFA-10/11),
   eine Anmeldung (NFA-22) und eine Lösung für das gemeinsam genutzte Küchen-Tablet. Als eigener Eintrag, damit
   die erste Fachfunktion nicht nebenbei die Basis mitbauen muss. Die Datenbank ist entschieden
   ([0002](entscheidungen/0002-datenbank.md)); die Entscheidung zum Hosting zu Hause steht noch aus.
2. **Ferienplaner (I-003)** – Bewusst vorgezogen trotz hohem Aufwand: Urlaub und Betreuung für das kommende Jahr
   werden jetzt geplant. Betreuungslücken haben ernste Folgen.
3. **To-do-Liste (I-001)** – Quick Win: hoher Nutzen (verpasste Fristen, Rechnungen), geringer Aufwand, da die
   Listen zunächst getrennt sind.
4. **Einkaufsliste (I-002)** – Häufig genutzt, alle machen mit. Erste Kinderansicht nach NFA-54 und Grundlage
   für I-006.
5. **Akku-Anzeige (I-004)** – Kleiner Aufwand, täglicher, eher weicher Nutzen für alle.
6. **Wochenkalender (I-005)** – Hoher Nutzen, aber aufwendig (Termine, Wiederholungen, Symbole, zwei
   Detailstufen, Bearbeiten-Modus).
7. **Rezepte (I-006)** – Bequemlichkeit, setzt I-002 voraus. Der Internet-Import würde den Aufwand auf hoch
   treiben und ist zunächst ausgeklammert.
8. **Vorratsübersicht (I-007)** – Ausdrücklich für später. Setzt I-002 und I-006 sowie eine Texterkennung ohne
   Cloud (NFA-20) voraus.
