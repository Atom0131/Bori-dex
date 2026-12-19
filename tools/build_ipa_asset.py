"""Build assets/pokemon_ipa.json: official IPA for names where IPA delivery measurably beats the
current respelling in the recognition experiment (ssml_score >= shipped_score + MARGIN).

Usage: python tools/build_ipa_asset.py <bulba_pron.json> <experiment.csv> <out.json> [margin]
Inputs come from parse_bulbapedia_pronunciations.py and the emulator/phone experiment
(PronunciationExperimentTest + the asr script). Re-run after validating on the real voice.
"""
import csv, json, sys

bp = json.load(open(sys.argv[1], encoding='utf-8'))
rows = list(csv.DictReader(open(sys.argv[2], encoding='utf-8')))
out_path = sys.argv[3]
margin = float(sys.argv[4]) if len(sys.argv) > 4 else 0.15
out = {}
for r in rows:
    if float(r['ssml_score']) >= float(r['shipped_score']) + margin and 'ipa' in bp.get(r['name'], {}):
        out[r['name'].replace('-', ' ')] = bp[r['name']]['ipa'].strip('/')
json.dump(out, open(out_path, 'w', encoding='utf-8'), ensure_ascii=False, indent=1, sort_keys=True)
print(len(out), 'names use IPA')
