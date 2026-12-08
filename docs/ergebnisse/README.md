# Ergebnisdokumente

Jeder Skill-Durchlauf endet mit einem Ergebnisdokument in diesem Ordner. Danach wird der Kontext geleert
(neuer Chat bzw. `/clear`). Die nächste Sitzung startet ausschließlich mit dem, was im Repo steht. Deshalb muss
das Ergebnisdokument **für sich allein verständlich** sein.

## Dateiname

`JJJJ-MM-TT-<skill>-<kurzname>.md`, z. B. `2026-12-08-idee-erfassen-arzttermine.md`

## Vorlage

```markdown
# Ergebnis: <Skill> – <Thema>

Datum: TT.MM.JJJJ · Skill: `<skill>` · Pull Request: #<n>

## Ausgangslage
Womit die Sitzung gestartet ist (ein bis drei Sätze, ggf. Verweis auf das vorherige Ergebnisdokument).

## Ergebnisse
Was entstanden oder geändert wurde, mit Links auf die Dateien
(z. B. Idee I-004, Backlog-Eintrag #2, Spezifikation 002, Entscheidung 0001).

## Entscheidungen
Was Melanie in dieser Sitzung entschieden hat, jeweils mit kurzer Begründung.

## Offene Punkte
Fragen oder Aufgaben, die noch nicht geklärt sind.

## Nächster Schritt
Genau ein empfohlener nächster Schritt mit Skill, z. B.
„`feature-spezifizieren` für Backlog #1 (Familienkalender)“.
```

## Regeln

- Inhalt auf Deutsch, keine echten Familiendaten (wie überall im Repo).
- Das Ergebnisdokument wird im **selben Branch und Pull Request** committet wie die eigentliche Arbeit.
- Keine Gesprächsprotokolle: nur Ergebnisse, Entscheidungen, Offenes, Nächstes.
- Beim Start eines Skills liest Claude das neueste Ergebnisdokument auf `main` und in offenen Pull Requests,
  um nahtlos anzuknüpfen.
