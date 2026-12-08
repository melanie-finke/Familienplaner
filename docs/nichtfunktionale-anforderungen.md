# Nichtfunktionale Anforderungen

Stand: 08.12.2026 · gilt für das gesamte Projekt

Diese Anforderungen gelten für **jede** Funktion. Spezifikationen (`docs/spezifikationen/`) und
Technikentscheidungen (`docs/entscheidungen/`) müssen sie einhalten oder eine Abweichung ausdrücklich begründen.

**Verbindlichkeit:** **MUSS** = zwingend · **SOLL** = Ziel, Abweichung nur mit Begründung · **KANN** = wünschenswert

**Status:** ✅ festgelegt (von Melanie bestätigt) · ❓ Annahme (noch zu bestätigen) ·
⏸ später (bewusst nicht in Version 1; wird vor Einführung erneut bewertet)

## 1. Plattform

| ID | Anforderung | Verbindl. | Status |
|----|-------------|-----------|--------|
| NFA-01 | Die App läuft auf **Android**. | MUSS | ✅ |
| NFA-02 | Keine Plattformabhängigkeit: Die App ist nicht an ein Betriebssystem oder einen Gerätehersteller gebunden und läuft auch auf iPhone und am PC (z. B. im Browser). | MUSS | ✅ |
| NFA-03 | Eine gemeinsame Codebasis für alle Plattformen, keine getrennten Apps je Betriebssystem. | SOLL | ✅ |
| NFA-04 | Die Oberfläche passt sich an Handy, Tablet und PC-Bildschirm an (responsiv). | MUSS | ✅ |
| NFA-05 | Alle Bereiche für Kinder sind auf einem **Tablet** voll nutzbar (Kinder nutzen die App vor allem dort). | MUSS | ✅ |

## 2. Nutzer und Rollen

| ID | Anforderung | Verbindl. | Status |
|----|-------------|-----------|--------|
| NFA-10 | Mehrere Familienmitglieder nutzen die App: **beide Elternteile und die Kinder von Anfang an**. Eltern haben einen eigenen Zugang; Kinder sind als Familienmitglieder angelegt und nutzen in Version 1 ohne eigene Anmeldung die gemeinsame Kinderansicht auf dem Küchen-Tablet. *(Angepasst am 08.12.2026 mit Spezifikation [001](spezifikationen/001-grundgeruest.md).)* | MUSS | ✅ |
| NFA-11 | Rollen ab der ersten Version: **Elternteil** (voller Zugriff) und **Kind** (eingeschränkte, kindgerechte Ansicht). | MUSS | ✅ |
| NFA-13 | Weitere Rollen (z. B. Großeltern, Betreuungspersonen) mit begrenzter Sicht lassen sich später ergänzen, ohne die Architektur umzubauen. | SOLL | ✅ |
| NFA-14 | Die Kinderansicht kommt mit wenig Text aus: Symbole und Farben unterstützen den Text, ersetzen ihn aber nicht (siehe NFA-54). | SOLL | ✅ |
| NFA-12 | Sensible Inhalte (z. B. Gesundheit, Anträge, Behördenkontakte) sind nur für berechtigte Rollen sichtbar. | MUSS | ✅ |

## 3. Datenschutz und Sicherheit

| ID | Anforderung | Verbindl. | Status |
|----|-------------|-----------|--------|
| NFA-20 | Die App wird **bei uns zu Hause betrieben** (Self-Hosting); Familiendaten werden nicht bei Cloud-Anbietern gespeichert. | MUSS | ✅ |
| NFA-26 | **Kein VPN.** Der Zugang ist für die Familie ohne zusätzliche Technik nutzbar; geschützt wird er über die Anmeldung (NFA-22). | MUSS | ✅ |
| NFA-28 | Ist der Server von außerhalb des Heimnetzes erreichbar, gelten zusätzlich: starke Passwörter, Sperre nach mehreren Fehlversuchen, automatische Sicherheitsupdates. | MUSS | ✅ |
| NFA-27 | Werden Push-Nachrichten eingeführt (siehe NFA-42): Nachrichten, die über fremde Dienste laufen (z. B. Push-Dienst des Handy-Herstellers), enthalten keine sensiblen Inhalte – oder es wird ein selbst betriebener Push-Dienst genutzt. | MUSS | ⏸ |
| NFA-21 | Die Verarbeitung richtet sich nach der DSGVO; es werden nur Daten erhoben, die für eine Funktion nötig sind (Datensparsamkeit). | MUSS | ✅ |
| NFA-22 | **Zugriff nur nach Anmeldung**; Datenübertragung ausschließlich verschlüsselt (HTTPS/TLS). | MUSS | ✅ |
| NFA-23 | Keine Werbung, kein Tracking, keine Weitergabe von Daten an Dritte. | MUSS | ✅ |
| NFA-24 | Zugangsdaten und Schlüssel liegen nie im Repository (siehe Arbeitsweise). | MUSS | ✅ |
| NFA-25 | Hochgeladene Dokumente (z. B. Befunde, Bescheide) werden verschlüsselt gespeichert. | SOLL | ✅ |

## 4. Datenhaltung und Backup

| ID | Anforderung | Verbindl. | Status |
|----|-------------|-----------|--------|
| NFA-30 | Es gibt regelmäßige, automatische Sicherungen; eine Wiederherstellung ist dokumentiert und wurde mindestens einmal getestet. **Nicht in Version 1.** | MUSS | ⏸ |
| NFA-33 | Zusätzlich zur Sicherung zu Hause gibt es eine verschlüsselte Sicherung an einem zweiten Ort (z. B. externe Festplatte außer Haus), damit Daten bei Defekt, Brand oder Diebstahl nicht verloren gehen. **Nicht in Version 1.** | SOLL | ⏸ |
| NFA-31 | Alle Daten lassen sich in einem offenen Format exportieren (z. B. CSV, iCal, PDF), damit kein Anbieter-Lock-in entsteht. | SOLL | ✅ |
| NFA-32 | Daten einzelner Personen lassen sich vollständig löschen. | MUSS | ✅ |

## 5. Verfügbarkeit und Offline

| ID | Anforderung | Verbindl. | Status |
|----|-------------|-----------|--------|
| NFA-40 | Wichtige Informationen (z. B. heutige Termine, Unterlagen für einen Termin) lassen sich auch ohne Internetverbindung **ansehen**. | SOLL | ✅ |
| NFA-41 | Änderungen mehrerer Familienmitglieder werden zuverlässig zusammengeführt; es gehen keine Einträge verloren. | MUSS | ✅ |
| NFA-42 | Erinnerungen (z. B. an Termine, Fristen) kommen als Push-Benachrichtigung auf dem Handy an. **Nicht in Version 1** – Erinnerungen werden zunächst in der App angezeigt. | SOLL | ⏸ |

## 6. Bedienbarkeit

| ID | Anforderung | Verbindl. | Status |
|----|-------------|-----------|--------|
| NFA-50 | Die Oberfläche ist komplett auf Deutsch. | MUSS | ✅ |
| NFA-51 | Häufige Aktionen (Termin oder Aufgabe anlegen, Heute ansehen) sind auf dem Handy mit wenigen Fingertipps erreichbar – Ziel: höchstens 3. | SOLL | ✅ |
| NFA-52 | Die App ist ohne Anleitung bedienbar, auch für technikferne Personen und Kinder (sofern für sie freigegeben). | SOLL | ✅ |
| NFA-53 | Grundlegende Barrierefreiheit in der ganzen App: gut lesbare Schriftgrößen, ausreichende Kontraste, Bedienung mit Bildschirmleser möglich. | SOLL | ✅ |
| NFA-54 | **Alle für Kinder wichtigen Elemente funktionieren für ein Kind mit Sehschärfe (Visus) von ca. 60 % auf dem Tablet** – ohne Vergrößerungshilfe und ohne Hilfe Erwachsener. | MUSS | ✅ |

Umsetzung von **NFA-54** – Prüfkriterien für jede Kinderansicht (Werte bei Bedarf mit Augenarzt oder
Sehfrühförderung nachschärfen):

- Fließtext mindestens ca. **24 px**, Überschriften und wichtige Angaben (Uhrzeit, Aufgabe) deutlich größer;
  klare, serifenlose Schrift, kein Kursiv, keine Großbuchstaben-Blöcke.
- **Hoher Kontrast**: mindestens 7 : 1 für Text (WCAG-Stufe AAA), mindestens 3 : 1 für Symbole und Bedienelemente.
- **Große Tippflächen**: mindestens ca. 64 × 64 px (etwa 1 cm) mit genügend Abstand.
- Information nie **nur** über Farbe; Symbole sind groß, einfach und eindeutig.
- Wenige Elemente pro Bildschirm, ruhiger Hintergrund, kein Text auf Bildern.
- Die Ansicht bleibt bei 200 % Systemvergrößerung bedienbar, ohne dass Inhalte abgeschnitten werden.
- Abnahme: Jede Kinderfunktion wird vor dem Merge auf dem echten Familien-Tablet ausprobiert.

## 7. Leistung

| ID | Anforderung | Verbindl. | Status |
|----|-------------|-----------|--------|
| NFA-60 | Die App ist auf einem gängigen Handy innerhalb von ca. 3 Sekunden nutzbar; Bildschirmwechsel fühlen sich flüssig an (unter 1 Sekunde). | SOLL | ✅ |

## 8. Kosten und Betrieb

| ID | Anforderung | Verbindl. | Status |
|----|-------------|-----------|--------|
| NFA-70 | Laufende Kosten möglichst gering, Ziel: höchstens ca. 10 € pro Monat (Strom des Servers zu Hause eingerechnet); einmalige Hardwarekosten werden bei der Technikentscheidung bewertet. | SOLL | ✅ |
| NFA-71 | Der Betrieb zu Hause erfordert im Alltag keine regelmäßige technische Pflege; Updates und Sicherheitsupdates lassen sich mit wenigen Schritten bzw. automatisch einspielen. | SOLL | ✅ |
| NFA-72 | Bevorzugt quelloffene Bausteine; keine Abhängigkeit von kostenpflichtigen Lizenzen. | SOLL | ✅ |

## 9. Wartbarkeit und Qualität

| ID | Anforderung | Verbindl. | Status |
|----|-------------|-----------|--------|
| NFA-80 | Akzeptanzkriterien jeder Spezifikation sind, wo sinnvoll möglich, durch automatisierte Tests abgedeckt. | MUSS | ✅ |
| NFA-81 | Der Code ist modular, sodass Funktionen unabhängig voneinander ergänzt werden können. | SOLL | ✅ |
| NFA-82 | Code, Bezeichner und Kommentare auf Englisch; Doku auf Deutsch (siehe Arbeitsweise). | MUSS | ✅ |
| NFA-83 | **Melanie (Java-Entwicklerin) kann den Quellcode bei Bedarf verstehen.** **Server und Fachlogik** (inkl. Rechteprüfung und Datenschutz) sind ausschließlich in **Java**. Die **Oberfläche** ist in **TypeScript** mit einem verbreiteten Framework umgesetzt; sie bleibt „dünn“ (Anzeige und Eingabe, keine Geschäftsregeln) und verwendet strikte Typisierung und möglichst wenige Zusatzbibliotheken. Weitere Sprachen nur, wo unvermeidbar. *(Angepasst am 08.12.2026 mit Entscheidung [0001](entscheidungen/0001-technologie-stack.md).)* | MUSS | ✅ |

## Änderungen

Neue oder geänderte Anforderungen laufen per Pull Request. Ändert sich eine Anforderung, die eine bestehende
Entscheidung oder Spezifikation betrifft, wird diese mit angepasst bzw. als offene Frage vermerkt.
