# GymBuddy

Trainingspläne, Sätze mit Live-Puls, Belastung und die Werte aus Google Health an einem Ort. Alle Trainingsdaten liegen in den Daten dieser App und sind in Home-Assistant-Backups enthalten, sofern Apps dort mitgesichert werden. Jede in Home Assistant angemeldete Person hat eigene Pläne, Übungen und Trainings.

## Erste Schritte
1. App starten und „In der Seitenleiste anzeigen“ einschalten.
2. Unter „Mehr“ das Geburtsjahr eintragen. Daraus entstehen Maximalpuls und Pulszonen.
3. Unter „Training“ einen Plan anlegen und starten.

Die Installation lädt einmalig rund 140 MB Übungsbilder aus dem Projekt exercises-dataset. Bilder und Animationen sind © Gym visual, https://gymvisual.com/, und hier nur für die private Nutzung gedacht.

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
Die Integration „Google Health“ von Home Assistant liefert Schlaf, Ruhepuls, Schritte und mehr. Die Einrichtung steht Schritt für Schritt unter „Mehr“. Danach die Werte einmal mit „Das sind meine Werte“ bestätigen. Fehlt ein Wert, lässt er sich unter „Sensoren selbst zuordnen“ auswählen. Ein Tipp auf eine Kachel zeigt den Langzeitverlauf aus der Statistik von Home Assistant. Er reicht so weit zurück, wie Home Assistant den zugeordneten Sensor schon aufzeichnet.

## Schlaf
Der Ring zeigt Tief-, REM- und leichten Schlaf. 100 % ist die Wunschschlafdauer aus „Mehr“. „Erholsam“ heißt: mindestens 13 % Tiefschlaf und mindestens 18 % REM-Schlaf. Die Schlafphasen schätzt das Band, einzelne Nächte können daher ungenau sein.

## Körperwerte und Renpho-Waage
Gewicht und Körperfett kommen automatisch aus Google Health. Direkt und mit Muskelmasse geht es über die Integration „Renpho (Cloud + Bluetooth)“ (https://github.com/cloudbr34k84/ha-renpho-cloud-ble). Sie trägt auch den bisherigen Verlauf aus dem Renpho-Konto in Home Assistant ein. Danach in GymBuddy unter „Mehr“ die eigene Person antippen. Eigene Template-Sensoren lassen sich unter „Sensoren selbst zuordnen“ eintragen. Damit ein Langzeitverlauf entsteht, brauchen sie eine Zustandsklasse („measurement“) und eine Einheit.

## Als App auf dem Handy
Home Assistant in Chrome auf dem Handy öffnen (über das Chrome-Symbol, nicht aus einer schon installierten App heraus), über die Adresse, die auch unterwegs funktioniert, und dort anmelden. In GymBuddy unter „Mehr“ auf „Als App installieren“ tippen. Fehlt der Knopf, geht es auch über das Chrome-Menü ⋮ und „Zum Startbildschirm hinzufügen“, solange GymBuddy geöffnet ist. Auf dem Handy blendet GymBuddy die obere Leiste von Home Assistant aus. Am selben Ort lässt sie sich wieder anzeigen und das Menü öffnen.

## Was die Zahlen bedeuten
- **Belastung:** Anstrengung von 1 bis 10 mal Minuten (Session-RPE nach Foster). Eignet sich auch für Krafttraining.
- **Pulsbelastung (TRIMP):** Dauer, gewichtet nach Pulshöhe (Banister). Vor allem für Ausdauer aussagekräftig.
- **Pulszonen:** Anteile vom Maximalpuls (50, 60, 70, 80, 90 Prozent). Ohne eigenen Wert gilt 208 minus 0,7 mal Alter.
- **Puls pro Satz:** Höchster Wert von 45 Sekunden vor bis 15 Sekunden nach dem Abhaken.
- **Erholung:** So weit fällt der Puls in den 60 Sekunden danach.
- **Geschätztes Maximalgewicht:** Gewicht mal (1 + Wiederholungen / 30), gerechnet mit höchstens 12 Wiederholungen.

Die Werte sind Schätzungen für das Training und keine medizinische Messung.

## Sensoren in Home Assistant
Die App legt pro Person `sensor.gymbuddy_<name>_letztes_training` und `sensor.gymbuddy_<name>_belastung_7_tage` an. Unter „Mehr“ lässt sich das abschalten.
