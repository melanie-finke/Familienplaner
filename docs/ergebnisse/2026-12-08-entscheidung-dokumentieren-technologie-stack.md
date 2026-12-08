# Ergebnis: entscheidung-dokumentieren – Technologie-Stack

Datum: 08.12.2026 · Skill: `entscheidung-dokumentieren` · Pull Request: #3

## Ausgangslage

Die nichtfunktionalen Anforderungen sind festgelegt (PR #2, siehe
[2026-12-08-nichtfunktionale-anforderungen.md](2026-12-08-nichtfunktionale-anforderungen.md)). Als Nächstes sollte
der Technologie-Stack entschieden werden, mit Java als Hauptsprache (NFA-83).

## Ergebnisse

- [Entscheidung 0001 – Technologie-Stack](../entscheidungen/0001-technologie-stack.md), Status **vorgeschlagen**.
- Betrachtet wurden drei Optionen, jeweils mit Spring Boot (Java 21) und PWA:
  A) Thymeleaf + htmx, B) Vaadin Flow, C) TypeScript-Frontend. Native Apps wurden verworfen.

## Entscheidungen

- **Option C** (Melanie): Spring-Boot-Server mit REST-Schnittstelle und TypeScript-Frontend als PWA, mit Maven
  mitgebaut und vom Server ausgeliefert. Begründung laut Optionsvergleich: Gestaltungsfreiheit (Kinderansicht
  NFA-54), app-artige Bedienung, gute Offline-Fähigkeit. Claudes Empfehlung war Option A (näher an NFA-83).
- **Status „vorgeschlagen“** (Melanie): Die Annahme erfolgt beim Review des Pull Requests.

## Offene Punkte

- **Abweichung von NFA-83** (MUSS): Die Oberfläche ist vollständig in TypeScript. Entweder die Begründung in
  Entscheidung 0001 ergänzen oder NFA-83 anpassen (z. B. „Oberfläche in TypeScript erlaubt, Fachlogik nur in Java“).
- **Frontend-Framework** bestätigen; Vorschlag ist Angular (Java/Spring am ähnlichsten).
- Danach Status von 0001 auf „angenommen“ setzen.
- Folgeentscheidungen: Datenbank, Server-Hardware/Hosting zu Hause, Erreichbarkeit von unterwegs (NFA-28), Anmeldung.

## Nächster Schritt

Nach Klärung der offenen Punkte und Merge von PR #3: „Starte `entscheidung-dokumentieren` für Datenbank und Hosting
zu Hause (inkl. Erreichbarkeit von unterwegs).“
