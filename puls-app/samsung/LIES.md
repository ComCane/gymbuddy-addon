# Samsung Health

`Samsung.java` liest Tageswerte über das Samsung Health Data SDK. Das SDK darf nicht weitergegeben werden. Es liegt deshalb nicht in diesem Repo, und der automatische Bau lässt diesen Teil weg. Die App funktioniert dann ohne die Karte „Samsung Health“.

Wer ihn selbst dazubauen will: SDK bei Samsung herunterladen (developer.samsung.com/health/data), `Samsung.java` dagegen übersetzen, mit `d8` in Dex umwandeln und zusammen mit `frei.zip` aus dem Zweig `puls-bau` in `puls.apk` legen, danach unterschreiben.

Ohne Partnerfreigabe von Samsung liest die App nur, wenn in Samsung Health der Entwicklermodus an ist.
