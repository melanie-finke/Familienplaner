# Ergebnis: feature-spezifizieren – Grundgerüst

Datum: 08.12.2026 · Skill: `feature-spezifizieren` · Pull Request: #6

## Ausgangslage

Der Backlog ist priorisiert, Eintrag #1 ist das Grundgerüst (Familienmitglieder, Rollen, Anmeldung, Küchen-Tablet),
siehe [2026-12-08-backlog-priorisieren-erste-priorisierung.md](2026-12-08-backlog-priorisieren-erste-priorisierung.md).
Der Technologie-Stack ist entschieden ([0001](../entscheidungen/0001-technologie-stack.md)).

## Ergebnisse

- Spezifikation [001 – Grundgerüst](../spezifikationen/001-grundgeruest.md), Status **Entwurf**: Ziel, User Stories,
  Abläufe (Ersteinrichtung, Anmeldung, Küchen-Tablet einrichten, Eltern am Tablet, Kinderansicht), Sonderfälle,
  fachliche Regeln mit NFA-Bezug, 18 Akzeptanzkriterien, Abgrenzung, offene Fragen.
- [NFA-10](../nichtfunktionale-anforderungen.md) angepasst: Kinder ohne eigenen Zugang in Version 1.
- Backlog #1 bleibt „offen“, bis Melanie die Spezifikation abstimmt.

## Entscheidungen

- **Kinder ohne Anmeldung:** Das Küchen-Tablet zeigt allen Kindern dieselbe Kinderansicht – einfach und kindgerecht.
  Kinder bleiben als Familienmitglieder angelegt, damit Funktionen ihnen Einträge zuordnen können.
- **Eltern am Küchen-Tablet mit Symbol + PIN**, Rückkehr in den Familienmodus nach 2 Minuten ohne Bedienung –
  von den Eltern einstellbar (1 bis 30 Minuten); der Familienmodus selbst bleibt dauerhaft aktiv. Auf eigenen
  Geräten Benutzername + Passwort.
- **Kinder nur am Küchen-Tablet**, keine eigenen Geräte in Version 1.
- **Angaben je Mitglied:** Name, Rolle, Farbe, Symbol oder Foto – kein Geburtsdatum.
- **Ersteinrichtung in der App:** Der erste Aufruf legt das erste Elternkonto an.
- **Küchen-Tablet** wird von einem Elternteil freigegeben und ist widerrufbar; mehrere Tablets sind erlaubt.
- **Vergessene Zugangsdaten:** Der andere Elternteil setzt zurück; 5 Fehlversuche → 5 Minuten Sperre; Notfall-Zugang
  am Server, falls beide nichts mehr wissen.
- **Nicht in Version 1:** weitere Rollen (Großeltern, Betreuung), Zwei-Faktor-Anmeldung. Eltern dürfen die
  Kinderansicht auf ihren Geräten öffnen.

## Offene Punkte

- Melanies Review und Zustimmung zum Entwurf in PR #6; danach Status „abgestimmt“ und Backlog #1 „spezifiziert“
  mit Link.
- Erreichbarkeit von unterwegs (NFA-28) – Technikentscheidung zum Hosting.
- Technische Ausgestaltung des Notfall-Zugangs am Server.
- Konkrete Symbolauswahl; Prüfung auf dem Familien-Tablet (NFA-54).
- Sitzungsdauer am eigenen Gerät: 30 Tage – passend?
- Vor der Umsetzung fehlen weiterhin die Entscheidungen zu Datenbank und Hosting zu Hause.

## Nächster Schritt

Nach Abstimmung und Merge von PR #6: „Starte `feature-spezifizieren` für Backlog #2 (Ferienplaner).“
