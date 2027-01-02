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
cp "$BT"/lib/{apksigner,d8}.jar raus/
# Freie Bibliotheken (Apache 2.0), die das Samsung-SDK braucht. Der Samsung-Teil selbst kommt erst außerhalb dieses Baus dazu, siehe samsung/LIES.md
mkdir -p raus/frei
for x in org/jetbrains/kotlin/kotlin-stdlib/2.0.21/kotlin-stdlib-2.0.21 org/jetbrains/kotlin/kotlin-parcelize-runtime/2.0.21/kotlin-parcelize-runtime-2.0.21 org/jetbrains/kotlin/kotlin-android-extensions-runtime/2.0.21/kotlin-android-extensions-runtime-2.0.21 org/jetbrains/kotlinx/kotlinx-coroutines-core-jvm/1.9.0/kotlinx-coroutines-core-jvm-1.9.0 org/jetbrains/kotlinx/kotlinx-coroutines-android/1.9.0/kotlinx-coroutines-android-1.9.0 com/google/code/gson/gson/2.11.0/gson-2.11.0; do curl -sSfL --retry 3 -o "raus/frei/${x##*/}.jar" "https://repo1.maven.org/maven2/$x.jar"; done
"$BT/d8" --release --min-api 31 --lib "$JAR" --output raus/frei.zip raus/frei/*.jar
"$BT/aapt2" dump badging raus/puls.apk | head -4
