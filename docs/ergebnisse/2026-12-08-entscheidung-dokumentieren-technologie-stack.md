# Ergebnis: entscheidung-dokumentieren – Technologie-Stack

Datum: 08.12.2026 · Skill: `entscheidung-dokumentieren` · Pull Request: #3

## Ausgangslage

Die nichtfunktionalen Anforderungen sind festgelegt (PR #2, siehe
[2026-12-08-nichtfunktionale-anforderungen.md](2026-12-08-nichtfunktionale-anforderungen.md)). Als Nächstes sollte
der Technologie-Stack entschieden werden, mit Java als Hauptsprache (NFA-83).

## Ergebnisse

- [Entscheidung 0001 – Technologie-Stack](../entscheidungen/0001-technologie-stack.md), Status **vorgeschlagen**.
- [NFA-83](../nichtfunktionale-anforderungen.md) angepasst (Java für Server und Fachlogik, TypeScript für die Oberfläche).
- Betrachtet wurden drei Optionen, jeweils mit Spring Boot (Java 21) und PWA:
  A) Thymeleaf + htmx, B) Vaadin Flow, C) TypeScript-Frontend. Native Apps wurden verworfen.

## Entscheidungen

- **Option C** (Melanie): Spring-Boot-Server mit REST-Schnittstelle und TypeScript-Frontend als PWA, mit Maven
  mitgebaut und vom Server ausgeliefert. Begründung laut Optionsvergleich: Gestaltungsfreiheit (Kinderansicht
  NFA-54), app-artige Bedienung, gute Offline-Fähigkeit. Claudes Empfehlung war Option A (näher an NFA-83).
- **Angular** als Frontend-Framework (Melanie): Struktur und Konzepte (Klassen, Dependency Injection, Services) sind
  Spring am ähnlichsten. Verglichen mit Vue, React, Svelte und Lit/Preact.
- **NFA-83 angepasst** (Melanie): Server und Fachlogik ausschließlich in Java, Oberfläche in TypeScript, „dünn“ und
  strikt typisiert. Damit ist Option C mit den NFAs vereinbar.
- **Status „vorgeschlagen“** (Melanie): Die Annahme erfolgt beim Review des Pull Requests.

## Offene Punkte

- Beim Review den Status von Entscheidung 0001 auf „angenommen“ setzen.
- Folgeentscheidungen: Datenbank, Server-Hardware/Hosting zu Hause, Erreichbarkeit von unterwegs (NFA-28), Anmeldung.

## Nächster Schritt

Nach Merge von PR #3: „Starte `entscheidung-dokumentieren` für Datenbank und Hosting
zu Hause (inkl. Erreichbarkeit von unterwegs).“
