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
- **Java** (NFA-83): Melanie ist Java-Entwicklerin und muss den Quellcode bei Bedarf verstehen können; Hauptsprache
  Java, andere Sprachen nur wo unvermeidbar.
- **Alle übrigen Vorschläge** von Claude wurden von Melanie bestätigt (✅), einschließlich der Prüfkriterien zu NFA-54.

## Offene Punkte

- Soll die App auch **von unterwegs** erreichbar sein oder nur im Heim-WLAN? Bei Erreichbarkeit von außen gelten
  zusätzliche Schutzmaßnahmen (NFA-28). Klärung bei der Technikentscheidung.
- Ohne Datensicherung können Daten bei einem Defekt des Servers verloren gehen; der Datenexport (NFA-31) bietet
  eine einfache Absicherung. NFA-30/33 vor dem Alltagseinsatz erneut bewerten.

## Nächster Schritt

Nach Merge von PR #2: „Starte `entscheidung-dokumentieren` für den Technologie-Stack (Java, NFA-83).“
