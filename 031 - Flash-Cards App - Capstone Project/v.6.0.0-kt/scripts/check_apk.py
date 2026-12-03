"""Checks the dictionary packs inside the staging APK. Run: python3 -I scripts/check_apk.py"""
import pathlib, zipfile

apk = pathlib.Path(__file__).resolve().parent.parent / "app/build/outputs/apk/staging/app-staging.apk"
z = zipfile.ZipFile(apk)
for d in ("De_Ru", "Oxford_en", "ANC_en"):
    pos = z.read(f"assets/dict/{d}.pos").decode().split("\n")
    packs = [x for x in z.infolist() if x.filename.startswith(f"assets/dict/{d}/")]
    lines = [l.split("\t") for x in packs for l in z.read(x).decode().split("\n")]
    assert all(len(l) == 4 and int(l[1]) < len(pos) and int(l[3]) < len(pos) for l in lines), f"{d}: bad line"
    slurs = {"chink", "fag", "faggot", "kike", "nigga", "niggaz", "nigger", "niggers", "retard"}
    bad = [l[0] for l in lines if l[0].rstrip("*").lower() in slurs or l[2].lower() in {"ниггер", "ниггеры", "пидор", "педик"}]
    assert not bad, f"{d}: slurs still packaged: {bad}"
    raw = sum(x.file_size for x in packs) + z.getinfo(f"assets/dict/{d}.pos").file_size
    print(f"{d}: {len(packs)} packs, {len(lines)} cards, {len(pos)} parts of speech, {raw / 1048576:.2f} MB raw,"
          f" biggest pack {max(x.file_size for x in packs) // 1024} KB; first: {lines[0][0]} ({pos[int(lines[0][1])]} / {pos[int(lines[0][3])]})")
print(f"APK {apk.stat().st_size / 1048576:.2f} MB")
