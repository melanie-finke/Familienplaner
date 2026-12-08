# 0001 – Technologie-Stack

Datum: 08.12.2026 · Status: vorgeschlagen

## Kontext

Der Familienplaner braucht eine technische Grundlage, bevor die erste Funktion spezifiziert und umgesetzt wird.
Maßgebliche nichtfunktionale Anforderungen (siehe [nichtfunktionale-anforderungen.md](../nichtfunktionale-anforderungen.md)):

- **NFA-01 bis NFA-04**: läuft auf Android, iPhone und PC, eine gemeinsame Codebasis, responsive Oberfläche.
- **NFA-05, NFA-54**: Kinderbereiche voll auf dem Tablet nutzbar, auch bei einer Sehschärfe von ca. 60 %.
- **NFA-20, NFA-22, NFA-26**: Betrieb zu Hause (Self-Hosting), Anmeldung und HTTPS, kein VPN.
- **NFA-40**: wichtige Informationen auch offline ansehen (SOLL).
- **NFA-71, NFA-72**: wenig Pflegeaufwand, quelloffene Bausteine.
- **NFA-83** (ursprüngliche Fassung): Melanie (Java-Entwicklerin) muss den Code verstehen können. Hauptsprache ist
  Java, andere Sprachen nur wo unvermeidbar und so wenig wie möglich (MUSS). Mit dieser Entscheidung angepasst,
  siehe unten.

Gemeinsame Basis aller betrachteten Optionen: ein **Java-Server mit Spring Boot** (Java 21 LTS, Maven) zu Hause und
eine **installierbare Web-App (PWA)**, die auf allen Geräten im Browser läuft und auf den Startbildschirm gelegt
werden kann (kein App-Store nötig). Die Optionen unterscheiden sich darin, wie die Oberfläche gebaut wird.

## Betrachtete Optionen

### A) Spring Boot + Thymeleaf + htmx (serverseitige HTML-Seiten)

- ➕ Fast ausschließlich Java, HTML und CSS; nur ein kleiner Service Worker in JavaScript → NFA-83 sehr gut erfüllt.
- ➕ Offline-Ansicht über zwischengespeicherte Seiten möglich (NFA-40).
- ➕ Volle Kontrolle über HTML/CSS für die Kinderansicht (NFA-54); leichtgewichtig (NFA-71/72).
- ➖ App-artige Bedienung (Gesten, Drag-and-drop) aufwendiger; offline nur Ansehen, kein Bearbeiten.

### B) Spring Boot + Vaadin Flow (Oberfläche in Java)

- ➕ Praktisch 100 % Java (NFA-83 optimal).
- ➖ Oberfläche braucht ständige Serververbindung → NFA-40 nicht erfüllbar.
- ➖ Standardkomponenten müssen für NFA-54 stark umgestaltet werden; höherer Speicherbedarf auf dem Server.

### C) Spring Boot (REST-Schnittstelle) + eigenes Frontend in TypeScript

- ➕ Maximale Flexibilität bei der Oberfläche, sehr app-artige Bedienung möglich.
- ➕ Offline-Ansicht und später sogar Offline-Bearbeitung möglich (NFA-40, NFA-41).
- ➕ Klare Trennung von Server und Oberfläche erleichtert spätere Erweiterungen (NFA-13, NFA-81).
- ➖ Ein großer Teil des Codes (die Oberfläche) ist in TypeScript → widerspricht der ursprünglichen NFA-83.
- ➖ Zweite Build-Kette (Node.js/npm) mit schnelllebigen Abhängigkeiten → mehr Pflegeaufwand (NFA-71).

Verworfen: native bzw. Multiplattform-Apps (Kotlin/Compose Multiplatform, Flutter), weil nicht Java und
App-Store bzw. Sideloading nötig.

Claudes Empfehlung war Option A, weil sie NFA-83 am besten erfüllt und NFA-40 trotzdem abdeckt.

## Entscheidung

Melanie hat sich für **Option C** entschieden:

- **Server**: Java 21 (LTS), Spring Boot, Maven; stellt eine REST-Schnittstelle (JSON) bereit.
- **Oberfläche**: Single-Page-App in **TypeScript**, ausgeliefert als **PWA** (Startbildschirm, Service Worker für
  die Offline-Ansicht).
- **Frontend-Framework**: **Angular** (von Melanie bestätigt). Es kommt mit Klassen, Dependency Injection, strenger
  Typisierung, fester Projektstruktur und eingebautem PWA-Modul Java/Spring am nächsten. Betrachtete Alternativen:
  Vue (leicht lesbar, aber weniger vorgegebene Struktur), React (größtes Ökosystem, aber JSX und viele
  Zusatzbibliotheken → mehr Pflege), Svelte (sehr schlank, aber kleines Ökosystem und Bruch der API mit Version 5),
  Lit/Preact (zu wenig fertige Bausteine).
- **Ein Build**: Das Frontend wird über Maven mitgebaut (z. B. `frontend-maven-plugin`) und vom Spring-Boot-Server
  ausgeliefert, sodass zu Hause nur **ein** Programm läuft.

**Anpassung von NFA-83:** Weil Option C TypeScript für die gesamte Oberfläche nutzt, wurde NFA-83 mit dieser
Entscheidung angepasst: Server und Fachlogik (inkl. Rechteprüfung und Datenschutz) ausschließlich in Java; die
Oberfläche in TypeScript mit einem verbreiteten Framework, „dünn“ (keine Geschäftsregeln), strikt typisiert und mit
möglichst wenigen Zusatzbibliotheken.

## Konsequenzen

Positiv:

- Gestaltungsfreiheit für die Kinderansicht (NFA-54) und eine app-artige Bedienung auf Handy und Tablet.
- Offline-Ansicht ist gut machbar; spätere Offline-Bearbeitung bleibt möglich.
- Die REST-Schnittstelle trennt Fachlogik (Java) und Oberfläche sauber; Fachlogik, Rechte (NFA-12) und Datenschutz
  liegen vollständig im Java-Teil.

Negativ / schwerer:

- Melanie muss sich in TypeScript und das Frontend-Framework einarbeiten, um die Oberfläche zu verstehen.
  Gegenmaßnahmen: strikte Typisierung, keine exotischen Bibliotheken, Geschäftslogik nur im Java-Server,
  die Oberfläche bleibt „dünn“.
- Zwei Werkzeugketten (Maven und npm) und zwei Testwelten (JUnit und Frontend-Tests) für NFA-80.
- Höherer Pflegeaufwand durch npm-Abhängigkeiten; Updates sollten gebündelt und möglichst automatisiert werden.

Folgeentscheidungen (eigene Dateien): Datenbank, Server-Hardware und Hosting zu Hause, Erreichbarkeit von unterwegs
(NFA-28), Anmeldung.
