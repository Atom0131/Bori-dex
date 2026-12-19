"""Phase 1 (round 2), stage B: rewrite form records in pokemon_data.json with their own Pokedex entries.

Reads the Bulbapedia wikitext cache made by fetch_form_entries.py.
Rules:
  * A form record that matches a {{Dex/Form|<label>}} block gets ONLY that block's entries
    (never the base species' text) and its flavorText becomes the newest of them.
  * A form with no matching block is left untouched and listed in the report as "inherits base"
    (cosmetic forms such as Totem, caps, Minior colours behave this way in the games).
Usage: python tools/apply_form_entries.py <cache_dir> [--write]
"""
import json, os, re, sys, collections

DATA = os.path.join(os.path.dirname(__file__), '..', 'app', 'src', 'main', 'assets', 'pokemon_data.json')

# wiki game name -> key used by the app (same style as the existing keys)
KEY = {
    'Red': 'Red', 'Blue': 'Blue', 'Yellow': 'Yellow', 'Gold': 'Gold', 'Silver': 'Silver', 'Crystal': 'Crystal',
    'Ruby': 'Ruby', 'Sapphire': 'Sapphire', 'Emerald': 'Emerald', 'FireRed': 'Firered', 'LeafGreen': 'Leafgreen',
    'Diamond': 'Diamond', 'Pearl': 'Pearl', 'Platinum': 'Platinum', 'HeartGold': 'Heartgold', 'SoulSilver': 'Soulsilver',
    'Black': 'Black', 'White': 'White', 'Black 2': 'Black 2', 'White 2': 'White 2',
    'X': 'X', 'Y': 'Y', 'Omega Ruby': 'Omega Ruby', 'Alpha Sapphire': 'Alpha Sapphire',
    'Sun': 'Sun', 'Moon': 'Moon', 'Ultra Sun': 'Ultra Sun', 'Ultra Moon': 'Ultra Moon',
    "Let's Go Pikachu": 'Lets Go Pikachu', "Let's Go Eevee": 'Lets Go Eevee',
    'Sword': 'Sword', 'Shield': 'Shield', 'Brilliant Diamond': 'Brilliant Diamond', 'Shining Pearl': 'Shining Pearl',
    'Legends: Arceus': 'Legends Arceus', 'Scarlet': 'Scarlet', 'Violet': 'Violet', 'Legends: Z-A': 'Legends: Z-A',
}


def clean(t):
    t = t.strip()
    t = re.sub(r'<small>.*?</small>', '', t, flags=re.S)           # "(Pokemon Red inserted)" notes
    for _ in range(3):
        t = re.sub(r'\{\{tt\|([^{}|]*)\|[^{}]*\}\}', r'\1', t)    # tooltips -> visible text
    t = re.sub(r'\{\{(?:ScPkmn|Scpkmn|pkmn)\}\}', 'Pokemon', t)
    t = re.sub(r'\{\{(?:p|m|a|t)\|([^{}|]*)(?:\|[^{}]*)?\}\}', r'\1', t)
    t = re.sub(r'<sc>(.*?)</sc>', r'\1', t)
    t = re.sub(r'<br\s*/?>', ' ', t)
    t = re.sub(r'\[\[(?:[^\]|]*\|)?([^\]]*)\]\]', r'\1', t)
    t = t.replace("''", '').replace('&nbsp;', ' ').replace('é', 'e')
    t = re.sub(r'<[^>]+>', '', t)
    t = re.sub(r'\s+', ' ', t).strip()
    return t


def parse(text):
    """-> list of (form_label or None, key, entry_text) in page order (oldest games first)."""
    out, label = [], None
    for line in text.splitlines():
        line = line.strip()
        if line.startswith('{{Dex/Gen/'):
            label = None
        elif line.startswith('{{Dex/Form|'):
            label = line[len('{{Dex/Form|'):].rstrip('}').strip()
        elif line.startswith('{{Dex/Entry') and 'entry=' in line:
            head, entry = line.split('entry=', 1)
            entry = entry.rstrip()
            if entry.endswith('}}'):
                entry = entry[:-2]
            games = re.findall(r'\|v\d*=([^|}]+)', head)
            entry = clean(entry)
            for g in games:
                g = g.strip()
                if g in KEY and entry:
                    out.append((label, KEY[g], entry))
    return out


def toks(slug):
    return set(slug.split('-'))


def norm(s):
    return re.sub(r'[^a-z0-9 ]', '', s.lower().replace('%', ''))


def wanted_label(extra, display, full=frozenset()):
    """Return a predicate on a wiki form label for the extra name tokens of an app form record."""
    d = norm(display)
    if 'alola' in extra: return lambda l: l == 'Alolan Form'
    if 'galar' in extra and 'zen' in extra: return lambda l: l == 'Galarian Form/Zen Mode'
    if 'galar' in extra: return lambda l: l == 'Galarian Form'
    if 'hisui' in extra: return lambda l: l == 'Hisuian Form'
    if 'paldea' in extra:
        br = [t for t in ('combat', 'blaze', 'aqua') if t in extra]
        if br: return lambda l: l.startswith('Paldean Form (') and br[0] in l.lower()
        return lambda l: l == 'Paldean Form'
    if 'mega' in extra:
        suf = [t for t in ('x', 'y', 'z') if t in extra]
        wants = {'mega ' + x + (' ' + suf[0] if suf else '') for x in (d, d.split()[0])}
        fx = set(full) - {'mega', 'x', 'y', 'z'} - set(d.split())
        return lambda l: norm(l) in wants or any(norm(l).startswith(w + ' ') and (fx & set(norm(l).split())) for w in wants)
    if 'gmax' in extra:
        style = [t for t in ('single', 'rapid') if t in full]
        if style: return lambda l: style[0] in l.lower() and 'gigantamax' in l.lower()
        return lambda l: l == 'Gigantamax' or l.startswith('Gigantamax ')
    if 'primal' in extra: return lambda l: l == 'Primal Reversion'
    junk = {'forme', 'form', 'rotom', 'cap', 'flower', 'mode', 'style', 'plumage', 'breed', 'cloak'}
    want = {t for t in extra if t not in junk}
    if not want: return lambda l: False
    def pred(l):
        lt = set(norm(l).split()) - junk
        return want <= lt and len(lt) <= len(want) + 1
    return pred


def main(cache, write):
    data = json.load(open(DATA, encoding='utf-8'))
    by = {x['name']: x for x in data}
    bases = json.load(open(os.path.join(cache, 'bases.json')))
    rec2base = {f: b for b, fs in bases.items() for f in fs}
    # forms whose base lookup failed (zygarde-mega etc.): attach to any base record sharing the first token
    for r in data:
        if r['id'] > 1025 and r['name'] not in rec2base:
            first = r['name'].split('-')[0]
            cands = [b for b in bases if b.split('-')[0] == first]
            if cands: rec2base[r['name']] = cands[0]
    disp = {}
    report = collections.defaultdict(list)
    cache_parsed = {}
    changed = 0
    for r in data:
        if r['id'] <= 1025:
            continue
        b = rec2base.get(r['name'])
        if not b:
            report['no base'].append(r['name']); continue
        path = os.path.join(cache, b + '.wiki')
        if not os.path.exists(path):
            report['no wiki page'].append(r['name']); continue
        if b not in cache_parsed:
            txt = open(path, encoding='utf-8').read()
            cache_parsed[b] = parse(txt)
        entries = cache_parsed[b]
        display = b.replace('-', ' ')
        extra = toks(r['name']) - toks(b)
        if not extra:
            extra = toks(r['name']) - {b.split('-')[0]}
        pred = wanted_label(extra, display, toks(r['name']))
        mine = [(k, t) for (lab, k, t) in entries if lab and pred(lab)]
        if not mine:
            report['inherits base'].append(r['name']); continue
        new = {}
        for k, t in mine:
            new[k] = t
        old_flavor = r['flavorText']
        r['pokedexEntries'] = new
        r['flavorText'] = mine[-1][1]
        changed += 1
        report['rewritten'].append('%s [%s] %s' % (r['name'], mine[-1][0], 'DIFF' if old_flavor != r['flavorText'] else 'same'))
    for k, v in report.items():
        print('==', k, len(v))
        for x in v: print('  ', x)
    print('rewritten records:', changed)
    if write:
        with open(DATA, 'w', encoding='utf-8') as f:
            json.dump(data, f, indent=2, ensure_ascii=False)
        print('WROTE', DATA)


if __name__ == '__main__':
    main(sys.argv[1], '--write' in sys.argv)
