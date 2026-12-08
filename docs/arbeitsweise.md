# Arbeitsweise

Stand: 06.12.2026

## Rollen

- **Melanie**: Product Owner. Entscheidet, was gebaut wird, reviewt und merged Pull Requests.
- **Claude**: Entwickelt auf Feature-Branches, pusht nach GitHub und eröffnet Pull Requests.

## Repository

- GitHub: https://github.com/melanie-finke/Familienplaner
- Lokaler Checkout: `C:\Privat\Familienplaner`
- Nach jedem Merge lokal aktualisieren: `git switch main && git pull`

## Branches

- `main` enthält nur reviewte, funktionierende Stände. Nicht direkt auf `main` committen.
- Pro Funktion bzw. Änderung ein eigener Branch, abgezweigt von `main`:
  - `feature/<kurzname>` – neue Funktion, z. B. `feature/familienkalender`
  - `fix/<kurzname>` – Fehlerbehebung
  - `docs/<kurzname>` – reine Doku-Änderung
- Branchnamen klein, Englisch oder Deutsch ohne Umlaute, Wörter mit Bindestrich.
- Nach dem Merge wird der Branch gelöscht.

## Ablauf einer Funktion

1. **Idee** landet in [brainstorming.md](brainstorming.md). → Skill `idee-erfassen`
2. **Priorisierung**: Claude schlägt Nutzen, Aufwand und Reihenfolge vor, Melanie entscheidet;
   Ergebnis in [backlog.md](backlog.md). → Skill `backlog-priorisieren`
3. **Fachliche Spezifikation** unter [spezifikationen/](spezifikationen/), von Melanie abgestimmt.
   → Skill `feature-spezifizieren`
4. **Umsetzung**: Claude legt einen Branch an und arbeitet in kleinen Commits. → Skill `funktion-umsetzen`
5. **Pull Request** nach `main` mit Beschreibung: was, warum, wie testen.
6. **Review & Merge** durch Melanie (bevorzugt *Squash and merge*).
7. Backlog-Eintrag auf „erledigt“ setzen.

Technische Grundsatzentscheidungen werden unterwegs mit dem Skill `entscheidung-dokumentieren` festgehalten.

## Ergebnisdokument und Kontext leeren

Jeder Skill-Durchlauf ist eine eigene Sitzung:

1. Am Anfang liest Claude die Arbeitsweise und das neueste Ergebnisdokument in [ergebnisse/](ergebnisse/).
2. Am Ende schreibt Claude ein Ergebnisdokument (Ergebnisse, Entscheidungen, offene Punkte, nächster Schritt) und
   committet es im selben Pull Request.
3. Danach wird der Kontext geleert (neuer Chat bzw. `/clear`). Die nächste Sitzung knüpft nur über das Repo an.

Vorlage und Regeln: [ergebnisse/README.md](ergebnisse/README.md).

## Skills

Die Abläufe oben sind als Claude-Skills im Repo hinterlegt (`.claude/skills/<name>/SKILL.md`) und gelten in jeder
Claude-Sitzung, die mit diesem Repo arbeitet. Änderungen an den Skills laufen wie alles andere per Pull Request.

| Skill | Wofür |
|-------|-------|
| `idee-erfassen` | Neue Idee im Dialog aufnehmen und in `brainstorming.md` eintragen |
| `backlog-priorisieren` | Ideen nach Nutzen/Aufwand bewerten, Reihenfolge abstimmen, `backlog.md` pflegen |
| `feature-spezifizieren` | Backlog-Eintrag zur fachlichen Spezifikation ausarbeiten |
| `funktion-umsetzen` | Spezifizierte Funktion bauen, testen, Pull Request eröffnen |
| `entscheidung-dokumentieren` | Technik- oder Grundsatzentscheidung in `entscheidungen/` festhalten |

## Commits

- Commit-Nachrichten auf Englisch nach [Conventional Commits](https://www.conventionalcommits.org/):
  - `feat: add family calendar view`
  - `fix: correct birthday reminder date`
  - `docs: describe working agreement`
  - `chore: update dependencies`
- Ein Commit = eine logische Änderung.

## Sprache

- **Doku** (README, docs/, Pull-Request-Beschreibungen): Deutsch
- **Code** (Bezeichner, Kommentare) und **Commit-Nachrichten**: Englisch
- **Oberfläche der App**: Deutsch

## Entscheidungen festhalten

Wichtige Entscheidungen (z. B. Wahl der Technologie, Datenspeicherung) kommen als kurze
Datei nach `docs/entscheidungen/`, nummeriert: `0001-<titel>.md` mit den Abschnitten
*Kontext*, *Entscheidung*, *Konsequenzen*.

## Datenschutz

Das Repository enthält **keine echten Familiendaten** (Namen, Gesundheitsdaten, Dokumente).
Testdaten sind erfunden. Zugangsdaten und Schlüssel gehören nie ins Repo.
