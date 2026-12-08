# Nichtfunktionale Anforderungen

Stand: 08.12.2026 · gilt für das gesamte Projekt

Diese Anforderungen gelten für **jede** Funktion. Spezifikationen (`docs/spezifikationen/`) und
Technikentscheidungen (`docs/entscheidungen/`) müssen sie einhalten oder eine Abweichung ausdrücklich begründen.

**Verbindlichkeit:** **MUSS** = zwingend · **SOLL** = Ziel, Abweichung nur mit Begründung · **KANN** = wünschenswert

**Status:** ✅ festgelegt (von Melanie bestätigt) · ❓ Annahme (noch zu bestätigen)

## 1. Plattform

| ID | Anforderung | Verbindl. | Status |
|----|-------------|-----------|--------|
| NFA-01 | Die App läuft auf **Android**. | MUSS | ✅ |
| NFA-02 | Keine Plattformabhängigkeit: Die App ist nicht an ein Betriebssystem oder einen Gerätehersteller gebunden und läuft auch auf iPhone und am PC (z. B. im Browser). | MUSS | ✅ |
| NFA-03 | Eine gemeinsame Codebasis für alle Plattformen, keine getrennten Apps je Betriebssystem. | SOLL | ❓ |
| NFA-04 | Die Oberfläche passt sich an Handy, Tablet und PC-Bildschirm an (responsiv). | MUSS | ❓ |

## 2. Nutzer und Rollen

| ID | Anforderung | Verbindl. | Status |
|----|-------------|-----------|--------|
| NFA-10 | Mehrere Familienmitglieder können die App mit eigenem Zugang nutzen; Start mit beiden Elternteilen. | MUSS | ❓ |
| NFA-11 | Es gibt Rollen mit unterschiedlichen Rechten (mindestens: Elternteil mit vollem Zugriff, eingeschränkter Zugang z. B. für Kinder oder Betreuungspersonen). Die Rollen müssen nicht in der ersten Version umgesetzt sein, die Architektur muss sie aber zulassen. | SOLL | ❓ |
| NFA-12 | Sensible Inhalte (z. B. Gesundheit, Anträge, Behördenkontakte) sind nur für berechtigte Rollen sichtbar. | MUSS | ❓ |

## 3. Datenschutz und Sicherheit

| ID | Anforderung | Verbindl. | Status |
|----|-------------|-----------|--------|
| NFA-20 | Familiendaten werden **in der EU** gespeichert – entweder selbst betrieben (zu Hause) oder bei einem EU-Anbieter. Keine Speicherung bei Anbietern außerhalb der EU. | MUSS | ❓ |
| NFA-21 | Die Verarbeitung richtet sich nach der DSGVO; es werden nur Daten erhoben, die für eine Funktion nötig sind (Datensparsamkeit). | MUSS | ❓ |
| NFA-22 | Zugriff nur nach Anmeldung; Datenübertragung ausschließlich verschlüsselt (HTTPS/TLS). | MUSS | ❓ |
| NFA-23 | Keine Werbung, kein Tracking, keine Weitergabe von Daten an Dritte. | MUSS | ❓ |
| NFA-24 | Zugangsdaten und Schlüssel liegen nie im Repository (siehe Arbeitsweise). | MUSS | ✅ |
| NFA-25 | Hochgeladene Dokumente (z. B. Befunde, Bescheide) werden verschlüsselt gespeichert. | SOLL | ❓ |

## 4. Datenhaltung und Backup

| ID | Anforderung | Verbindl. | Status |
|----|-------------|-----------|--------|
| NFA-30 | Es gibt regelmäßige, automatische Sicherungen; eine Wiederherstellung ist dokumentiert und wurde mindestens einmal getestet. | MUSS | ❓ |
| NFA-31 | Alle Daten lassen sich in einem offenen Format exportieren (z. B. CSV, iCal, PDF), damit kein Anbieter-Lock-in entsteht. | SOLL | ❓ |
| NFA-32 | Daten einzelner Personen lassen sich vollständig löschen. | MUSS | ❓ |

## 5. Verfügbarkeit und Offline

| ID | Anforderung | Verbindl. | Status |
|----|-------------|-----------|--------|
| NFA-40 | Wichtige Informationen (z. B. heutige Termine, Unterlagen für einen Termin) lassen sich auch ohne Internetverbindung **ansehen**. | SOLL | ❓ |
| NFA-41 | Änderungen mehrerer Familienmitglieder werden zuverlässig zusammengeführt; es gehen keine Einträge verloren. | MUSS | ❓ |
| NFA-42 | Erinnerungen (z. B. an Termine, Fristen) kommen als Benachrichtigung auf dem Handy an. | SOLL | ❓ |

## 6. Bedienbarkeit

| ID | Anforderung | Verbindl. | Status |
|----|-------------|-----------|--------|
| NFA-50 | Die Oberfläche ist komplett auf Deutsch. | MUSS | ✅ |
| NFA-51 | Häufige Aktionen (Termin oder Aufgabe anlegen, Heute ansehen) sind auf dem Handy mit wenigen Fingertipps erreichbar – Ziel: höchstens 3. | SOLL | ❓ |
| NFA-52 | Die App ist ohne Anleitung bedienbar, auch für technikferne Personen und Kinder (sofern für sie freigegeben). | SOLL | ❓ |
| NFA-53 | Grundlegende Barrierefreiheit: gut lesbare Schriftgrößen, ausreichende Kontraste, Bedienung mit Bildschirmleser möglich. | SOLL | ❓ |

## 7. Leistung

| ID | Anforderung | Verbindl. | Status |
|----|-------------|-----------|--------|
| NFA-60 | Die App ist auf einem gängigen Handy innerhalb von ca. 3 Sekunden nutzbar; Bildschirmwechsel fühlen sich flüssig an (unter 1 Sekunde). | SOLL | ❓ |

## 8. Kosten und Betrieb

| ID | Anforderung | Verbindl. | Status |
|----|-------------|-----------|--------|
| NFA-70 | Laufende Kosten möglichst gering, Ziel: höchstens ca. 10 € pro Monat. | SOLL | ❓ |
| NFA-71 | Der Betrieb erfordert im Alltag keine regelmäßige technische Pflege; Updates lassen sich mit wenigen Schritten einspielen. | SOLL | ❓ |
| NFA-72 | Bevorzugt quelloffene Bausteine; keine Abhängigkeit von kostenpflichtigen Lizenzen. | SOLL | ❓ |

## 9. Wartbarkeit und Qualität

| ID | Anforderung | Verbindl. | Status |
|----|-------------|-----------|--------|
| NFA-80 | Akzeptanzkriterien jeder Spezifikation sind, wo sinnvoll möglich, durch automatisierte Tests abgedeckt. | MUSS | ✅ |
| NFA-81 | Der Code ist modular, sodass Funktionen unabhängig voneinander ergänzt werden können. | SOLL | ❓ |
| NFA-82 | Code, Bezeichner und Kommentare auf Englisch; Doku auf Deutsch (siehe Arbeitsweise). | MUSS | ✅ |

## Änderungen

Neue oder geänderte Anforderungen laufen per Pull Request. Ändert sich eine Anforderung, die eine bestehende
Entscheidung oder Spezifikation betrifft, wird diese mit angepasst bzw. als offene Frage vermerkt.
