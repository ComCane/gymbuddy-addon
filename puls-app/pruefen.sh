#!/usr/bin/env bash
# Prüft die Testfassung im Emulator: Start und Stopp per Link, Broadcast und Benachrichtigung, Senden an einen nachgebauten Webhook
set -uo pipefail
cd "$(dirname "$0")/raus"; P=io.github.comcane.gymbuddypuls; F=0
ok() { if eval "$2"; then echo "ok      $1"; else echo "FALSCH  $1"; F=1; fi; }
an() { adb shell dumpsys activity services $P | grep -q "isForeground=true"; }
link() { adb shell am start -a android.intent.action.VIEW -c android.intent.category.BROWSABLE -d "'gymbuddypuls://$1'" >/dev/null 2>&1; sleep "${2:-4}"; }
bild() { adb exec-out screencap -p > "$1.png"; }
warte() { for _ in $(seq 20); do [ "$(wc -l < puls.log)" -ge "$1" ] && return 0; sleep 1; done; return 1; }
keytool -genkeypair -keystore test.jks -storepass testtest -alias t -keyalg RSA -validity 30 -dname CN=Test >/dev/null 2>&1
java -jar apksigner.jar sign --ks test.jks --ks-pass pass:testtest test.apk
: > puls.log
python3 - <<'PY' &
from http.server import *
class H(BaseHTTPRequestHandler):
    def log_message(s,*a): pass
    def do_POST(s):
        b=s.rfile.read(int(s.headers['content-length'])).decode(); open('puls.log','a').write(s.path+' '+b+'\n'); s.send_response(200); s.end_headers()
ThreadingHTTPServer(('0.0.0.0',8123),H).serve_forever()
PY
W=$!
adb install -r test.apk; adb logcat -c
adb shell am start -n $P/.HauptSeite >/dev/null; sleep 5; bild 1-neu
link start; ok "ohne Einrichtung startet nichts" "! an"
adb shell pm grant $P android.permission.BLUETOOTH_SCAN; adb shell pm grant $P android.permission.BLUETOOTH_CONNECT; adb shell pm grant $P android.permission.POST_NOTIFICATIONS
link "einrichten?u=https%3A%2F%2Fbeispiel.invalid%2Fapi%2Fwebhook%2Fabcdef123"; bild 2-rueckfrage
adb shell uiautomator dump /sdcard/a.xml >/dev/null; ok "Einrichten fragt nach" "adb shell cat /sdcard/a.xml | grep -q beispiel.invalid"
adb shell input keyevent BACK; sleep 1
link "einrichten?u=https%3A%2F%2Fbeispiel.invalid%2Fanders"; adb shell uiautomator dump /sdcard/a.xml >/dev/null; ok "fremde Adresse abgelehnt" "adb shell cat /sdcard/a.xml | grep -q 'Adresse passt nicht'"
adb shell input keyevent BACK; sleep 1
link "test?u=http%3A%2F%2F10.0.2.2%3A8123%2Fapi%2Fwebhook%2Fabcdef123"
adb shell input keyevent HOME; sleep 2
link start; ok "Link startet" "an"; ok "App bleibt im Hintergrund" "! adb shell dumpsys activity activities | grep -E 'ResumedActivity' | grep -q $P"
warte 3; ok "Puls kommt an" "[ \$(wc -l < puls.log) -ge 3 ]"; ok "Form stimmt" "grep -qE '^/api/webhook/abcdef123 \{\"bpm\":1[0-9]{2}\}\$' puls.log"
adb shell cmd statusbar expand-notifications; sleep 2; bild 3-benachrichtigung; adb shell cmd statusbar collapse; sleep 1
N=$(wc -l < puls.log); adb shell input keyevent POWER; sleep 20; ok "sendet bei gesperrtem Bildschirm" "[ \$(wc -l < puls.log) -ge $((N+3)) ]"; adb shell input keyevent WAKEUP; adb shell wm dismiss-keyguard; sleep 2
adb shell am start -n $P/.HauptSeite >/dev/null; sleep 3; bild 4-laeuft
link stopp; ok "Link stoppt" "! an"; N=$(wc -l < puls.log); sleep 8; ok "danach kein Puls mehr" "[ \$(wc -l < puls.log) -eq $N ]"; ok "Benachrichtigung weg" "! adb shell dumpsys notification --noredact | grep -q 'NotificationRecord.*$P'"
link umschalten; ok "Widget-Link startet" "an"; link umschalten; ok "Widget-Link stoppt" "! an"
adb shell input keyevent HOME; sleep 1; adb shell cmd deviceidle whitelist +$P >/dev/null
adb shell am broadcast -a $P.START -p $P >/dev/null; sleep 4; ok "Home Assistant startet" "an"
adb shell am broadcast -a $P.STOPP -p $P >/dev/null; sleep 4; ok "Home Assistant stoppt" "! an"
adb shell cmd statusbar add-tile $P/.Kachel; sleep 2; adb shell cmd statusbar click-tile $P/.Kachel; sleep 4; ok "Kachel startet" "an"
adb shell cmd statusbar expand-settings; sleep 3; bild 5-kachel; adb shell cmd statusbar collapse
adb shell cmd statusbar click-tile $P/.Kachel; sleep 4; ok "Kachel stoppt" "! an"
# ohne Testband: Die echte Suche darf nicht abstürzen, auch wenn der Emulator kein Band hat
adb shell "run-as $P sed -i 's/name=\"test\" value=\"true\"/name=\"test\" value=\"false\"/' shared_prefs/puls.xml"; adb shell am force-stop $P; link start 12; ok "echte Suche läuft" "an"; link stopp; ok "und endet" "! an"
adb shell cmd uimode night yes; adb shell am start -n $P/.HauptSeite >/dev/null; sleep 3; bild 6-dunkel
# Tageswerte: Die Testfassung bringt feste Werte mit, das Samsung-SDK ist im öffentlichen Bau nicht dabei
adb shell cmd uimode night no; adb shell pm clear $P >/dev/null; : > puls.log
adb shell am start -n $P/.HauptSeite >/dev/null; sleep 4; adb shell uiautomator dump /sdcard/a.xml >/dev/null; ok "ohne SDK keine Samsung-Karte" "! adb shell cat /sdcard/a.xml | grep -q 'Samsung Health verbinden'"
link "samsung?u=https%3A%2F%2Fbeispiel.invalid%2Fapi%2Fwebhook%2Fabcdef123"; adb shell uiautomator dump /sdcard/a.xml >/dev/null; ok "ohne SDK Hinweis" "adb shell cat /sdcard/a.xml | grep -q 'Samsung Health fehlt'"; adb shell am force-stop $P
link "stest?u=http%3A%2F%2F10.0.2.2%3A8123%2Fapi%2Fwebhook%2Fabcdef123"; adb shell uiautomator dump /sdcard/a.xml >/dev/null; bild 7-samsung-frage
K=$(adb shell cat /sdcard/a.xml | grep -oiE 'text="verbinden"[^>]*bounds="\[[0-9]+,[0-9]+\]\[[0-9]+,[0-9]+\]"' | grep -oE '[0-9]+,[0-9]+' | tr ',\n' '  '); ok "fragt vor dem Verbinden" "[ -n '$K' ]"
set -- $K; [ $# = 4 ] && adb shell input tap $((($1+$3)/2)) $((($2+$4)/2)); warte 1; sleep 2; bild 8-samsung
ok "ein Monat Tageswerte kommt an" "grep -q '\"samsung\":{\"tage\"' puls.log && [ \$(head -1 puls.log | grep -o aktivzeit | wc -l) -eq 30 ]"
adb shell uiautomator dump /sdcard/a.xml >/dev/null; ok "zeigt die Werte" "adb shell cat /sdcard/a.xml | grep -q '413 kcal aktiv, 43 min aktiv, 7.918 Schritte\|412 kcal aktiv, 43 min aktiv, 7.918 Schritte'"
adb shell input keyevent HOME; sleep 2; N=$(wc -l < puls.log); adb shell cmd jobscheduler run -f $P 7; warte $((N+1)); ok "sendet im Hintergrund" "[ \$(wc -l < puls.log) -gt $N ]"; ok "danach nur drei Tage" "[ \$(tail -1 puls.log | grep -o aktivzeit | wc -l) -eq 3 ]"
adb logcat -d | grep -E "AndroidRuntime|$P" | grep -vE 'SplashScreenExceptionList|dispatchAppVisibility' | grep -iE "fatal|exception|crash" | head -40 > absturz.log; ok "kein Absturz" "[ ! -s absturz.log ]"; cat absturz.log
kill $W; rm -f test.jks; [ $F = 0 ] && echo ALLES-OK; exit $F
