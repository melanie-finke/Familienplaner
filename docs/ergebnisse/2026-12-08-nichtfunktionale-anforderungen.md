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
- **Zugang** (NFA-22, NFA-26): Schutz über Anmeldung und HTTPS, **kein VPN** (technisch zu aufwendig).
- **Bewusst nicht in Version 1** (⏸): Push-Benachrichtigungen (NFA-42, NFA-27) – Erinnerungen zunächst nur in der
  App; Datensicherung (NFA-30, NFA-33).

## Offene Punkte

- Prüfkriterien zu NFA-54 (Schriftgröße ≥ 24 px, Kontrast 7 : 1, Tippflächen ≥ 64 px usw.) sind Vorschläge von
  Claude – ggf. mit Augenarzt oder Sehfrühförderung abstimmen.
- Folgen aus dem Betrieb zu Hause, als Annahmen aufgenommen und noch zu bestätigen:
  - Soll die App auch **von unterwegs** erreichbar sein oder nur im Heim-WLAN? Bei Erreichbarkeit von außen
    gelten zusätzliche Schutzmaßnahmen (NFA-28). Klärung spätestens bei der Technikentscheidung.
  - Laufende Kosten inkl. Strom; Hardwarekosten werden bei der Technikentscheidung bewertet (NFA-70).
- Ohne Datensicherung können Daten bei einem Defekt des Servers verloren gehen; der Datenexport (NFA-31) bietet
  eine einfache Absicherung. NFA-30/33 vor dem Alltagseinsatz erneut bewerten.
- Alle übrigen mit ❓ markierten Anforderungen sind Vorschläge von Claude.

## Nächster Schritt

Nach Review und Merge von PR #2: „Starte `idee-erfassen` – ich möchte mit dem Brainstorming beginnen.“
