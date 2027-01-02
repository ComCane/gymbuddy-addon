# Änderungen

## 0.20.0
- Samsung Health: Die Handy-App GymBuddy Puls 1.1 kann aktive Kalorien, aktive Zeit, Gesamtverbrauch, Schritte und Strecke aus Samsung Health holen, zum Beispiel vom Galaxy Ring. Ein Band ist dafür nicht nötig. Verbinden im Menü unter „App und Home Assistant“ bei „Puls-App und Samsung Health“
- Neuer Ring „Aktive Zeit“, auf Wunsch statt der Aktivzonenminuten

## 0.19.0
- KI-Bilder für Übungen: Home Assistant erzeugt fehlende Bilder mit einem Bildmodell, zum Beispiel über OpenRouter. Du siehst jedes zuerst als Vorschlag. Im Menü unter „App und Home Assistant“
- 40 weitere Spezialübungen mit Anleitung, noch ohne Bild, zum Beispiel Face Pull sitzend, liegend, im Untergriff und mit Band, Hip Thrust mit Kurzhantel, Band und einbeinig, B-Stance, Cyclist Squat, Lu Raise, Lat Prayer, Katana Extension und Holzhacker
- Jede Übung der Datenbank kann ein eigenes Bild bekommen, auch ein bewegtes GIF. Es gilt für alle Personen
- Galaxy Ring: Falsche Kalorien aus Health Connect werden nicht mehr angezeigt. Samsung gibt dort nur die Kalorien von Workouts weiter
- Die Wachzeit in der Nacht wird jetzt mit übernommen

## 0.18.2
- 25 weitere Übungen mit Anleitung und Zeichnung, zum Beispiel Beinstrecker einbeinig, vertikale Beinpresse, Hackenschmidt rückwärts, Ab Coaster, JM Press und Rumänisches Kreuzheben an der Multipresse, Box Squat, Z-Press, Larsen Press, Gorilla- und Meadows-Rudern, Dead Hang, Hollow Hold und Wandsitzen

## 0.18.1
- 14 neue Übungen mit Anleitung und Zeichnung: Face Pull mit Seil, Hip Thrust (Maschine, Langhantel, Multipresse), Belt Squat, Pendelkniebeuge, Glute Kickback, horizontale Beinpresse, Pallof Press, Bayesian Curl, Rückenstrecker und Rumpfdrehung an der Maschine, Copenhagen Plank, Landmine Press
- Plan aus Screenshots: Fehlt eine Übung trotzdem, legst du sie mit einem Tipp als eigene an

## 0.18.0
- Trainingspläne aus Screenshots: Unter „Training“ bei „Aus Screenshots“ Bilder wählen, Claude liest sie aus und ordnet die Übungen zu. Vor dem Speichern prüfst du alles
- Werte von Galaxy Ring und Galaxy Watch über Health Connect und die Home-Assistant-App, mit Anleitung im Menü unter „App und Home Assistant“ bei „Verbindungen“
- Eigene Handy-App „GymBuddy Puls“: Die Pulsmessung startet und stoppt mit dem Training. Von Hand geht es per Kachel, Widget oder Benachrichtigung. Verbinden im Menü unter „App und Home Assistant“ bei „Puls aus einer Handy-App“

## 0.17.1
- Ein eingetragenes Gericht verschwindet auch bei den anderen Mahlzeiten des Tages aus den geplanten, egal ob du es dort oder über Kochbuch, Favoriten oder „Zuletzt gegessen“ eingetragen hast

## 0.17.0
- Startseite: Alle für heute geplanten Gerichte aus WhatsToCook lassen sich jederzeit eintragen, in der Reihenfolge des Wochenplans. Bisher erschienen Mittag erst ab 11 und Abend ab 17 Uhr
- Gerichte, die in WhatsToCook (ab 1.21.0) nur für eine Person geplant sind, sieht auch hier nur diese Person
- Änderungen am Wochenplan sind beim Zurückkehren zu GymBuddy sofort da
- Die Intensität kommt jetzt aus deinem Puls statt aus eigener Auswahl. Beim Krafttraining zählt der Puls bei den Sätzen, beim Cardio die ganze Zeit. Ohne Puls wird nach den letzten Trainings geschätzt
- Cardio zeigt Puls, Zone und den Pulsverlauf seit dem Start. Beim Krafttraining steht der Verlauf weiterhin nur in den Einzelheiten unter „Verlauf“
- Beim Zurückkehren in ein laufendes Training steht sofort ein Pulswert da statt zwei Strichen
- Übersicht „Gerichte und Favoriten“ im Menü unter „Profil“: eigene Gerichte und alle Favoriten ändern oder löschen

## 0.16.0
- Puls auch bei YouTube und gesperrtem Handy: Eine Puls-App auf dem Handy schickt ihn über einen Webhook in Home Assistant an GymBuddy. Einrichten im Menü unter „App und Home Assistant“ bei „Puls aus einer Handy-App“
- Cardio zeigt und speichert darüber jetzt auch den Puls
- Eigene Gerichte: Aus einem Foto, einer Beschreibung oder einem Eintrag wird ein Gericht. Mengen lassen sich ändern, Zutaten per Text, Barcode oder von Hand ergänzen, und es kann mehrere Portionen ergeben
- Gerichte lassen sich als Favorit speichern. Alle stehen beim Eintragen unter „Gerichte“ zusammen mit dem Kochbuch
- Bereits eingetragene Mahlzeiten: Mit „Zutaten anpassen“ änderst du sie nachträglich

## 0.15.1
- Supplements: ein Schalter für alle und einer je Präparat. Ausgeschaltete erinnern nicht mehr und lassen sich nicht mehr abhaken, die Einträge bleiben erhalten
- Ist für eine Uhrzeit alles ausgeschaltet, endet auch eine Erinnerung, die gerade läuft. Das zählt nicht als genommen
- Erinnerung und Abhaken: zuerst die Menge, dann das Präparat, jedes in einer eigenen Zeile. Darunter steht, wie du es nimmst
- Werte vom Band kommen schneller: Beim Öffnen und beim Zurückkehren in die App fragt Home Assistant sofort bei Google nach, höchstens alle fünf Minuten. Mit dem neuen Knopf oben auf der Startseite und im Reiter „Schlaf“ geht es jederzeit
- Schlaf: Kalender und Verlauf sind jetzt kleine Symbole in der Karte „Schlafscore“, das Zahnrad ist dort weg. Die Schlafdauer stellst du im Menü unter „Profil“ ein
- Schlafring: Bei erreichtem Ziel endet der leichte Schlaf sauber vor dem Tiefschlaf
- Der aktive Reiter ist in allen Designs gleich markiert, mit Farbe und Strich am oberen Rand

## 0.15.0
- Ton am Ende der Satzpause: neun Möglichkeiten zur Auswahl, darunter Gong, Glocke, Boxring und „Kein Ton“. Im Menü unter „Profil“ bei „Satzpausen, Ton und Aufwärmsatz“
- Direktstart: Die Gestenleiste unten ist nicht mehr rot, sondern hat die Farbe der unteren Leiste von GymBuddy. Chrome legt diese Farbe beim Installieren fest, deshalb muss die App auf dem Handy einmal entfernt und neu installiert werden

## 0.14.3
- Yoga-Bilder kommen jetzt nur noch aus der Yoga API, für 46 der 61 Haltungen. Inside Yoga lässt automatische Abrufe nicht zu

## 0.14.2
- Training: „Weiter“ geht immer zur nächsten Übung, nach der letzten einer Muskelgruppe zur ersten der nächsten. Bei der letzten Übung steht „Abschließen“
- Direktstart: Der rote Streifen an der Gestenleiste unten ist weg. Die Startseite reicht jetzt bis zum unteren Rand und bekommt dort die Farbe des Designs
- Direktstart: Eine neue Startseite gilt schon beim nächsten Öffnen
- Yoga: 20 neue Haltungen nach der Liste der Yoga API, zum Beispiel Adler, Krähe, Halbmond und Schmetterling. Sehr anspruchsvolle wie der Handstand kommen nie von selbst in ein KI-Training
- Yoga-Bilder: Auf Wunsch lädt GymBuddy farbige Zeichnungen von Inside Yoga und aus der Yoga API für 58 der 61 Haltungen, im Menü unter „App und Home Assistant“. Sie bleiben auf deinem Home Assistant
- Supplements: Einschätzung, was passt und was vielleicht fehlt. Nach sieben Tagen mit Einträgen schätzt Claude das auch anhand deiner Ernährung, auf Wunsch alle zwei Wochen von selbst
- Supplements stehen im Reiter „Ernährung“ bei der passenden Mahlzeit und lassen sich dort abhaken, auch nachträglich
- Supplements: Die Quellen sind eingeklappt

## 0.14.1
- Supplements: Empfehlung nach den Werten der europäischen Lebensmittelbehörde EFSA für Erwachsene. Das Minimum ist der Referenzwert, gewarnt wird erst über dem Maximum

## 0.14.0
- KI-Training statt „Freies Training“: Yoga, Körpergewicht oder Gym wählen, dazu Muskeln, Ziel, Geräte, Anspruch und Dauer. Claude stellt daraus ein Training aus der Übungsdatenbank zusammen. Nach dem Training fragt GymBuddy, ob es als Plan bleiben soll
- 41 Yoga-Haltungen mit Bild und deutscher Anleitung in der Übungsdatenbank
- Übungen nach Zeit haben einen Countdown, der den Satz selbst abhakt. Beim Yoga geht es danach von allein mit der nächsten Haltung weiter
- Supplements: im Menü unter „Profil“ per Barcode, Foto oder aus der Liste hinzufügen. GymBuddy empfiehlt die Menge nach dem Tagesbedarf der WHO, warnt bei zu viel und sagt, wie du sie einnimmst
- Erinnerung an Supplements über Home Assistant, morgens und abends. Die Benachrichtigung nennt Menge und Mahlzeit. Abhaken geht dort oder auf der Startseite
- Der obere Bereich steht fest, auch die Tagesauswahl bei Ernährung und Schlaf. Nur der Bereich darunter wird gescrollt
- Seitlich wischen wechselt den Reiter. Im laufenden Training und in Fenstern ist das aus
- Kleinere Überschriften, der Inhalt beginnt weiter oben
- Training: An den Übungen steht, wie viele Sätze erledigt sind, zum Beispiel 1/3 nach dem ersten Satz. Vorher steht dort nichts. Angefangene Übungen zeigen das auch, wenn du zu einer anderen wechselst
- Direktstart: kein roter Balken mehr am unteren Rand. Das Startbild bleibt etwas länger stehen und soll den weißen Streifen beim Öffnen verdecken

## 0.13.1
- Startbild in der Farbe des Symbols: weiße Hantel auf Rot, vom Antippen bis GymBuddy da ist. Die Statusleiste folgt danach dem gewählten Design. Das rote Startbild von Android erscheint, sobald die App neu installiert ist

## 0.13.0
- Direktstart: Die installierte App öffnet GymBuddy ohne den Ladebildschirm von Home Assistant. Einschalten im Menü unter „App und Home Assistant“ bei „App auf dem Handy“, gilt nur für das jeweilige Gerät. Klappt etwas nicht, startet die App wie bisher über Home Assistant
- Beim Wechsel zwischen Reitern und Tagen springt nichts mehr: Menüsymbol, Tagesleiste und erste Karte sitzen überall auf derselben Höhe

## 0.12.0
- Essen eintragen: vier Symbole für Barcode, Foto oder Text, Kochbuch und Favoriten, darunter „Zuletzt gegessen“. Der Stern an einem Eintrag macht ihn zum Favoriten
- Drei weitere Designs im Menü unter „Darstellung“: Scheibe, Nachtruhe und Waldlauf, jeweils hell und dunkel. Gilt je Gerät
- Die Zurück-Geste des Handys schließt Fenster und führt eine Ebene zurück, statt die App zu verlassen
- Fenster kommen auf dem Handy von unten und schließen auch mit einem Tipp daneben. Überall dasselbe X und derselbe Zurück-Pfeil
- Größere Tippflächen, einheitliche Schriftgrößen und Abstände. Meldungen erscheinen auch über offenen Fenstern
- Ernährung: alle Mahlzeiten in einer Karte, Eintragen über das Plus
- Verlauf: die letzten 8 Trainings, der Rest auf Tippen

## 0.11.0
- Schlafscore bis 100 Punkte aus Dauer, Regelmäßigkeit, Durchschlafen, Schlafphasen, Erholung und deinem Gefühl
- Neuer Reiter „Schlaf“ in der unteren Leiste, ausblendbar im Menü unter „Darstellung“
- Schlaf mit zwei Ringen wie bei den Tageszielen: außen Schlafphasen gegen die Wunschdauer, innen der Score. Dazu Woche, Kalender und Aufschlüsselung je Nacht
- Schlaf und Training: Auswertung im Verlauf, ob du nach schlechtem Schlaf morgens schwächer trainierst oder Gewicht reduzierst. Vor dem Training kommt bei niedrigem Score eine Empfehlung, auf Wunsch mit automatisch leichteren Gewichten
- Cardio: Art wählen und starten. Die Zeit läuft weiter, auch wenn das Handy etwas anderes macht. Strecke und Kalorien sind freiwillig
- Trainingsseite: Cardio oben, dann die Pläne, darunter „Frei“, „Neuer Plan“ und Plan-Datei
- Startseite mit Datum, Logo und Name wie in WhatsToCook. „Karten anordnen“ steht ganz unten
- Das Menü sitzt oben rechts statt in der unteren Leiste, zum Aufklappen und mit Symbolen
- Intervallfasten: Fastenbeginn in Viertelstunden, das Ende steht daneben

## 0.10.0
- Leiste unten nur noch mit Symbolen. Aus „Ich“ ist ein Menü (drei Striche) geworden
- Menü neu geordnet: Profil, Übungsdatenbank, Darstellung, App und Home Assistant
- Farben wählbar: Auto, Hell oder Dunkel. Gilt je Gerät
- Trainingsseite kompakter: „Frei“, „Neuer Plan“, Ordner-Symbol zum Laden einer Plan-Datei. Pläne zeigen Übungszahl und Muskelgruppen
- Startseite: Symbol statt „Verlauf“ bei Tageszielen und Schlaf

## 0.9.1
- Trainingsansicht kompakter: flachere Satzzeilen, die Pausenzeile mit „+30 s“ und „Überspringen“ ist weg
- Ist die Pause vorbei, steht in der Uhr „LOS!“
- Notiz je Übung über die drei Punkte. Sie steht grau unter dem Namen
- Kurzhantel und Kettlebell: Über den Gewichten steht, ob sie je Hantel, gesamt oder für eine einzelne Hantel gelten. Umstellen geht über die drei Punkte
- Bewegtes Gewicht zählt bei „je Hantel“ beide Hanteln, auch für frühere Trainings

## 0.9.0
- Neue Trainingsansicht: oben Puls mit Zone und Uhr, darunter Muskelpartien, Übungen mit Varianten und die Sätze der gewählten Übung
- „Weiter“ springt zur nächsten offenen Übung, „+“ hängt einen Satz an, der Doppelhaken erledigt alle Sätze der Übung
- Haken ohne Eingabe übernimmt die grau vorgeschlagenen Wiederholungen
- Pause mit Restzeit oben, „+30 s“ und „Überspringen“. Das Signal kommt auch, wenn eine andere Seite offen ist
- Variante lässt sich mitten in der Übung wechseln, erledigte Sätze bleiben erhalten
- Verlauf mit Statistik: Trainings, Sätze, bewegtes Gewicht, Trainingszeit und Puls für 30 Tage, 3 Monate, 1 Jahr oder alles, dazu Balken je Woche oder Monat
- Behoben: Der Wechsel von einem Menü in das nächste Fenster konnte ein leeres Fenster zeigen

## 0.8.0
- Alle 1.324 Übungen haben deutsche Namen, die Suche findet auch die englischen
- Anleitungen auf Deutsch: Fehlt die Übersetzung, macht sie Claude beim ersten Öffnen über WhatsToCook. Danach ist sie gespeichert
- Ausweichübungen: Im Plan lassen sich ähnliche Übungen zusammenfassen. Im Training wählst du, welche du machst
- Aufwärmsatz: im Training oder von selbst eingeplant. Er zählt nicht für Steigerung und bewegtes Gewicht
- Satzpausen unter „Ich“ bei „Training“: nach dem Aufwärmsatz, nach jedem Satz und bis zur nächsten Übung. Sie ersetzen die Pausen in den Plänen

## 0.7.1
- Steigende Gewichte von Satz zu Satz: Die Empfehlung hebt nur den schwersten Satz an, die leichteren Sätze davor bleiben
- Plan-Dateien können eigene Übungen mit Bild, deutsche Namen und Gewichte je Satz enthalten

## 0.7.0
- Barcode scannen: mit der Kamera, per Foto oder mit den Ziffern. Die Nährwerte kommen von Open Food Facts, die Menge gibst du in Gramm oder Milliliter an
- Foto oder Text auswerten: Claude schätzt Bestandteile, Mengen und Nährwerte. Vor dem Eintragen lässt sich alles ändern. Braucht WhatsToCook ab 1.16.0 mit hinterlegtem Claude-Schlüssel
- Unbekanntes Produkt: Nährwerttabelle fotografieren oder eintippen, beim nächsten Scan kennt GymBuddy es

## 0.6.0
- Ernährung: großer Tageskopf mit Pfeilen und Wochenleiste, jeder Tag mit Kalorienring. Kommende Tage zeigen das geplante Essen aus WhatsToCook
- Bedarf und Makroziele öffnen sich über das Zahnrad in der Übersicht
- Intervallfasten, wenn du es unter „Ich“ einschaltest: Essensfenster mit Restzeit, ausgelassene Mahlzeiten sind eingeklappt, Fastentage wählbar

## 0.5.0
- Startseite mit Ringen für drei Tagesziele deiner Wahl, dazu Tagesansicht mit Stundenverlauf und Kalender
- Bereiche und Kacheln auf „Heute“ lassen sich per Ziehen anordnen und ausblenden
- Neuer Reiter „Ernährung“: Kalorienbedarf nach sechs Modellen, Makroziele, Tagesprotokoll mit eigenen Einträgen
- Verknüpfung mit WhatsToCook (ab 1.15.0): fragt beim geplanten Essen, ob und wie viele Portionen du gegessen hast
- Wiederholungsziel je Übung (6–8, bei Körpergewicht, Widerstandsband und Zusatzgewicht 12–15) mit Empfehlung für das nächste Gewicht. In der Übung anpassbar
- Reiter „Ich“ mit Profil, Zielen und Einstellungen ersetzt „Mehr“. Die Übungsdatenbank liegt jetzt dort
- Trainingspläne aus einer Datei laden
- Körperfett und Muskeln zählen erst ab der Waage, die sie wirklich misst

## 0.4.0
- Neue Karte „Körper“ mit Gewicht, Fett und Muskeln direkt von der Renpho-Waage, Vergleich mit den Wochen davor, kurzer Einordnung und Tipp
- Muskeln und Fett nach Körperteil, wenn die Waage das misst
- Verlauf erkennt, ab wann die Waage anders misst (neues Gerät, anderer Modus), und vergleicht nicht darüber hinweg
- Nur echte Messungen zählen. Bisher galt der letzte Wert der Waage jeden Tag als neue Messung
- „Heute“ fragt einmal, welche Person im Renpho-Konto du bist

## 0.3.1
- App-Installation startet direkt aus GymBuddy, ohne Zwischenseite. Klappt der Knopf nicht, installiert auch das Chrome-Menü GymBuddy statt Home Assistant

## 0.3.0
- Körperfett und Muskelmasse mit Langzeitverlauf
- Renpho-Waage: Ist sie in Home Assistant eingebunden, unter „Mehr“ einmal die eigene Person antippen, dann kommen die Werte direkt von dort
- Verlauf von Gewicht, Körperfett und Muskelmasse mit 7-Tage-Schnitt
- Jeder Wert lässt sich einem beliebigen Sensor zuordnen, auch einem eigenen Template-Sensor
- App-Installation: GymBuddy lässt sich neben anderen Apps von derselben Adresse installieren und erklärt, wenn Chrome sie blockiert

## 0.2.1
- Gewicht von einer gemeinsam genutzten Waage: Werte anderer Personen zählen nicht mehr mit
- Sensoren in Home Assistant entstehen erst nach dem ersten Training und verschwinden, wenn du sie abschaltest

## 0.2.0
- Schlaf als Ringdiagramm: 100 % ist deine Wunschdauer aus „Mehr“. Dazu eine kurze Einordnung und ein Tipp
- Langzeitverlauf: Auf eine Kachel tippen zeigt 30 Tage, 3 Monate, 1 Jahr oder alles aus der Langzeitstatistik von Home Assistant
- GymBuddy als eigene App mit eigenem Symbol auf den Startbildschirm legen, über Chrome auf dem Handy
- Auf dem Handy verschwindet die obere Leiste von Home Assistant. Unter „Mehr“ lässt sie sich wieder anzeigen
- Live-Puls: bleibt nicht mehr bei „Verbindet“ hängen. Reagiert das Band nicht, versucht GymBuddy es von selbst neu und nennt den Grund
- Live-Puls: Kommt vom Band kein Wert mehr, verbindet sich GymBuddy neu, statt den alten Puls stehen zu lassen
- Aktive Kalorien aus Google Health erscheinen jetzt auch bei deutschen Sensornamen

## 0.1.0
- Erste Version: Pläne, Training mit Live-Puls, Übungsdatenbank mit eigenen Übungen, Verlauf, Belastung und Google-Health-Werte
