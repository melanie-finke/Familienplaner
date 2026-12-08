# 001 – Grundgerüst: Familienmitglieder, Rollen, Anmeldung, Küchen-Tablet

Stand: 08.12.2026 · Status: abgestimmt · Backlog: #1 · Idee: –

## Ziel

Die App kennt die Familie: Eltern und Kinder sind mit Rolle, Farbe und Symbol angelegt, Eltern melden sich sicher
an, und das gemeinsame Küchen-Tablet zeigt ohne Anmeldung eine kindgerechte Familienansicht. Gelöst ist das
Problem, wenn alle späteren Funktionen (Ferienplaner, To-do-Liste, Einkaufsliste …) auf diese Basis aufsetzen
können, ohne Personen, Rechte oder Anmeldung selbst zu bauen.

## Nutzer und Situationen

| Wer | Gerät | Situation |
|-----|-------|-----------|
| Elternteil | eigenes Handy, PC | unterwegs oder zu Hause; meldet sich mit Benutzername und Passwort an |
| Elternteil | Küchen-Tablet | kurz etwas nachsehen oder eintragen; tippt sein Symbol an und gibt seine PIN ein |
| Kind | nur Küchen-Tablet | schaut ohne Anmeldung in die gemeinsame Kinderansicht |

Kinder haben in Version 1 keine eigenen Geräte und keinen eigenen Zugang.

## User Stories

- Als Elternteil möchte ich beim ersten Start mein Konto anlegen, damit die App ohne technische Vorkenntnisse
  eingerichtet werden kann.
- Als Elternteil möchte ich den zweiten Elternteil und die Kinder anlegen, ändern und löschen, damit die App unsere
  Familie kennt.
- Als Elternteil möchte ich jedem Familienmitglied eine Farbe und ein Symbol oder Foto geben, damit auch die Kinder
  auf einen Blick erkennen, wen ein Eintrag betrifft.
- Als Elternteil möchte ich mich auf meinem Handy und am PC mit Benutzername und Passwort anmelden, damit nur wir
  Eltern an die Familiendaten kommen.
- Als Elternteil möchte ich ein Tablet einmalig als Küchen-Tablet freigeben, damit die Kinder es ohne Anmeldung
  nutzen können.
- Als Elternteil möchte ich am Küchen-Tablet über mein Symbol und eine kurze PIN in meine Elternansicht wechseln,
  damit ich dort schnell etwas eintragen kann, ohne mein Passwort zu tippen.
- Als Elternteil möchte ich die Freigabe eines Küchen-Tablets an meinem Handy widerrufen, damit bei Verlust niemand
  mehr Zugriff hat.
- Als Kind möchte ich am Küchen-Tablet ohne Anmeldung meine Familienansicht sehen, damit ich die App allein nutzen
  kann.
- Als Elternteil möchte ich das Passwort bzw. die PIN des anderen Elternteils zurücksetzen, damit wir uns nach dem
  Vergessen ohne Technik wieder anmelden können.

## Abläufe

### Hauptablauf A – Ersteinrichtung

1. Ein Elternteil ruft die App zum ersten Mal auf. Es gibt noch kein Konto; die App zeigt „Familie einrichten“.
2. Der Elternteil legt sein Konto an: Anzeigename, Benutzername, Passwort, PIN fürs Küchen-Tablet, Farbe, Symbol
   oder Foto.
3. Die App meldet ihn an und zeigt die Familienverwaltung.
4. Er legt den zweiten Elternteil an (Anzeigename, Benutzername, Startpasswort, Farbe, Symbol/Foto). Der zweite
   Elternteil muss das Startpasswort bei der ersten Anmeldung ändern und legt dabei seine PIN fest.
5. Er legt die Kinder an (Anzeigename, Farbe, Symbol/Foto).
6. Danach ist „Familie einrichten“ nicht mehr erreichbar.

Beispiel (erfunden): Elternteil „Sonne“ legt Elternteil „Mond“ sowie die Kinder „Fuchs“ und „Igel“ an.

### Hauptablauf B – Anmeldung Elternteil am eigenen Gerät

1. Elternteil öffnet die App auf Handy oder PC und gibt Benutzername und Passwort ein.
2. Die App zeigt die Elternansicht. Die Anmeldung bleibt auf diesem Gerät bestehen, bis er sich abmeldet oder die
   Sitzung abläuft.

### Hauptablauf C – Küchen-Tablet einrichten

1. Ein Elternteil meldet sich am Tablet wie in Ablauf B an.
2. Er wählt „Als Küchen-Tablet einrichten“ und vergibt einen Namen (z. B. „Küche“).
3. Das Tablet wechselt in den **Familienmodus**: Es zeigt dauerhaft die Kinderansicht, ohne Anmeldung, auch nach
   Neustart des Tablets.
4. In der Gerätübersicht der Elternansicht erscheint das Tablet mit Name und Freigabedatum.

### Hauptablauf D – Elternteil am Küchen-Tablet

1. Im Familienmodus tippt ein Elternteil auf „Eltern“ und dann auf sein Symbol.
2. Er gibt seine PIN ein und sieht seine Elternansicht.
3. Nach der eingestellten Zeit ohne Bedienung (Standard: 2 Minuten) oder beim Tippen auf „Fertig“ kehrt das Tablet in den Familienmodus zurück.

### Hauptablauf E – Kinderansicht

1. Das Kind sieht auf dem Küchen-Tablet eine gemeinsame Startseite mit allen Familienmitgliedern (Symbol/Foto,
   Name, Farbe) und großen Kacheln für die Kinderfunktionen.
2. Solange noch keine Kinderfunktion gebaut ist, zeigt die Startseite nur die Familie und einen freundlichen
   Hinweis („Hier kommt bald mehr“).

### Sonderfälle

- **PIN oder Passwort vergessen:** Der andere Elternteil setzt in der Familienverwaltung ein neues Startpasswort
  bzw. eine neue PIN; beim nächsten Anmelden muss es geändert werden.
- **Beide Eltern haben ihre Zugangsdaten vergessen:** Es gibt einen dokumentierten Notfall-Zugang direkt am Server
  zu Hause (technische Ausgestaltung bei der Umsetzung). Über die App selbst ist das nicht möglich.
- **Fehlversuche:** Nach 5 falschen Eingaben von Passwort oder PIN wird der Zugang dieses Elternteils für
  5 Minuten gesperrt (NFA-28). Die Kinderansicht bleibt nutzbar.
- **Tablet verloren oder ersetzt:** Ein Elternteil widerruft die Freigabe in der Gerätübersicht; das Tablet zeigt
  danach nur noch die Anmeldeseite.
- **Mehrere Tablets:** Es können mehrere Geräte als Küchen-Tablet freigegeben werden; alle verhalten sich gleich.
- **Familienmitglied löschen:** Nur nach Bestätigung; alle Daten der Person werden vollständig entfernt (NFA-32).
  Der letzte Elternteil kann nicht gelöscht werden.
- **Kind wird Elternteil o. Ä.:** Die Rolle kann von einem Elternteil geändert werden; ein Kind, das zum
  Elternteil wird, braucht dann Benutzername, Passwort und PIN.
- **Eltern schauen in die Kinderansicht:** Eltern können auf Handy oder PC die Kinderansicht öffnen, um zu sehen,
  was die Kinder sehen.

## Fachliche Regeln

- **Rollen** (NFA-11): *Elternteil* hat vollen Zugriff, *Kind* sieht nur die gemeinsame Kinderansicht. Die
  Rechteprüfung liegt im Server (NFA-83), nicht in der Oberfläche.
- **Weitere Rollen** (NFA-13): Die Rollen sind so angelegt, dass später weitere (z. B. Großeltern) ergänzt werden
  können; in Version 1 gibt es nur die zwei.
- **Kinder ohne Zugang** (NFA-10, angepasst): Kinder sind Familienmitglieder, damit Funktionen ihnen Einträge
  zuordnen können, haben aber kein eigenes Login. Die Kinderansicht zeigt allen Kindern dasselbe.
- **Familienverwaltung:** Nur Eltern legen Familienmitglieder an, ändern und löschen sie.
- **Angaben je Familienmitglied** (NFA-21): Anzeigename, Rolle, Farbe, Symbol **oder** Foto. Eltern zusätzlich
  Benutzername, Passwort und PIN. Keine weiteren Angaben (z. B. kein Geburtsdatum) in Version 1.
- **Farbe:** Jedes Familienmitglied hat eine eigene Farbe; zwei Mitglieder können nicht dieselbe haben.
  Die Farbe ist nie das einzige Erkennungsmerkmal – Symbol/Foto und Name stehen immer dabei (NFA-54).
- **Symbol oder Foto:** Symbole kommen aus einer festen Auswahl großer, einfacher Bilder (z. B. Tiere). Fotos werden
  nur auf dem Server zu Hause gespeichert (NFA-20) und beim Löschen der Person mit entfernt (NFA-32).
- **Passwort:** mindestens 12 Zeichen (NFA-28). **PIN:** 4 bis 6 Ziffern, gilt nur am Küchen-Tablet.
- **Sperre:** 5 Fehlversuche → 5 Minuten Sperre je Elternteil (NFA-28).
- **Sitzungen:** Am eigenen Gerät bleibt die Anmeldung bestehen, bis zur Abmeldung oder nach 30 Tagen ohne Nutzung.
  Am Küchen-Tablet endet nur die Elternansicht nach einer Zeit ohne Bedienung; der Familienmodus (Kinderansicht)
  bleibt dauerhaft aktiv, bis die Freigabe widerrufen wird.
- **Zeit bis zur Rückkehr in den Familienmodus:** Standard 2 Minuten; Eltern können sie in den Einstellungen
  ändern (1 bis 30 Minuten). Die Einstellung gilt für alle Küchen-Tablets.
- **Küchen-Tablet:** Nur ein angemeldeter Elternteil kann ein Gerät freigeben; jede Freigabe ist einzeln
  widerrufbar. Ein freigegebenes Tablet gewährt ohne PIN nur die Kinderansicht.
- **Verbindung:** Zugriff nur über HTTPS (NFA-22), kein VPN (NFA-26), alles läuft auf dem Server zu Hause (NFA-20).
- **Kinderansicht** (NFA-05, NFA-14, NFA-54): Startseite und Elternauswahl erfüllen die Prüfkriterien zu NFA-54
  (Schrift ≥ 24 px, Kontrast ≥ 7 : 1, Tippflächen ≥ 64 × 64 px, wenige Elemente, bedienbar bei 200 % Vergrößerung).
- **Sprache und Bedienung:** Oberfläche auf Deutsch (NFA-50), ohne Anleitung bedienbar (NFA-52), responsiv
  (NFA-04).

## Akzeptanzkriterien

Ersteinrichtung und Familienverwaltung

- [ ] Gegeben eine leere App, wenn ein Elternteil sie zum ersten Mal öffnet, dann sieht er „Familie einrichten“
      und kann sein Konto anlegen.
- [ ] Gegeben ein angelegtes erstes Elternkonto, wenn jemand „Familie einrichten“ erneut aufruft, dann ist das nicht
      möglich.
- [ ] Gegeben ein angemeldeter Elternteil, wenn er ein Kind mit Name, Farbe und Symbol anlegt, dann erscheint es in
      der Familienverwaltung und in der Kinderansicht.
- [ ] Gegeben ein Mitglied mit der Farbe Blau, wenn ein weiteres Mitglied Blau bekommen soll, dann lehnt die App das
      mit einem Hinweis ab.
- [ ] Gegeben ein neu angelegter zweiter Elternteil, wenn er sich zum ersten Mal anmeldet, dann muss er das
      Startpasswort ändern und eine PIN festlegen.
- [ ] Gegeben ein Kind mit Foto, wenn ein Elternteil das Kind löscht und bestätigt, dann sind Kind und Foto
      vollständig entfernt.
- [ ] Gegeben nur noch ein Elternteil, wenn er sich selbst löschen will, dann verhindert die App das.

Anmeldung und Rechte

- [ ] Gegeben ein Elternteil auf seinem Handy, wenn er Benutzername und richtiges Passwort eingibt, dann sieht er
      die Elternansicht.
- [ ] Gegeben ein Elternteil, wenn er 5-mal ein falsches Passwort eingibt, dann ist sein Zugang 5 Minuten gesperrt.
- [ ] Gegeben ein Elternteil hat sein Passwort vergessen, wenn der andere Elternteil ein Startpasswort setzt, dann
      kann er sich damit anmelden und muss es sofort ändern.
- [ ] Gegeben eine Anfrage ohne Anmeldung und ohne freigegebenes Küchen-Tablet, wenn sie Familiendaten abruft, dann
      verweigert der Server den Zugriff.
- [ ] Gegeben ein Küchen-Tablet im Familienmodus, wenn eine Elternfunktion direkt aufgerufen wird, dann verweigert
      der Server den Zugriff, solange keine PIN eingegeben wurde.

Küchen-Tablet

- [ ] Gegeben ein angemeldeter Elternteil am Tablet, wenn er „Als Küchen-Tablet einrichten“ wählt, dann zeigt das
      Tablet die Kinderansicht – auch nach einem Neustart des Tablets.
- [ ] Gegeben ein Küchen-Tablet, wenn ein Elternteil sein Symbol antippt und die richtige PIN eingibt, dann sieht er
      seine Elternansicht.
- [ ] Gegeben ein Elternteil in der Elternansicht am Küchen-Tablet und die Standardeinstellung, wenn 2 Minuten
      nichts bedient wird, dann kehrt das Tablet in den Familienmodus zurück.
- [ ] Gegeben ein Elternteil ändert die Zeit auf 5 Minuten, wenn danach 5 Minuten nichts bedient wird, dann kehrt
      das Tablet in den Familienmodus zurück – vorher nicht.
- [ ] Gegeben ein freigegebenes Tablet, wenn ein Elternteil die Freigabe am Handy widerruft, dann zeigt das Tablet
      beim nächsten Aufruf nur noch die Anmeldeseite.
- [ ] Gegeben die Kinderansicht und die Elternauswahl, wenn sie auf dem Familien-Tablet geprüft werden, dann sind
      alle Prüfkriterien zu NFA-54 erfüllt.

## Nicht Teil dieser Version

- Weitere Rollen wie Großeltern oder Betreuungspersonen (nur architektonisch vorbereitet, NFA-13).
- Zwei-Faktor-Anmeldung.
- Eigene Zugänge und Geräte für Kinder; individuelle Kinderansichten je Kind.
- Passwort zurücksetzen per E-Mail.
- Geburtsdatum und weitere persönliche Angaben.
- Inhalte der Kinderfunktionen selbst (kommen mit den jeweiligen Backlog-Einträgen).

## Offene Fragen

- **Erreichbarkeit von unterwegs** (NFA-28): Ist die App nur im Heim-WLAN erreichbar oder auch von außen? Klärung
  in der Technikentscheidung zu Hosting; die Regeln zu Passwortlänge und Sperre gelten vorsorglich bereits.
- **Notfall-Zugang am Server:** Wie genau, wird bei der Umsetzung festgelegt und dokumentiert.
- **Symbolauswahl:** Welche Symbole (z. B. 20 Tiere) – Vorschlag bei der Umsetzung, Prüfung auf dem
  Familien-Tablet.
- **Sitzungsdauer am eigenen Gerät:** Sind 30 Tage passend?
