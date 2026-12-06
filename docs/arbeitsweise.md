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

1. **Idee** landet in [brainstorming.md](brainstorming.md).
2. **Priorisierung**: Melanie übernimmt sie in [backlog.md](backlog.md) mit Nutzen und Aufwand.
3. **Umsetzung**: Claude legt einen Branch an und arbeitet in kleinen Commits.
4. **Pull Request** nach `main` mit Beschreibung: was, warum, wie testen.
5. **Review & Merge** durch Melanie (bevorzugt *Squash and merge*).
6. Backlog-Eintrag auf „erledigt“ setzen.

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
