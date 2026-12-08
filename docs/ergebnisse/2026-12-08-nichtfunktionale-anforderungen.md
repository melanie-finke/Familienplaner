# Ergebnis: Nichtfunktionale Anforderungen

Datum: 08.12.2026 · Skill: – (projektweite Festlegung) · Pull Request: #2

## Ausgangslage

Arbeitsweise und Skills sind festgelegt (siehe
[2026-12-08-einrichtung-arbeitsweise-und-skills.md](2026-12-08-einrichtung-arbeitsweise-und-skills.md)).
Vor dem Brainstorming sollten projektweite Leitplanken festgelegt werden.

## Ergebnisse

- [docs/nichtfunktionale-anforderungen.md](../nichtfunktionale-anforderungen.md) mit 37 Anforderungen in neun
  Bereichen: Plattform, Nutzer und Rollen, Datenschutz und Sicherheit, Datenhaltung und Backup, Verfügbarkeit und
  Offline, Bedienbarkeit, Leistung, Kosten und Betrieb, Wartbarkeit.
- Jede Anforderung hat eine Verbindlichkeit (MUSS/SOLL/KANN) und einen Status (✅ festgelegt / ❓ Annahme).
- Konkrete Prüfkriterien für kindgerechte Ansichten bei eingeschränkter Sehschärfe (zu NFA-54).
- Die Skills `feature-spezifizieren`, `entscheidung-dokumentieren` und `funktion-umsetzen` prüfen gegen die NFAs;
  Verweis in `CLAUDE.md` und `README.md`.

## Entscheidungen

Von Melanie festgelegt (✅):

- **Plattform** (NFA-01, NFA-02): Muss auf Android laufen, keine Plattformabhängigkeit.
- **Nutzer** (NFA-10, NFA-11): Eltern **und Kinder von Anfang an**, Rollen „Elternteil“ und „Kind“ ab der ersten Version.
- **Tablet für Kinder** (NFA-05): Kinderbereiche müssen auf dem Tablet voll nutzbar sein.
- **Sehschärfe** (NFA-54): Alle für Kinder wichtigen Elemente müssen bei einem Visus von ca. 60 % auf dem Tablet
  funktionieren – höchste Priorität für alle Kinderfunktionen.
- **Datenort** (NFA-20): Betrieb **bei uns zu Hause** (Self-Hosting), keine Cloud-Anbieter.

## Offene Punkte

- Prüfkriterien zu NFA-54 (Schriftgröße ≥ 24 px, Kontrast 7 : 1, Tippflächen ≥ 64 px usw.) sind Vorschläge von
  Claude – ggf. mit Augenarzt oder Sehfrühförderung abstimmen.
- Folgen aus dem Betrieb zu Hause, als Annahmen aufgenommen und noch zu bestätigen:
  - Zugriff von unterwegs nur über gesicherten Zugang wie VPN (NFA-26).
  - Push-Benachrichtigungen auf Android laufen normalerweise über einen Dienst des Herstellers – daher keine
    sensiblen Inhalte darin oder ein eigener Push-Dienst (NFA-27).
  - Zweite, verschlüsselte Sicherung außer Haus gegen Defekt, Brand oder Diebstahl (NFA-33).
  - Laufende Kosten inkl. Strom; Hardwarekosten werden bei der Technikentscheidung bewertet (NFA-70).
- Alle übrigen mit ❓ markierten Anforderungen sind Vorschläge von Claude.

## Nächster Schritt

Nach Review und Merge von PR #2: „Starte `idee-erfassen` – ich möchte mit dem Brainstorming beginnen.“
