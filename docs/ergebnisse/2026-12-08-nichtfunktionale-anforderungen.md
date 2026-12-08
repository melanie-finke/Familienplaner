# Ergebnis: Nichtfunktionale Anforderungen – Entwurf

Datum: 08.12.2026 · Skill: – (projektweite Festlegung) · Pull Request: #2

## Ausgangslage

Arbeitsweise und Skills sind festgelegt (siehe
[2026-12-08-einrichtung-arbeitsweise-und-skills.md](2026-12-08-einrichtung-arbeitsweise-und-skills.md)).
Vor dem Brainstorming sollten projektweite Leitplanken festgelegt werden.

## Ergebnisse

- [docs/nichtfunktionale-anforderungen.md](../nichtfunktionale-anforderungen.md) mit 30 Anforderungen (NFA-01 bis
  NFA-82) in neun Bereichen: Plattform, Nutzer und Rollen, Datenschutz und Sicherheit, Datenhaltung und Backup,
  Verfügbarkeit und Offline, Bedienbarkeit, Leistung, Kosten und Betrieb, Wartbarkeit.
- Jede Anforderung hat eine Verbindlichkeit (MUSS/SOLL/KANN) und einen Status (✅ festgelegt / ❓ Annahme).
- Die Skills `feature-spezifizieren`, `entscheidung-dokumentieren` und `funktion-umsetzen` prüfen gegen die NFAs;
  Verweis in `CLAUDE.md` und `README.md`.

## Entscheidungen

- **Plattformunabhängigkeit** (NFA-01, NFA-02): Die App muss auf Android laufen und darf an keine Plattform
  gebunden sein. ✅ Von Melanie vorgegeben.

## Offene Punkte

Folgende Annahmen hat Claude gesetzt, weil die Fragen offen blieben – im PR bestätigen oder ändern:

- **Nutzer:** Start mit beiden Elternteilen; Rollen für Kinder/Betreuung später, aber architektonisch vorgesehen
  (NFA-10 bis NFA-12).
- **Datenort:** Nur in der EU – selbst betrieben oder EU-Anbieter (NFA-20).
- **Weiteres:** Offline-Ansicht wichtiger Infos als SOLL (NFA-40), Push-Erinnerungen als SOLL (NFA-42),
  Kostenziel höchstens ca. 10 €/Monat (NFA-70), einfache Bedienung auch für Kinder/technikferne Personen (NFA-52).
- Alle übrigen mit ❓ markierten Anforderungen sind Vorschläge von Claude.

Nach Melanies Rückmeldung werden die bestätigten Einträge auf ✅ gesetzt.

## Nächster Schritt

Nach Review und Merge von PR #2: „Starte `idee-erfassen` – ich möchte mit dem Brainstorming beginnen.“
