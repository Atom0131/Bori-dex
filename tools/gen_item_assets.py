"""Regenerate KNOWN_ITEM_ASSETS in PokemonGameGuideRepository.kt from app/src/main/assets/items/*.png.
Run after adding or removing item sprites:  python tools/gen_item_assets.py
(PokemonItemAssetsTest fails if the Kotlin set and the folder drift apart.)"""
import os, re
root = os.path.join(os.path.dirname(__file__), '..', 'app', 'src', 'main')
names = sorted(f for f in os.listdir(os.path.join(root, 'assets', 'items')) if f.endswith('.png'))
kt = os.path.join(root, 'java', 'com', 'example', 'pokedex', 'data', 'PokemonGameGuideRepository.kt')
src = open(kt, encoding='utf-8', newline='').read()
nl = '\r\n' if '\r\n' in src else '\n'
rows = []
for i in range(0, len(names), 6):
    rows.append('        ' + ', '.join('"%s"' % n for n in names[i:i + 6]))
block = 'val KNOWN_ITEM_ASSETS: Set<String> = setOf(' + nl + (',' + nl).join(rows) + nl + '    )'
new, n = re.subn(r'val KNOWN_ITEM_ASSETS: Set<String> = setOf\(.*?\n    \)', lambda m: block, src, count=1, flags=re.S)
assert n == 1
open(kt, 'w', encoding='utf-8', newline='').write(new)
print(len(names), 'item assets written')
