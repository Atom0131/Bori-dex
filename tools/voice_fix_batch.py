"""One-off voice fix for 10 names flagged by the 2026-12-27 local-voice audit.

Respellings were picked from the candidate runs in D:/Code/_scratch/cand (en-us-x-iom-local, Whisper score);
ears are still the judge. Edits only the listed keys in pokemon_pronunciations.json and drops the IPA
overrides for vikavolt and latias (the respelling now wins). Line based so file formatting is untouched.
Idempotent: running it twice changes nothing the second time.

Run: python tools/voice_fix_batch.py
"""
import os
import re
import sys

ASSETS = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "assets")
PRON = os.path.join(ASSETS, "pokemon_pronunciations.json")
IPA = os.path.join(ASSETS, "pokemon_ipa.json")

GIRATINA = "Ji rah tee nah"
NEW = {
    "vikavolt": "Vika volt",
    "cetitan": "Seh tai tan",
    "giratina": GIRATINA,
    "giratina-altered": GIRATINA,
    "giratina altered": GIRATINA + " Altered",
    "giratina-origin": "Origin Forme " + GIRATINA,
    "giratina origin": GIRATINA + " Origin",
    "purugly": "Purr ugly",
    "meloetta-pirouette": "Meh low etta Peer oh wet",
    "meloetta pirouette": "Meh low etta Peer oh wet",
    "primeape": "Prime ape",
    "feebas": "Fee bass",
    "latias": "Lah tee us",
    "grafaiai": "Graf eye eye",
    "toxtricity-low-key": "Tocks trissity Low Key",
    "toxtricity low key": "Tocks trissity Low Key",
    # Round 2: picked by MFCC/DTW distance to the TrustYourPilot video clip (gain >= 0.035), then ears.
    "dustox": "Dust ox",
    # Nidoran family: same "Nee doh" start for all; the sex is shown on screen (colours, symbol) but NOT spoken.
    "nidoran-f": "Nee doh ran",
    "nidoran f": "Nee doh ran",
    "nidoran♀": "Nee doh ran",
    "nidoran female": "Nee doh ran",
    "nidoran-m": "Nee doh ran",
    "nidoran m": "Nee doh ran",
    "nidoran♂": "Nee doh ran",
    "nidoran male": "Nee doh ran",
    "nidorina": "Nee doh ree nah",
    "nidoqueen": "Nee doh queen",
    "nidorino": "Nee doh ree no",
    "nidoking": "Nee doh king",
    "torracat": "Torra cat",
    "pichu": "Pee chu",
}
DROP_IPA = {"vikavolt", "latias"}
# New keys, inserted after an existing key. The app turns the female sign into " Female" BEFORE lookup, so the
# spoken text is the phrase "Nidoran Female" and only a multi-word key matches it.
ADD_AFTER = {"nidoran f": ("nidoran female", "Nee doh ran"), "nidoran m": ("nidoran male", "Nee doh ran")}


def rewrite(path, fn):
    text = open(path, encoding="utf-8", newline="").read()
    lines = text.split("\n")
    out, changed = fn(lines)
    open(path, "w", encoding="utf-8", newline="").write("\n".join(out))
    return changed


def fix_pron(lines):
    seen, changed, out = set(), 0, []
    # Insert brand-new keys first so the NEW pass below sets their final values.
    lines = list(lines)
    for after, (key, val) in ADD_AFTER.items():
        if any(re.match(r'^\s*"%s":' % re.escape(key), ln) for ln in lines):
            continue  # already present, keep idempotent
        idx = next(i for i, ln in enumerate(lines) if re.match(r'^\s*"%s":' % re.escape(after), ln))
        indent = re.match(r"^(\s*)", lines[idx]).group(1)
        eol = "\r" if lines[idx].endswith("\r") else ""
        lines.insert(idx + 1, f'{indent}"{key}": "{val}",{eol}')
        changed += 1
    for ln in lines:
        m = re.match(r'^(\s*)"([^"]+)":\s*"([^"]*)"(,?)\s*(\r?)$', ln)
        if m and m.group(2) in NEW:
            key = m.group(2)
            seen.add(key)
            new = f'{m.group(1)}"{key}": "{NEW[key]}"{m.group(4)}{m.group(5)}'
            if new != ln:
                changed += 1
            out.append(new)
        else:
            out.append(ln)
    missing = set(NEW) - seen
    if missing:
        sys.exit(f"keys not found in pronunciations json: {sorted(missing)}")
    return out, changed


def fix_ipa(lines):
    out, changed = [], 0
    for ln in lines:
        m = re.match(r'^\s*"([^"]+)":', ln)
        if m and m.group(1) in DROP_IPA:
            changed += 1
            continue
        out.append(ln)
    # removing a last entry would leave a trailing comma before the closing brace
    for i in range(len(out) - 1, 0, -1):
        if out[i].strip() == "}":
            j = i - 1
            if out[j].rstrip().endswith(","):
                out[j] = out[j].rstrip()[:-1] + (out[j][len(out[j].rstrip()):])
            break
    return out, changed


if __name__ == "__main__":
    print("pronunciations lines changed:", rewrite(PRON, fix_pron))
    print("ipa lines dropped:", rewrite(IPA, fix_ipa))
