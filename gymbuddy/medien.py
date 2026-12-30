"""Lädt beim Bauen der App die Übungsbilder aus dem Originalprojekt. Medien: © Gym visual, https://gymvisual.com/"""
import os, re, sys, tarfile, tempfile, urllib.request

STAND = "7455efae41b330c265e7cd4b78dfa848e7ce5ebd"
ziel = sys.argv[1]
with tempfile.TemporaryFile() as f:
    with urllib.request.urlopen(f"https://codeload.github.com/hasaneyldrm/exercises-dataset/tar.gz/{STAND}", timeout=120) as r:
        while teil := r.read(1 << 20):
            f.write(teil)
    f.seek(0)
    with tarfile.open(fileobj=f, mode="r:gz") as t:
        for m in t:
            name = m.name.split("/", 1)[-1]
            if m.isfile() and re.fullmatch(r"images/[\w-]+\.jpg|videos/[\w-]+\.gif|NOTICE\.md", name):
                pfad = os.path.join(ziel, name)
                os.makedirs(os.path.dirname(pfad), exist_ok=True)
                with open(pfad, "wb") as aus:
                    aus.write(t.extractfile(m).read())
n = [len(os.listdir(os.path.join(ziel, d))) for d in ("images", "videos")]
print("Bilder und Animationen:", n)
sys.exit(n != [1324, 1324])
