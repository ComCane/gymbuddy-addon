"""Trainingsbuch: Server der Home-Assistant-App. Nur Standardbibliothek.

Alles Persönliche ist nach der in Home Assistant angemeldeten Person getrennt.
"""
import datetime, gzip, json, math, os, re, secrets, sqlite3, threading, time
import urllib.error, urllib.parse, urllib.request
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

HERE = os.path.dirname(os.path.abspath(__file__))
DATA = os.environ.get("TB_DATA", "/data")
MEDIEN = os.environ.get("TB_MEDIEN", os.path.join(HERE, "medien"))
HA_API = os.environ.get("TB_HA", "http://supervisor/core/api")
DEV = bool(os.environ.get("TB_DEV"))
INGRESS = "172.30.32.2"
VERSION = "0.1.0"
MAX_BODY = 6_000_000
ARTEN = {"plan", "uebung", "training", "profil"}
BILD = {"jpg": "image/jpeg", "png": "image/png", "webp": "image/webp", "gif": "image/gif"}
LOCK = threading.RLock()
os.makedirs(os.path.join(DATA, "bilder"), exist_ok=True)
DB = sqlite3.connect(os.path.join(DATA, "trainingsbuch.db"), check_same_thread=False)
DB.executescript("""
PRAGMA journal_mode=WAL;
CREATE TABLE IF NOT EXISTS doc(person TEXT, art TEXT, id TEXT, data TEXT, zeit REAL, PRIMARY KEY(person, art, id));
CREATE TABLE IF NOT EXISTS puls(person TEXT, training TEXT, t INTEGER, bpm INTEGER, PRIMARY KEY(person, training, t)) WITHOUT ROWID;
CREATE TABLE IF NOT EXISTS tageswert(person TEXT, tag TEXT, wert TEXT, zahl REAL, PRIMARY KEY(person, tag, wert)) WITHOUT ROWID;
CREATE TABLE IF NOT EXISTS bild(id TEXT PRIMARY KEY, person TEXT);
CREATE TABLE IF NOT EXISTS person(id TEXT PRIMARY KEY, name TEXT);
""")


class Fail(Exception):
    def __init__(self, text, status=400):
        super().__init__(text)
        self.status = status


# ---------- Speicher ----------
def docs(person, art):
    with LOCK:
        return [json.loads(r[0]) for r in DB.execute("SELECT data FROM doc WHERE person=? AND art=? ORDER BY zeit DESC", (person, art))]


def doc(person, art, key):
    with LOCK:
        r = DB.execute("SELECT data FROM doc WHERE person=? AND art=? AND id=?", (person, art, key)).fetchone()
    return json.loads(r[0]) if r else None


def setze(person, art, key, data):
    if art not in ARTEN or not re.fullmatch(r"[\w-]{1,60}", str(key or "")) or not isinstance(data, dict):
        raise Fail("Ungültige Daten")
    with LOCK, DB:
        DB.execute("INSERT INTO doc VALUES(?,?,?,?,?) ON CONFLICT(person,art,id) DO UPDATE SET data=excluded.data, zeit=excluded.zeit",
                   (person, art, key, json.dumps({**data, "id": key}, ensure_ascii=False), time.time()))


def loesche(person, art, key):
    with LOCK, DB:
        DB.execute("DELETE FROM doc WHERE person=? AND art=? AND id=?", (person, art, str(key)))
        if art == "training":
            DB.execute("DELETE FROM puls WHERE person=? AND training=?", (person, str(key)))


def puls(person, training):
    with LOCK:
        return [list(r) for r in DB.execute("SELECT t,bpm FROM puls WHERE person=? AND training=? ORDER BY t", (person, training))]


def profil(person):
    return doc(person, "profil", "profil") or {}


# ---------- Home Assistant ----------
def ha(path, body=None, roh=False):
    req = urllib.request.Request(HA_API + path, None if body is None else json.dumps(body).encode(),
                                 {"Authorization": "Bearer " + os.environ.get("SUPERVISOR_TOKEN", ""), "content-type": "application/json"})
    try:
        with urllib.request.urlopen(req, timeout=20) as r:
            text = r.read()
        return text.decode() if roh else json.loads(text)
    except (OSError, ValueError) as e:
        print("Home Assistant meldet bei", path, e)
        raise Fail("Home Assistant antwortet gerade nicht.", 502)


# Schlüssel: (Muster in Entitäts-ID oder Name, Ausschluss). Deutsch und Englisch, weil HA die Namen übersetzt.
WERTE = {
    "ruhepuls": (r"resting_heart_rate|ruhepuls|ruheherzfrequenz", None),
    "hrv": (r"heart_rate_variability|herzfrequenzvariab|herzratenvariab|_hrv", None),
    "puls": (r"heart_rate|herzfrequenz", r"resting|variab|ruhe|zone|zeit|time|min|max|average|durchschnitt"),
    "schlaf": (r"time_asleep|asleep|schlafdauer|sleep_duration|schlafzeit|zeit_im_schlaf", r"fall|einschlaf|deep|light|rem|tief|leicht|unknown|unspecified"),
    "tiefschlaf": (r"deep_sleep|tiefschlaf|deep", None),
    "remschlaf": (r"rem_sleep|rem_schlaf|(^|_)rem(_|$)", None),
    "leichtschlaf": (r"light_sleep|leichtschlaf|leichter_schlaf", None),
    "schritte": (r"steps|schritte", r"sensor$"),
    "zonenminuten": (r"active_zone_minutes|aktivzonen|zonenminuten", r"cardio|peak|fat|spitze|fett"),
    "aktivkalorien": (r"active_calories|aktive_kalorien|aktivkalorien", None),
    "distanz": (r"distance|distanz|strecke", None),
    "spo2": (r"oxygen_saturation|sauerstoff|spo2", None),
    "atem": (r"respiratory_rate|atemfrequenz", None),
    "vo2max": (r"vo2", None),
    "gewicht": (r"weight|gewicht|_mass$", r"bone|water|lean|body_water|knochen"),
    "akku": (r"battery|batterie|akku", r"state|health|power|temperature|cycle"),
    "sync": (r"last_sync|letzte_synchron", None),
}
FAKTOR = {"h": 60, "min": 1, "s": 1 / 60}


def slug(s):
    for a, b in (("ä", "a"), ("ö", "o"), ("ü", "u"), ("ß", "ss")):
        s = s.replace(a, b)
    return re.sub(r"[^a-z0-9]+", "_", s.lower()).strip("_")


def passt(key, e):
    ja, nein = WERTE[key]
    text = [e["entity_id"].split(".", 1)[1], slug(str((e.get("attributes") or {}).get("friendly_name") or ""))]
    return any(re.search(ja, t) and not (nein and re.search(nein, t)) for t in text)


_cache = {"zeit": 0, "google": [], "states": {}}


def sensoren():
    with LOCK:
        if time.time() - _cache["zeit"] < 60:
            return _cache["google"], _cache["states"]
    google = json.loads(ha("/template", {"template": "{{ integration_entities('google_health') | list | tojson }}"}, roh=True))
    states = {e["entity_id"]: e for e in ha("/states") if e["entity_id"].startswith("sensor.")}
    with LOCK:
        _cache.update(zeit=time.time(), google=google, states=states)
    return google, states


def zahl(e, key):
    try:
        n = float(e["state"])
    except (ValueError, KeyError, TypeError):
        return None
    if not math.isfinite(n):
        return None
    unit = (e.get("attributes") or {}).get("unit_of_measurement")
    if "schlaf" in key:
        n *= FAKTOR.get(unit, 1)
    if key == "distanz" and unit == "m":
        n /= 1000
    return round(n, 2)


def zuordnung(person):
    """Welcher HA-Sensor liefert welchen Wert. Google Health automatisch, alles andere nur nach eigener Wahl."""
    p = profil(person)
    google, states = sensoren()
    wahl = p.get("sensoren") or {}
    out = {}
    for key in WERTE:
        w = wahl.get(key)
        if w == "aus":
            continue
        if w in states:
            out[key] = states[w]
        elif p.get("google"):
            out[key] = next((states[g] for g in sorted(google) if g in states and passt(key, states[g])), None)
    return {k: v for k, v in out.items() if v}


def gesundheit(person):
    try:
        google, states = sensoren()
        z = zuordnung(person)
    except Fail as e:
        return {"fehler": str(e), "werte": {}, "google": False, "kandidaten": {}, "trend": {}}
    werte, heute = {}, datetime.date.today().isoformat()
    with LOCK, DB:
        for key, e in z.items():
            if key == "sync":
                if e["state"] not in ("unknown", "unavailable"):
                    werte[key] = {"text": e["state"], "sensor": e["entity_id"]}
                continue
            n = zahl(e, key)
            if n is None:
                continue
            werte[key] = {"zahl": n, "sensor": e["entity_id"], "zeit": e.get("last_updated")}
            if key not in ("akku", "puls"):
                DB.execute("INSERT INTO tageswert VALUES(?,?,?,?) ON CONFLICT(person,tag,wert) DO UPDATE SET zahl=excluded.zahl", (person, heute, key, n))
        trend = {}
        ab = (datetime.date.today() - datetime.timedelta(days=30)).isoformat()
        for tag, key, n in DB.execute("SELECT tag,wert,zahl FROM tageswert WHERE person=? AND tag>=? ORDER BY tag", (person, ab)):
            trend.setdefault(key, []).append([tag, n])
    eigene = lambda i: not i.startswith("sensor.trainingsbuch_")
    kandidaten = {k: [{"id": i, "name": (e.get("attributes") or {}).get("friendly_name") or i} for i, e in sorted(states.items()) if eigene(i) and passt(k, e)][:40] for k in WERTE}
    besitzer = next((r[0] for r in DB.execute("SELECT person FROM doc WHERE art='profil'") if r[0] != person and profil(r[0]).get("google")), None)
    return {"werte": werte, "google": bool(google), "vergeben": bool(besitzer), "kandidaten": kandidaten, "trend": trend}


# ---------- Auswertung ----------
def grenzen(person):
    """Maximal- und Ruhepuls. HFmax: eigener Wert, sonst Tanaka (208 - 0,7 x Alter)."""
    p = profil(person)
    hfmax = p.get("hfmax")
    if not hfmax and p.get("geburtsjahr"):
        hfmax = round(208 - 0.7 * (datetime.date.today().year - int(p["geburtsjahr"])))
    ruhe = p.get("ruhepuls")
    if not ruhe:
        with LOCK:
            r = DB.execute("SELECT zahl FROM tageswert WHERE person=? AND wert='ruhepuls' ORDER BY tag DESC LIMIT 1", (person,)).fetchone()
        ruhe = r[0] if r else None
    return hfmax, ruhe


ZONEN = [0.5, 0.6, 0.7, 0.8, 0.9]


def auswerten(t, werte, hfmax, ruhe, weiblich=False):
    start, ende = t.get("start") or 0, t.get("ende") or t.get("start") or 0
    saetze = [s for u in t.get("uebungen", []) for s in u.get("saetze", []) if s.get("fertig")]
    out = {"dauer": max(0, round(ende - start)), "saetze": len(saetze),
           "volumen": round(sum((s.get("kg") or 0) * (s.get("wdh") or 0) for s in saetze), 1)}
    if t.get("rpe"):
        out["belastung"] = round(t["rpe"] * out["dauer"] / 60)  # Session-RPE nach Foster
    werte = [(x, b) for x, b in werte if 30 <= b <= 230 and start - 5 <= x <= ende + 90]
    im = [(x, b) for x, b in werte if x <= ende]
    if len(im) < 2:
        return out
    dauer = summe = trimp = 0
    zonen = [0] * 6  # unter Zone 1, Zone 1 bis 5
    a, k = (0.86, 1.67) if weiblich else (0.64, 1.92)
    r = ruhe or 60
    for (x, b), (y, _) in zip(im, im[1:]):
        dt = y - x
        if dt > 15:  # Funkloch: nichts erfinden
            continue
        dauer += dt
        summe += b * dt
        if hfmax:
            zonen[sum(b >= g * hfmax for g in ZONEN)] += dt
            hrr = min(1, max(0, (b - r) / (hfmax - r))) if hfmax > r else 0
            trimp += dt / 60 * hrr * a * math.exp(k * hrr)
    if dauer:
        out.update(puls_schnitt=round(summe / dauer), puls_max=max(b for _, b in im), puls_dauer=round(dauer))
        if hfmax:
            out.update(zonen=[round(z) for z in zonen], trimp=round(trimp), hfmax=hfmax, ruhe_geschaetzt=not ruhe)
    for u in t.get("uebungen", []):
        for s in u.get("saetze", []):
            s.pop("puls", None), s.pop("erholung", None)
            f = s.get("fertig")
            if not f:
                continue
            fenster = [b for x, b in werte if f - 45 <= x <= f + 15]
            if fenster:
                s["puls"] = max(fenster)
                nach = [b for x, b in werte if f + 55 <= x <= f + 65]
                if nach:
                    s["erholung"] = s["puls"] - round(sum(nach) / len(nach))
    return out


def abschliessen(person, key):
    t = doc(person, "training", key)
    if not t:
        raise Fail("Das Training gibt es nicht mehr.", 404)
    if not t.get("ende"):
        raise Fail("Das Training läuft noch.")
    hfmax, ruhe = grenzen(person)
    t["auswertung"] = auswerten(t, puls(person, key), hfmax, ruhe, profil(person).get("geschlecht") == "w")
    setze(person, "training", key, t)
    threading.Thread(target=melden, args=(person,), daemon=True).start()
    return t


def melden(person):
    """Schreibt Kennzahlen als Sensoren nach Home Assistant, für Dashboards und Automationen."""
    if profil(person).get("sensoren_aus"):
        return
    with LOCK:
        r = DB.execute("SELECT name FROM person WHERE id=?", (person,)).fetchone()
    name = (r and r[0]) or "ich"
    basis = "/states/sensor.trainingsbuch_" + (slug(name) or "ich")
    fertig = sorted((t for t in docs(person, "training") if t.get("ende")), key=lambda t: t["start"])
    woche = [t for t in fertig if t["start"] > time.time() - 7 * 86400]
    aw = lambda t: t.get("auswertung") or {}
    try:
        if fertig:
            t = fertig[-1]
            ha(basis + "_letztes_training", {"state": datetime.datetime.fromtimestamp(t["ende"], datetime.timezone.utc).isoformat(), "attributes": {
                "friendly_name": f"Trainingsbuch {name} letztes Training", "device_class": "timestamp", "icon": "mdi:dumbbell", "training": t.get("name"),
                "dauer_min": round(aw(t).get("dauer", 0) / 60), "volumen_kg": aw(t).get("volumen"), "puls_schnitt": aw(t).get("puls_schnitt"),
                "puls_max": aw(t).get("puls_max"), "belastung": aw(t).get("belastung"), "trimp": aw(t).get("trimp")}})
        ha(basis + "_belastung_7_tage", {"state": sum(aw(t).get("belastung") or 0 for t in woche), "attributes": {
            "friendly_name": f"Trainingsbuch {name} Belastung 7 Tage", "state_class": "measurement", "icon": "mdi:weight-lifter", "trainings": len(woche)}})
    except Fail:
        pass


def hintergrund():
    while True:
        with LOCK:
            leute = [r[0] for r in DB.execute("SELECT id FROM person")]
        for p in leute:
            try:
                if profil(p).get("google") or profil(p).get("sensoren"):
                    gesundheit(p)
                melden(p)
            except Exception as e:
                print("Hintergrund:", repr(e))
        time.sleep(1800)


# ---------- HTTP ----------
def bildart(raw):
    for art, kopf in (("jpg", b"\xff\xd8\xff"), ("png", b"\x89PNG\r\n\x1a\n"), ("gif", b"GIF8")):
        if raw.startswith(kopf):
            return art
    if raw[:4] == b"RIFF" and raw[8:12] == b"WEBP":
        return "webp"
    raise Fail("Bitte ein Bild wählen (JPG, PNG, WebP oder GIF).")


with open(os.path.join(HERE, "uebungen.json"), "rb") as _f:
    KATALOG = gzip.compress(json.dumps(json.load(_f), ensure_ascii=False, separators=(",", ":")).encode(), 9)


class Handler(BaseHTTPRequestHandler):
    protocol_version = "HTTP/1.1"

    def log_message(self, *args):
        pass

    def reply(self, data, status=200, kind="application/json; charset=utf-8", extra=None):
        if not isinstance(data, bytes):
            data = json.dumps(data, ensure_ascii=False).encode()
        self.send_response(status)
        for k, v in {"Content-Type": kind, "Content-Length": str(len(data)), "X-Content-Type-Options": "nosniff", "Cache-Control": "no-store", **(extra or {})}.items():
            self.send_header(k, v)
        self.end_headers()
        self.wfile.write(data)

    def datei(self, pfad, kind):
        with open(pfad, "rb") as f:
            self.reply(f.read(), kind=kind, extra={"Cache-Control": "private, max-age=2592000"})

    def person(self):
        key = self.headers.get("X-Remote-User-Id") or ("dev" if DEV else "")
        if not re.fullmatch(r"[\w-]{1,64}", key):
            raise Fail("Home Assistant hat keine angemeldete Person übergeben.", 403)
        name = self.headers.get("X-Remote-User-Display-Name") or self.headers.get("X-Remote-User-Name") or "Ich"
        with LOCK, DB:
            DB.execute("INSERT INTO person VALUES(?,?) ON CONFLICT(id) DO UPDATE SET name=excluded.name WHERE name<>excluded.name", (key, name[:80]))
        return key, name[:80]

    def run(self, action):
        if not DEV and self.client_address[0] != INGRESS:
            self.close_connection = True
            return self.reply({"error": "Nur über Home Assistant erreichbar."}, 403)
        try:
            action(urllib.parse.urlsplit(self.path).path.strip("/"))
        except Fail as e:
            self.reply({"error": str(e)}, e.status)
        except (BrokenPipeError, ConnectionResetError):
            pass
        except Exception as e:
            print("Fehler:", repr(e))
            self.reply({"error": "Da ist etwas schiefgegangen. Mehr steht im Protokoll der App."}, 500)

    def do_GET(self):
        self.run(self.get)

    def do_POST(self):
        self.run(self.post)

    def get(self, path):
        if path == "":
            with open(os.path.join(HERE, "index.html"), "rb") as f:
                return self.reply(f.read(), kind="text/html; charset=utf-8")
        m = re.fullmatch(r"medien/(images/[\w-]+\.jpg|videos/[\w-]+\.gif)", path)
        if m and os.path.isfile(os.path.join(MEDIEN, m[1])):
            return self.datei(os.path.join(MEDIEN, m[1]), BILD[m[1][-3:]])
        if path == "api/katalog":
            if "gzip" in (self.headers.get("Accept-Encoding") or ""):
                return self.reply(KATALOG, extra={"Content-Encoding": "gzip", "Cache-Control": "private, max-age=2592000"})
            return self.reply(gzip.decompress(KATALOG))
        wer, name = self.person()
        m = re.fullmatch(r"bild/([0-9a-f]{20}\.(jpg|png|webp|gif))", path)
        if m:
            with LOCK:
                ok = DB.execute("SELECT 1 FROM bild WHERE id=? AND person=?", (m[1], wer)).fetchone()
            if ok and os.path.isfile(os.path.join(DATA, "bilder", m[1])):
                return self.datei(os.path.join(DATA, "bilder", m[1]), BILD[m[2]])
        if path == "api/stand":
            hfmax, ruhe = grenzen(wer)
            return self.reply({"version": VERSION, "person": name, "uebungen": docs(wer, "uebung"), "plaene": docs(wer, "plan"),
                               "trainings": sorted(docs(wer, "training"), key=lambda t: -(t.get("start") or 0)),
                               "profil": profil(wer), "hfmax": hfmax, "ruhe": ruhe})
        if path == "api/gesundheit":
            return self.reply(gesundheit(wer))
        if path == "api/puls":
            q = urllib.parse.parse_qs(urllib.parse.urlsplit(self.path).query)
            return self.reply({"werte": puls(wer, q.get("training", [""])[0])})
        if path == "api/sicherung":
            alles = {"schema": 1, "art": "trainingsbuch-sicherung", **{a: docs(wer, a) for a in sorted(ARTEN)}}
            alles["puls"] = {t["id"]: puls(wer, t["id"]) for t in alles["training"]}
            return self.reply(json.dumps(alles, ensure_ascii=False, indent=1).encode(), extra={"Content-Disposition": 'attachment; filename="trainingsbuch-sicherung.json"'})
        raise Fail("Nicht gefunden", 404)

    def post(self, path):
        try:
            size = int(self.headers.get("Content-Length") or 0)
        except ValueError:
            size = MAX_BODY + 1
        if not 0 <= size <= MAX_BODY:
            self.close_connection = True
            raise Fail("Das ist zu groß.", 413)
        raw = self.rfile.read(size)
        wer, _ = self.person()
        kind = (self.headers.get("Content-Type") or "").split(";")[0]
        if path == "api/bild":
            art = bildart(raw)
            key = secrets.token_hex(10) + "." + art
            with open(os.path.join(DATA, "bilder", key), "wb") as f:
                f.write(raw)
            with LOCK, DB:
                DB.execute("INSERT INTO bild VALUES(?,?)", (key, wer))
            return self.reply({"id": key})
        if kind != "application/json":
            raise Fail("Ungültige Anfrage", 415)
        try:
            b = json.loads(raw)
            assert isinstance(b, dict)
        except (ValueError, AssertionError):
            raise Fail("Ungültige Anfrage")
        if path == "api/doc":
            if b.get("op") == "delete":
                loesche(wer, b.get("art"), b.get("id"))
                if b.get("art") == "training":
                    threading.Thread(target=melden, args=(wer,), daemon=True).start()
            else:
                setze(wer, b.get("art"), b.get("id"), b.get("data"))
            return self.reply({"ok": True})
        if path == "api/puls":
            key = str(b.get("training") or "")
            if not re.fullmatch(r"[\w-]{1,60}", key) or not isinstance(b.get("werte"), list):
                raise Fail("Ungültige Pulsdaten")
            try:
                werte = [(wer, key, int(t), int(p)) for t, p in b["werte"] if 25 <= int(p) <= 250]
            except (TypeError, ValueError):
                raise Fail("Ungültige Pulsdaten")
            with LOCK, DB:
                DB.executemany("INSERT OR REPLACE INTO puls VALUES(?,?,?,?)", werte)
            return self.reply({"ok": len(werte)})
        if path == "api/neu":  # nach geändertem Profil alle Trainings neu berechnen
            for t in docs(wer, "training"):
                if t.get("ende"):
                    abschliessen(wer, t["id"])
            return self.reply({"ok": True})
        if path == "api/fertig":
            return self.reply(abschliessen(wer, b.get("training")))
        raise Fail("Nicht gefunden", 404)


if __name__ == "__main__":
    threading.Thread(target=hintergrund, daemon=True).start()
    print("Trainingsbuch", VERSION, "läuft.")
    ThreadingHTTPServer(("0.0.0.0", 8099), Handler).serve_forever()
