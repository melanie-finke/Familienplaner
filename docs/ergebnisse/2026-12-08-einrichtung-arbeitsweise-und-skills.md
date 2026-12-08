# Ergebnis: Einrichtung – Arbeitsweise und Skills

Datum: 08.12.2026 · Skill: – (Projekteinrichtung) · Pull Request: #1

## Ausgangslage

Neues, leeres Projekt „Familienplaner“. Ziel der Sitzung: Arbeitsweise festlegen, bevor das Brainstorming beginnt.

## Ergebnisse

- Repository https://github.com/melanie-finke/Familienplaner eingerichtet, lokaler Checkout unter
  `C:\Privat\Familienplaner`. Claude hat über die Claude-GitHub-App Schreibzugriff (Branches pushen, PRs eröffnen).
- [docs/arbeitsweise.md](../arbeitsweise.md): Rollen, Branches, Ablauf, Commits, Sprache, Datenschutz.
- Fünf Skills unter `.claude/skills/`: `idee-erfassen`, `backlog-priorisieren`, `feature-spezifizieren`,
  `funktion-umsetzen`, `entscheidung-dokumentieren`.
- Ablage-Struktur: [brainstorming.md](../brainstorming.md), [backlog.md](../backlog.md),
  [spezifikationen/](../spezifikationen/), [entscheidungen/](../entscheidungen/), [ergebnisse/](./).

## Entscheidungen

- **Zusammenarbeit über GitHub**: Claude arbeitet auf Branches und eröffnet Pull Requests; Melanie reviewt und merged.
- **Branch-Modell**: `main` + `feature/…`, `fix/…`, `docs/…`; nie direkt auf `main` (einzige Ausnahme: Initial-Commit).
- **Doku im Repo als Markdown**, nicht in Issues oder externen Tools.
- **Sprache**: Doku, PRs und App-Oberfläche Deutsch; Code und Commit-Nachrichten Englisch.
- **Fachliche Spezifikation** als eigener Schritt vor jeder Umsetzung.
- **Ergebnisdokument nach jedem Skill**, danach wird der Kontext geleert; neue Sitzungen knüpfen nur über das Repo an.

## Offene Punkte

- Pull Request #1 reviewen und mergen, danach lokal `git pull`.
- Technologie der App ist noch offen (wird später mit `entscheidung-dokumentieren` geklärt).

## Nächster Schritt

Nach dem Merge von PR #1: „Starte `idee-erfassen` – ich möchte mit dem Brainstorming beginnen.“
