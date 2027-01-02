#!/usr/bin/env bash
# Baut die App ohne Gradle: aapt2, javac, d8. Ergebnis ohne Unterschrift: raus/puls.apk (zum Installieren) und raus/test.apk (für den Emulator)
set -euo pipefail
cd "$(dirname "$0")"
BT=$(ls -d "$ANDROID_HOME"/build-tools/3[456]* | sort -V | tail -1); JAR=$(ls "$ANDROID_HOME"/platforms/android-3[56]/android.jar | head -1)
read -r CODE NAME < version.txt
echo "Werkzeuge: $BT, $JAR, Version $NAME ($CODE)"
rm -rf bau raus; mkdir -p bau/gen bau/kl raus
"$BT/aapt2" compile --dir res -o bau/res.zip
paket() { "$BT/aapt2" link -I "$JAR" --manifest AndroidManifest.xml --java bau/gen --min-sdk-version 31 --target-sdk-version 34 --version-code "$CODE" --version-name "$NAME" "${@:2}" -o "bau/$1.apk" bau/res.zip; }
paket puls; paket test --debug-mode
javac --release 11 -Xlint:-options -encoding UTF-8 -cp "$JAR" -d bau/kl $(find src bau/gen -name '*.java')
"$BT/d8" --release --min-api 31 --lib "$JAR" --output bau $(find bau/kl -name '*.class')
for x in puls test; do (cd bau && zip -qj "$x.apk" classes.dex); "$BT/zipalign" -f -p 4 "bau/$x.apk" "raus/$x.apk"; done
cp "$BT/lib/apksigner.jar" raus/
"$BT/aapt2" dump badging raus/puls.apk | head -4
