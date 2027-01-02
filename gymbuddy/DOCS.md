# GymBuddy

Trainingspläne, Sätze mit Live-Puls, Belastung und die Werte aus Google Health an einem Ort. Alle Trainingsdaten liegen in den Daten dieser App und sind in Home-Assistant-Backups enthalten, sofern Apps dort mitgesichert werden. Jede in Home Assistant angemeldete Person hat eigene Pläne, Übungen und Trainings.

## Erste Schritte
1. App starten und „In der Seitenleiste anzeigen“ einschalten.
2. Im Menü (drei Striche oben rechts) unter „Profil“ bei „Körperdaten“ das Geburtsjahr eintragen. Daraus entstehen Maximalpuls und Pulszonen.
3. Unter „Training“ einen Plan anlegen und starten.

Zwischen den Reitern wechselst du unten über die Leiste oder indem du seitlich wischst. Im laufenden Training ist das Wischen aus, damit nichts versehentlich wechselt.

Die Installation lädt einmalig rund 140 MB Übungsbilder aus dem Projekt exercises-dataset. Bilder und Animationen sind © Gym visual, https://gymvisual.com/, und hier nur für die private Nutzung gedacht.

## Training und Statistik
Oben stehen Puls, Zone, Trainingsdauer und Pause. Darunter wählst du Muskelpartie und Übung, „oder“ trennt Varianten. Ein Haken ohne eingetippte Wiederholungen übernimmt den grauen Vorschlag. Der Pfeil oben links verlässt nur die Ansicht, das Training läuft weiter. „Training beenden“ steht im Menü mit den drei Punkten und nach der letzten Übung unten rechts.

Ein Tipp auf die Uhr startet oder beendet eine Pause. Ist sie vorbei, steht dort „LOS!“. Über die drei Punkte neben der Übung legst du eine Notiz an und stellst bei Hanteln ein, wie das Gewicht gemeint ist: je Hantel, gesamt oder nur eine Hantel. „Je Hantel“ zählt beim bewegten Gewicht doppelt.

„Verlauf“ zeigt Trainings, Sätze, bewegtes Gewicht, Trainingszeit und Puls je Zeitraum. Aufwärmsätze zählen nicht mit. Ein Tipp auf ein Training öffnet die Einzelheiten.

## Wiederholungsziel und Steigerung
Standard sind 6 bis 8 Wiederholungen, bei Körpergewicht, Widerstandsband, Zusatzgewicht und allen Übungen ohne Gewicht 12 bis 15. Liegen beim letzten Mal alle Sätze mit dem höchsten Gewicht über dem Ziel, empfiehlt GymBuddy mehr: Maschine 5 kg, Kabelzug 1 kg, Kurzhantel 2 kg, Langhantel, SZ-Stange und Multipresse 2,5 kg. Ab 3 Wiederholungen über dem Ziel sind es zwei Schritte, ab 5 drei. Zweimal unter dem Ziel mit demselben Gewicht heißt ein Schritt zurück. Ziel und Schritt lassen sich in jeder Übung ändern. Bei Maschinen mit Unterstützung („Assisted“) sinkt das Gewicht, statt zu steigen.

## Ausweichübungen, Aufwärmsatz und Pausen
Unter „Training“ bei einem Plan auf den Stift tippen. „Ähnliche zusammenfassen“ fasst gleiche Bewegungen zusammen, „Mit voriger zusammenfassen“ und „Lösen“ ordnen einzelne Übungen zu. Im Training steht dann zur Wahl, welche dran ist. Vorgeschlagen wird die zuletzt gemachte. Jede behält ihr eigenes Gewicht und ihre eigene Steigerung. Beim Wechsel mitten in einer Übung bleiben erledigte Sätze erhalten.

Pausen und Aufwärmsatz stehen im Menü unter „Profil“ bei „Satzpausen, Ton und Aufwärmsatz“. Dort wählst du auch den Ton, der am Ende der Pause kommt. Voreingestellt sind 1 Minute nach dem Aufwärmsatz, 2 Minuten nach einem Satz und 3 Minuten bis zur nächsten Übung.

## Anleitungen auf Deutsch
Die englischen Anleitungen des Datensatzes übersetzt Claude beim ersten Öffnen und gleicht sie mit dem Bild ab. Das läuft über den Schlüssel aus WhatsToCook und kostet pro Übung einmalig einen kleinen Betrag. Ohne Schlüssel bleibt der englische Text stehen.

## Ernährung
Der Bedarf lässt sich nach Mifflin-St Jeor, Harris-Benedict, Katch-McArdle, Cunningham, mit dem Grundumsatz der Waage oder aus dem gemessenen Gesamtverbrauch des Bands berechnen. Das Ziel sinkt nie unter den Grundumsatz, außer du gibst feste Kalorien ein. Ist die App WhatsToCook (ab 1.15.0) installiert, liest GymBuddy dort Wochenplan und Nährwerte und fragt nach, ob du das Geplante gegessen hast. Ab WhatsToCook 1.21.0 siehst du dabei nur Gerichte, die für alle oder für dich geplant sind. Ist ein Gericht eingetragen, fragt GymBuddy an diesem Tag nicht noch einmal danach. GymBuddy ändert in WhatsToCook nichts.

## Barcode und Foto
Das Plus an einer Mahlzeit öffnet vier Symbole: Barcode, Foto oder Text, Gerichte (deine eigenen und die Rezepte aus WhatsToCook) und Favoriten. Darunter steht, was du zuletzt gegessen hast. Der Stern an einem Eintrag macht ihn zum Favoriten. Der Scanner fragt nur mit dem Strichcode bei Open Food Facts (https://world.openfoodfacts.org, Datenbank unter ODbL) nach und merkt sich gefundene Produkte 30 Tage. Selbst eingetragene Produkte gelten für alle Personen in GymBuddy und gehen vor. Die Kamera läuft nur über die https-Adresse.

Aus jeder Schätzung kann ein eigenes Gericht werden: Mengen ändern, Zutaten beschreiben, scannen oder selbst eingeben, Portionen festlegen und „Als Gericht speichern“ einschalten. Mit „Favorit“ steht es auch unter dem Stern. „Zutaten anpassen“ ändert einen Eintrag nachträglich, auf Wunsch samt Gericht. Ein Gericht ganz ohne Eintrag legst du unter „Gerichte“ mit „Neues Gericht“ an. Alle Gerichte und Favoriten zum Ändern und Löschen stehen im Menü unter „Profil“ bei „Gerichte und Favoriten“.

Fotos und Beschreibungen wertet Claude aus, über den Schlüssel, der in WhatsToCook hinterlegt ist. Sie gehen dafür an Anthropic und verbrauchen Guthaben dieses Schlüssels. GymBuddy speichert Fotos nicht. Die Werte sind Schätzungen. Barcodes liest, wo der Browser es nicht selbst kann, die Bibliothek ZXing (Apache-Lizenz 2.0).

## Intervallfasten
Im Menü unter „Profil“ bei „Intervallfasten“ einschaltbar, mit den Rhythmen 12:12, 14:10, 16:8 und 18:6, ausgelassenen Mahlzeiten und Fastentagen. Du wählst den Fastenbeginn in Viertelstunden, das Ende ergibt sich aus dem Rhythmus. Das Kalorienziel ändert sich dadurch nicht. Eintragen lässt sich auch in einer ausgelassenen Mahlzeit.

## Eigene Bilder für Übungen
Öffne eine Übung in der Datenbank und tippe auf „Bild einsetzen“ oder „Bild ersetzen“. Das Bild bleibt auf deinem Home Assistant und gilt für alle Personen dieser Installation. Im Stil der mitgelieferten Bilder verkauft Gym visual (https://gymvisual.com/) einzelne Illustrationen und GIF. Mit „Bild zurücksetzen“ gilt wieder das ursprüngliche.

Fehlende Bilder kann auch eine KI zeichnen: Leg in Home Assistant bei „OpenRouter“ eine KI-Aufgabe mit einem Bildmodell an und wähle sie in GymBuddy im Menü unter „App und Home Assistant“ bei „KI-Bilder für Übungen“. Dorthin gehen nur Name, Gerät, Muskeln und Anleitung der Übung. Jedes Bild kostet Guthaben beim Anbieter und ist erst ein Vorschlag, den du übernimmst, neu erzeugst oder verwirfst. Die Originale bleiben zusätzlich in den Medien von Home Assistant unter „AI generated images“.

## Pläne aus Screenshots
Unter „Training“ bei „Aus Screenshots“ wählst du bis zu zwölf Bilder von einem oder mehreren Plänen. Lange Bilder teilt GymBuddy selbst auf. Claude liest Übungen, Sätze, Wiederholungen, Gewichte und Pausen über WhatsToCook (ab Version 1.16.0) aus und ordnet sie der Übungsdatenbank zu. Danach siehst du zu jeder Übung den Text aus dem Bild und kannst sie austauschen oder weglassen. Fehlt eine in der Datenbank, legst du sie dort mit einem Tipp als eigene Übung an. Die Bilder gehen an Anthropic und verbrauchen etwas Guthaben, GymBuddy speichert sie nicht.

## KI-Training
Auf der Trainingsseite wählst du Yoga, Körpergewicht oder Gym, dann Muskeln, Ziel, Geräte, Anspruch und Dauer. Claude stellt daraus über WhatsToCook (ab Version 1.16.0) ein Training zusammen. Jeder Vorschlag ist eine Anfrage an die Claude-API und kostet etwas Guthaben.

- Claude bekommt deine Auswahl, eine passende Liste aus der Übungsdatenbank, welche Übungen du schon gemacht hast und welche Muskeln in den letzten drei Tagen dran waren. Name, Körperdaten und Gesundheitswerte gehen nicht mit.
- Claude kann nur Übungen aus dieser Liste nehmen. Sätze und Haltezeiten passt GymBuddy an die gewählte Dauer an.
- Die Gewichte rechnet GymBuddy aus deinen letzten Trainings auf das Wiederholungsziel um. Bei „Locker“ im Gym sind sie 10 % leichter, und das Training zählt nicht für die Steigerung.
- Nach dem Training kannst du es als Plan speichern. Solche Pläne behalten ihr eigenes Wiederholungsziel und steigern getrennt von deinen anderen Plänen.

## Yoga-Bilder
Die 61 Yoga-Haltungen haben einfache Figuren als Bild. Im Menü unter „App und Home Assistant“ bei „Yoga-Bilder“ kannst du für 46 davon farbige Zeichnungen laden. Sie stammen aus der [Yoga API](https://github.com/alexcumplido/yoga-api) von Alexandre Cumplido, teils gemeinfrei, teils von dDara und monkik (flaticon.com). GymBuddy holt sie einmal und speichert sie auf deinem Home Assistant. Mit „Löschen“ sind sie wieder weg.

## Supplements
Im Menü unter „Profil“ bei „Supplements“ trägst du ein, was du nimmst: per Barcode, mit einem Foto der Packung oder aus der Liste. Foto und Text wertet Claude über WhatsToCook aus. Die Menge lässt sich immer selbst einstellen.

Die Empfehlung richtet sich nach der europäischen Lebensmittelbehörde EFSA, für Erwachsene und getrennt nach Geschlecht. Das Minimum ist der Referenzwert für den Tag samt Essen (PRI oder AI), das Maximum die Höchstmenge (UL) oder sichere Menge. GymBuddy empfiehlt so viel, dass das Minimum erreicht ist, und warnt über dem Maximum. Bei Magnesium gelten für Supplements höchstens 250 mg. Für Vitamin K2 und Chrom nennt die EFSA keinen Wert, für Kreatin gilt der EU-Wert von 3 g. Bei Eisen, Vitamin A und Kalium gibt es keine automatische Empfehlung. Die Angaben ersetzen keinen ärztlichen Rat.

Unter „Einschätzung“ steht, was deine Supplements abdecken und was vielleicht sinnvoll ist. Hast du an mindestens sieben der letzten 14 Tage Essen eingetragen, schätzt Claude auf Knopfdruck auch, was bei deiner Ernährung zu kurz kommen könnte, auf Wunsch alle zwei Wochen von selbst. Claude bekommt dafür nur die Namen der Gerichte. Das ist eine grobe Schätzung und ersetzt keinen Blutwert.

Abhaken kannst du auf der Startseite, in der Benachrichtigung oder im Reiter „Ernährung“. Dort stehen die Supplements je nach Uhrzeit bei Frühstück, Mittag- oder Abendessen. Entfällt die Mahlzeit beim Fasten, rücken sie zur nächsten.

Ganz oben schaltest du alle Supplements auf einmal aus, daneben jedes Präparat einzeln. Die Einträge bleiben erhalten. Ist für eine Uhrzeit nichts mehr eingeschaltet, verschwindet der Sensor und die Automation löst nicht mehr aus. Eine laufende Erinnerung beendet GymBuddy über den verbundenen Helfer, ohne sie als genommen zu zählen.

Für die Erinnerung legt die App `sensor.gymbuddy_<name>_supplements_morgens` und `…_abends` an. Ihr Zustand ist die nächste Uhrzeit, das Attribut `text` der fertige Text. Eine Automation löst mit dem Zeitauslöser auf diesen Sensor aus und schickt `{{ state_attr('sensor.gymbuddy_<name>_supplements_morgens', 'text') }}`. Ein Helfer (`input_boolean`) gleicht „Genommen“ ab: Schaltet ihn die Automation ein, ist die Einnahme auch in GymBuddy abgehakt, und umgekehrt. „Auslassen“ zählt dort ebenfalls als erledigt. Heute abgehakte Supplements lösen keine Erinnerung mehr aus.

## Pläne aus einer Datei
Unter „Training“ lädt das Ordner-Symbol eine JSON-Datei: `{"art":"gymbuddy-plaene","plaene":[{"name":"Push","uebungen":[{"uebung":"gv-0025","saetze":3,"kg":60,"alt":[{"uebung":"gv-0289","saetze":3,"kg":24}]}]}]}`

## Live-Puls mit Fitbit Air
Das Band sendet den Puls wie ein Brustgurt über Bluetooth. Die App liest ihn direkt am Handy.

1. In der App Google Health: Verbindungen, Fitbit Air, „Herzfrequenz teilen“ und dort „Immer sichtbar“ einschalten.
2. Home Assistant in **Chrome auf dem Android-Handy** öffnen, über die https-Adresse (Nabu Casa). Die Home-Assistant-App selbst kann kein Bluetooth an Webseiten weitergeben.
3. Training starten, „Puls verbinden“, Band auswählen.

Während des Trainings muss die Seite offen und der Bildschirm an bleiben. Dafür sorgt die App. Bricht die Verbindung ab, verbindet sie sich neu. Lücken in den Pulsdaten werden nicht aufgefüllt.

Verbindet sich das Band nicht: „Herzfrequenz teilen“ aus- und wieder einschalten, andere Puls-Apps schließen und das Band neu auswählen. Es sendet nur an ein Gerät gleichzeitig.

## Puls aus einer Handy-App
Chrome hält die Seite an, sobald eine andere App vorn ist. Eine Puls-App läuft dagegen im Hintergrund weiter. Kann sie ihre Werte an einen Webhook senden, nimmt GymBuddy sie an.

### GymBuddy Puls
Die eigene App für Android ab Version 12 liegt im Ordner `puls-app` dieses Repositorys und wird dort automatisch gebaut. Sie startet und stoppt mit dem Training, misst also nur bei Bedarf.

1. App installieren und im Menü von GymBuddy unter „App und Home Assistant“ bei „Puls-App und Samsung Health“ auf „Einrichten“ tippen, falls noch nicht geschehen.
2. Auf dem Handy dort „Mit GymBuddy Puls verbinden“ antippen, in der App bestätigen und das Band auswählen.
3. Von Hand geht es über die Kachel in den Schnelleinstellungen, das Widget oder „Stopp“ in der Benachrichtigung.

Kommt 15 Minuten lang kein Puls oder läuft die Messung 4 Stunden, schaltet sie sich selbst ab.

Home Assistant kann die Messung über die Companion-App steuern: Nachricht `command_broadcast_intent` mit `intent_package_name: io.github.comcane.gymbuddypuls` und `intent_action: io.github.comcane.gymbuddypuls.START` oder `.STOPP`. Zum Starten braucht es in der Puls-App „Start aus dem Hintergrund erlauben“.

### Andere Puls-App
Zum Beispiel „Heart Rate Monitor“ von XiaochangXu aus F-Droid.

1. Im Menü unter „App und Home Assistant“ bei „Puls-App und Samsung Health“ auf „Einrichten“ tippen. GymBuddy legt dafür eine Automation mit geheimer Adresse in Home Assistant an.
2. Die Adresse kopieren und in der Puls-App als Webhook eintragen. Der Text an GymBuddy ist `{"bpm": "{bpm}"}`, das ist bei dieser App schon voreingestellt.
3. Vor dem Training das Band in der Puls-App verbinden statt in GymBuddy, danach wieder trennen.

Der Puls landet beim laufenden Training, auch wenn GymBuddy nicht offen ist. Er kommt etwa alle 5 Sekunden. Ohne Internet am Handy fehlen die Werte aus dieser Zeit. Home Assistant muss unterwegs erreichbar sein, zum Beispiel über Nabu Casa. Mit „Puls-App entfernen“ löscht GymBuddy die Automation wieder.

## Live-Puls mit Whoop 4
Geht auf demselben Weg, sobald das Band seine Herzfrequenz über Bluetooth sendet („Broadcast Heart Rate“).

## Google Health
Die Integration „Google Health“ von Home Assistant liefert Schlaf, Ruhepuls, Schritte und mehr. Die Einrichtung steht Schritt für Schritt im Menü unter „App und Home Assistant“ bei „Verbindungen“. Danach die Werte einmal mit „Das sind meine Werte“ bestätigen. Fehlt ein Wert, lässt er sich unter „Sensoren selbst zuordnen“ auswählen. Ein Tipp auf eine Kachel zeigt den Langzeitverlauf aus der Statistik von Home Assistant. Er reicht so weit zurück, wie Home Assistant den zugeordneten Sensor schon aufzeichnet.

Von selbst fragt Home Assistant Schritte und Aktivität alle 15 Minuten ab, Schlaf und Körperwerte jede Stunde. Beim Öffnen und beim Zurückkehren stößt GymBuddy die Abfrage zusätzlich an, höchstens alle fünf Minuten, mit dem Knopf oben auf der Startseite und im Reiter „Schlaf“ auch zwischendurch. Neue Werte gibt es erst, wenn das Band sie an die App Google Health übertragen hat. Nach dem Tippen steht dort, von wann sie sind.

### Galaxy Ring und Galaxy Watch
Der Weg ist Samsung Health, Health Connect, Home-Assistant-App, GymBuddy. Die Anleitung steht im Menü unter „App und Home Assistant“ bei „Verbindungen“. Danach ordnet jede Person dort ihr eigenes Handy zu. Es kommen Schlaf mit Phasen, Schritte und Herzfrequenz, etwa alle 15 Minuten. Ruhepuls, HRV und die aktiven Kalorien des Tages gibt Samsung nicht an Health Connect weiter. Die Kalorien-Sensoren der Home-Assistant-App zeigen dann 0 oder Workouts plus einen geschätzten Grundumsatz. GymBuddy lässt sie weg.

Aktive Kalorien, aktive Zeit, Schritte und Strecke kann die App **GymBuddy Puls** ab Version 1.1 direkt aus Samsung Health lesen und etwa alle halbe Stunde an GymBuddy schicken, auch ohne Band. Diese Werte gehen dann vor. Verbunden wird auf dem jeweiligen Handy im Menü unter „App und Home Assistant“ bei „Puls-App und Samsung Health“. Nötig sind Samsung Health ab 6.30.2 und dort der Entwicklermodus („Developer Mode for Data Read“), denn ohne Partnerfreigabe gibt Samsung die Daten nur so frei. Samsung sieht ihn zum Testen vor. Das SDK von Samsung darf nicht weitergegeben werden, deshalb fehlt dieser Teil im automatischen Bau. Wie er dazukommt, steht in `puls-app/samsung/LIES.md`.

## Schlaf
Der äußere Ring zeigt Tief-, REM- und leichten Schlaf. Voll ist er bei der Wunschschlafdauer aus dem Menü. Der innere Ring ist der Schlafscore. Der Reiter „Schlaf“ zeigt jede Nacht mit Woche, Kalender und Aufschlüsselung. Im Menü unter „Darstellung“ lässt er sich ausblenden. Die Schlafkarte auf der Startseite führt trotzdem dorthin. Ebenfalls unter „Darstellung“ wählst du das Design (Standard, Scheibe, Nachtruhe, Waldlauf) und hell oder dunkel, beides je Gerät.

| Bereich | Punkte | Volle Punktzahl |
| --- | --- | --- |
| Dauer | 35 | ab 97 % der Wunschdauer |
| Regelmäßigkeit | 20 | höchstens 30 Minuten neben der üblichen Zeit, Vergleich mit bis zu 14 früheren Nächten |
| Durchschlafen | 15 | ab 85 % der Zeit im Bett geschlafen |
| Schlafphasen | 10 | mindestens 13 % Tiefschlaf und 18 % REM-Schlaf |
| Erholung des Körpers | 10 | HRV und Ruhepuls auf deinem üblichen Niveau, ab 5 früheren Nächten |
| Dein Gefühl | 10 | freiwillige Angabe von „Gerädert“ bis „Topfit“ |

Fehlende Bereiche zählen nicht mit, der Rest wird auf 100 hochgerechnet. Der Aufbau folgt dem Modell RU-SATED für Schlafgesundheit, die Gewichtung stammt von GymBuddy. Das Band schätzt die Schlafphasen, der Score ist deshalb eine Orientierung und keine medizinische Bewertung. Aufgezeichnet werden Nächte ab Version 0.11.0.

## Schlaf und Training
Im Verlauf vergleicht „Schlaf und Training“ deine Trainings nach Nächten unter und ab 70 Punkten, wahlweise nur am Morgen (Beginn zwischen 4 und 11 Uhr). Leistung ist der beste Satz jeder Übung, verglichen mit deinen letzten bis zu drei Trainings dieser Übung. Ein Urteil gibt es ab je vier Trainings nach gutem und schlechtem Schlaf.

Vor dem Training erscheint bei niedrigem Score eine Empfehlung. Bis genug eigene Daten da sind, gilt: unter 70 Punkten nicht steigern, unter 55 etwa 5 % und unter 40 etwa 10 % weniger Gewicht. Danach richtet sie sich nach deinem eigenen Unterschied. Bewusst leichtere Trainings zählen weder für die Steigerung noch für die Auswertung. Hat das Band die Nacht morgens noch nicht übertragen, fragt GymBuddy, wie ausgeruht du bist.

## Cardio
Unter „Training“ die Art wählen und starten. Die Zeit rechnet ab dem Startzeitpunkt und läuft weiter, wenn eine andere App offen oder das Handy gesperrt ist. Mit Puls siehst du Zone und Verlauf seit dem Start. Aus einer Puls-App läuft auch der Puls bei gesperrtem Handy weiter, direkt verbunden nur bei offener Seite. Beim Beenden lässt sich die Dauer anpassen.

## Körperwerte und Renpho-Waage
Gewicht und Körperfett kommen automatisch aus Google Health. Direkt und mit Muskelmasse geht es über die Integration „Renpho (Cloud + Bluetooth)“ (https://github.com/cloudbr34k84/ha-renpho-cloud-ble). Sie trägt auch den bisherigen Verlauf aus dem Renpho-Konto in Home Assistant ein. Danach in GymBuddy im Menü unter „App und Home Assistant“ bei „Verbindungen“ die eigene Person antippen. Eigene Template-Sensoren lassen sich unter „Sensoren selbst zuordnen“ eintragen. Damit ein Langzeitverlauf entsteht, brauchen sie eine Zustandsklasse („measurement“) und eine Einheit.

## Als App auf dem Handy
Home Assistant in Chrome auf dem Handy öffnen (über das Chrome-Symbol, nicht aus einer schon installierten App heraus), über die Adresse, die auch unterwegs funktioniert, und dort anmelden. In GymBuddy im Menü unter „App und Home Assistant“ bei „App auf dem Handy“ auf „Als App installieren“ tippen. Fehlt der Knopf, geht es auch über das Chrome-Menü ⋮ und „Zum Startbildschirm hinzufügen“, solange GymBuddy geöffnet ist. Auf dem Handy blendet GymBuddy die obere Leiste von Home Assistant aus. Am selben Ort lässt sie sich wieder anzeigen und das Menü öffnen.

Die Gestenleiste ganz unten bekommt die Farbe der unteren Leiste von GymBuddy, bei „Auto“ die dunkle. Chrome legt sie beim Installieren fest. Nach einem Wechsel von Farben oder Design die App entfernen und neu installieren, damit sie wieder passt.

### Direktstart
Der Schalter „Direktstart“ steht am selben Ort. Die installierte App zeigt beim Start dann nur das Symbol und danach direkt GymBuddy, ohne den Ladebildschirm von Home Assistant. Er gilt nur für das jeweilige Gerät und braucht eine https-Adresse. In der App von Home Assistant selbst gibt es ihn nicht.

Der Direktstart benutzt die Anmeldung, die Home Assistant in diesem Browser gespeichert hat. Sie wird nur gelesen und geht ausschließlich an dieselbe Adresse. Fehlt sie, in Home Assistant neu anmelden und „Angemeldet bleiben“ wählen. Bei einer abgelehnten Anmeldung oder gestopptem GymBuddy öffnet sich Home Assistant wie gewohnt. Der Grund steht unter dem Schalter. Eine geänderte Startseite erscheint erst beim zweiten Start nach einem Update.

## Was die Zahlen bedeuten
- **Intensität:** 1 bis 10, aus dem Puls berechnet. Er wird als Anteil zwischen Ruhepuls und Maximalpuls gerechnet, 60 Prozent ergeben eine 6. Beim Krafttraining zählt der Durchschnitt der Werte „Puls pro Satz“ ohne Aufwärmsätze, weil die Pausen sonst alles drücken. Beim Cardio zählt der Durchschnitt über die ganze Zeit. Fehlt der Puls bei mehr als der Hälfte, gilt der Durchschnitt deiner letzten fünf Trainings dieser Art. Trainings vor Version 0.17.0 behalten deine eigene Einschätzung. Der Puls zeigt vor allem die Belastung von Herz und Kreislauf. Schwere Sätze mit wenigen Wiederholungen und langen Pausen fallen dadurch eher niedriger aus, als sie sich anfühlen.
- **Belastung:** Intensität mal Minuten, angelehnt an die Session-RPE nach Foster.
- **Pulsbelastung (TRIMP):** Dauer, gewichtet nach Pulshöhe (Banister). Vor allem für Ausdauer aussagekräftig.
- **Pulszonen:** Anteile vom Maximalpuls (50, 60, 70, 80, 90 Prozent). Ohne eigenen Wert gilt 208 minus 0,7 mal Alter.
- **Puls pro Satz:** Höchster Wert von 45 Sekunden vor bis 15 Sekunden nach dem Abhaken.
- **Erholung:** So weit fällt der Puls in den 60 Sekunden danach.
- **Geschätztes Maximalgewicht:** Gewicht mal (1 + Wiederholungen / 30), gerechnet mit höchstens 12 Wiederholungen.

Die Werte sind Schätzungen für das Training und keine medizinische Messung.

## Sensoren in Home Assistant
Die App legt pro Person `sensor.gymbuddy_<name>_letztes_training` und `sensor.gymbuddy_<name>_belastung_7_tage` an. Im Menü unter „App und Home Assistant“ bei „Daten und Sicherung“ lässt sich das abschalten.
