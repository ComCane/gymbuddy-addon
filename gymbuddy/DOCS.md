# GymBuddy

Trainingspläne, Sätze mit Live-Puls, Belastung und die Werte aus Google Health an einem Ort. Alle Trainingsdaten liegen in den Daten dieser App und sind in Home-Assistant-Backups enthalten, sofern Apps dort mitgesichert werden. Jede in Home Assistant angemeldete Person hat eigene Pläne, Übungen und Trainings.

## Erste Schritte
1. App starten und „In der Seitenleiste anzeigen“ einschalten.
2. Im Menü (drei Striche unten rechts) unter „Körperdaten“ das Geburtsjahr eintragen. Daraus entstehen Maximalpuls und Pulszonen.
3. Unter „Training“ einen Plan anlegen und starten.

Die Installation lädt einmalig rund 140 MB Übungsbilder aus dem Projekt exercises-dataset. Bilder und Animationen sind © Gym visual, https://gymvisual.com/, und hier nur für die private Nutzung gedacht.

## Training und Statistik
Oben stehen Puls, Zone, Trainingsdauer und Pause. Darunter wählst du Muskelpartie und Übung, „oder“ trennt Varianten. Ein Haken ohne eingetippte Wiederholungen übernimmt den grauen Vorschlag. Der Pfeil oben links verlässt nur die Ansicht, das Training läuft weiter. „Training beenden“ steht im Menü mit den drei Punkten und nach der letzten Übung unten rechts.

Ein Tipp auf die Uhr startet oder beendet eine Pause. Ist sie vorbei, steht dort „LOS!“. Über die drei Punkte neben der Übung legst du eine Notiz an und stellst bei Hanteln ein, wie das Gewicht gemeint ist: je Hantel, gesamt oder nur eine Hantel. „Je Hantel“ zählt beim bewegten Gewicht doppelt.

„Verlauf“ zeigt Trainings, Sätze, bewegtes Gewicht, Trainingszeit und Puls je Zeitraum. Aufwärmsätze zählen nicht mit. Ein Tipp auf ein Training öffnet die Einzelheiten.

## Wiederholungsziel und Steigerung
Standard sind 6 bis 8 Wiederholungen, bei Körpergewicht, Widerstandsband, Zusatzgewicht und allen Übungen ohne Gewicht 12 bis 15. Liegen beim letzten Mal alle Sätze mit dem höchsten Gewicht über dem Ziel, empfiehlt GymBuddy mehr: Maschine 5 kg, Kabelzug 1 kg, Kurzhantel 2 kg, Langhantel, SZ-Stange und Multipresse 2,5 kg. Ab 3 Wiederholungen über dem Ziel sind es zwei Schritte, ab 5 drei. Zweimal unter dem Ziel mit demselben Gewicht heißt ein Schritt zurück. Ziel und Schritt lassen sich in jeder Übung ändern. Bei Maschinen mit Unterstützung („Assisted“) sinkt das Gewicht, statt zu steigen.

## Ausweichübungen, Aufwärmsatz und Pausen
Unter „Training“ bei einem Plan auf den Stift tippen. „Ähnliche zusammenfassen“ fasst gleiche Bewegungen zusammen, „Mit voriger zusammenfassen“ und „Lösen“ ordnen einzelne Übungen zu. Im Training steht dann zur Wahl, welche dran ist. Vorgeschlagen wird die zuletzt gemachte. Jede behält ihr eigenes Gewicht und ihre eigene Steigerung. Beim Wechsel mitten in einer Übung bleiben erledigte Sätze erhalten.

Pausen und Aufwärmsatz stehen im Menü unter „Training“. Voreingestellt sind 1 Minute nach dem Aufwärmsatz, 2 Minuten nach einem Satz und 3 Minuten bis zur nächsten Übung.

## Anleitungen auf Deutsch
Die englischen Anleitungen des Datensatzes übersetzt Claude beim ersten Öffnen und gleicht sie mit dem Bild ab. Das läuft über den Schlüssel aus WhatsToCook und kostet pro Übung einmalig einen kleinen Betrag. Ohne Schlüssel bleibt der englische Text stehen.

## Ernährung
Der Bedarf lässt sich nach Mifflin-St Jeor, Harris-Benedict, Katch-McArdle, Cunningham, mit dem Grundumsatz der Waage oder aus dem gemessenen Gesamtverbrauch des Bands berechnen. Das Ziel sinkt nie unter den Grundumsatz, außer du gibst feste Kalorien ein. Ist die App WhatsToCook (ab 1.15.0) installiert, liest GymBuddy dort Wochenplan und Nährwerte und fragt nach, ob du das Geplante gegessen hast. GymBuddy ändert in WhatsToCook nichts.

## Barcode und Foto
Beim Eintragen einer Mahlzeit stehen „Barcode“ und „Foto oder Text“. Der Scanner fragt nur mit dem Strichcode bei Open Food Facts (https://world.openfoodfacts.org, Datenbank unter ODbL) nach und merkt sich gefundene Produkte 30 Tage. Selbst eingetragene Produkte gelten für alle Personen in GymBuddy und gehen vor. Die Kamera läuft nur über die https-Adresse.

Fotos und Beschreibungen wertet Claude aus, über den Schlüssel, der in WhatsToCook hinterlegt ist. Sie gehen dafür an Anthropic und verbrauchen Guthaben dieses Schlüssels. GymBuddy speichert Fotos nicht. Die Werte sind Schätzungen. Barcodes liest, wo der Browser es nicht selbst kann, die Bibliothek ZXing (Apache-Lizenz 2.0).

## Intervallfasten
Im Menü unter „Intervallfasten“ einschaltbar, mit den Rhythmen 12:12, 14:10, 16:8 und 18:6, Essensfenster, ausgelassenen Mahlzeiten und Fastentagen. Das Kalorienziel ändert sich dadurch nicht. Eintragen lässt sich auch in einer ausgelassenen Mahlzeit.

## Pläne aus einer Datei
Unter „Training“ lädt das Ordner-Symbol eine JSON-Datei: `{"art":"gymbuddy-plaene","plaene":[{"name":"Push","uebungen":[{"uebung":"gv-0025","saetze":3,"kg":60,"alt":[{"uebung":"gv-0289","saetze":3,"kg":24}]}]}]}`

## Live-Puls mit Fitbit Air
Das Band sendet den Puls wie ein Brustgurt über Bluetooth. Die App liest ihn direkt am Handy.

1. In der App Google Health: Verbindungen, Fitbit Air, „Herzfrequenz teilen“ und dort „Immer sichtbar“ einschalten.
2. Home Assistant in **Chrome auf dem Android-Handy** öffnen, über die https-Adresse (Nabu Casa). Die Home-Assistant-App selbst kann kein Bluetooth an Webseiten weitergeben.
3. Training starten, „Puls verbinden“, Band auswählen.

Während des Trainings muss die Seite offen und der Bildschirm an bleiben. Dafür sorgt die App. Bricht die Verbindung ab, verbindet sie sich neu. Lücken in den Pulsdaten werden nicht aufgefüllt.

Verbindet sich das Band nicht: „Herzfrequenz teilen“ aus- und wieder einschalten, andere Puls-Apps schließen und das Band neu auswählen. Es sendet nur an ein Gerät gleichzeitig.

## Live-Puls mit Whoop 4
Geht auf demselben Weg, sobald das Band seine Herzfrequenz über Bluetooth sendet („Broadcast Heart Rate“).

## Google Health
Die Integration „Google Health“ von Home Assistant liefert Schlaf, Ruhepuls, Schritte und mehr. Die Einrichtung steht Schritt für Schritt im Menü unter „Verbindungen“. Danach die Werte einmal mit „Das sind meine Werte“ bestätigen. Fehlt ein Wert, lässt er sich unter „Sensoren selbst zuordnen“ auswählen. Ein Tipp auf eine Kachel zeigt den Langzeitverlauf aus der Statistik von Home Assistant. Er reicht so weit zurück, wie Home Assistant den zugeordneten Sensor schon aufzeichnet.

## Schlaf
Der Ring zeigt Tief-, REM- und leichten Schlaf. 100 % ist die Wunschschlafdauer aus dem Menü. „Erholsam“ heißt: mindestens 13 % Tiefschlaf und mindestens 18 % REM-Schlaf. Die Schlafphasen schätzt das Band, einzelne Nächte können daher ungenau sein.

## Körperwerte und Renpho-Waage
Gewicht und Körperfett kommen automatisch aus Google Health. Direkt und mit Muskelmasse geht es über die Integration „Renpho (Cloud + Bluetooth)“ (https://github.com/cloudbr34k84/ha-renpho-cloud-ble). Sie trägt auch den bisherigen Verlauf aus dem Renpho-Konto in Home Assistant ein. Danach in GymBuddy im Menü unter „Verbindungen“ die eigene Person antippen. Eigene Template-Sensoren lassen sich unter „Sensoren selbst zuordnen“ eintragen. Damit ein Langzeitverlauf entsteht, brauchen sie eine Zustandsklasse („measurement“) und eine Einheit.

## Als App auf dem Handy
Home Assistant in Chrome auf dem Handy öffnen (über das Chrome-Symbol, nicht aus einer schon installierten App heraus), über die Adresse, die auch unterwegs funktioniert, und dort anmelden. In GymBuddy im Menü unter „App auf dem Handy“ auf „Als App installieren“ tippen. Fehlt der Knopf, geht es auch über das Chrome-Menü ⋮ und „Zum Startbildschirm hinzufügen“, solange GymBuddy geöffnet ist. Auf dem Handy blendet GymBuddy die obere Leiste von Home Assistant aus. Am selben Ort lässt sie sich wieder anzeigen und das Menü öffnen.

## Was die Zahlen bedeuten
- **Belastung:** Anstrengung von 1 bis 10 mal Minuten (Session-RPE nach Foster). Eignet sich auch für Krafttraining.
- **Pulsbelastung (TRIMP):** Dauer, gewichtet nach Pulshöhe (Banister). Vor allem für Ausdauer aussagekräftig.
- **Pulszonen:** Anteile vom Maximalpuls (50, 60, 70, 80, 90 Prozent). Ohne eigenen Wert gilt 208 minus 0,7 mal Alter.
- **Puls pro Satz:** Höchster Wert von 45 Sekunden vor bis 15 Sekunden nach dem Abhaken.
- **Erholung:** So weit fällt der Puls in den 60 Sekunden danach.
- **Geschätztes Maximalgewicht:** Gewicht mal (1 + Wiederholungen / 30), gerechnet mit höchstens 12 Wiederholungen.

Die Werte sind Schätzungen für das Training und keine medizinische Messung.

## Sensoren in Home Assistant
Die App legt pro Person `sensor.gymbuddy_<name>_letztes_training` und `sensor.gymbuddy_<name>_belastung_7_tage` an. Im Menü unter „Daten und Sicherung“ lässt sich das abschalten.
