"""Phase 1 (round 2): fetch per-form Pokedex entries from Bulbapedia wikitext.

Stage A (this file, `fetch`): cache the raw wikitext of every base species that has form records.
Stage B (`apply`, see apply_form_entries.py): parse the cache and rewrite pokemon_data.json.

Why: tools/fetch_entries.py copied the BASE species' PokeAPI text onto every form, so
e.g. Hisuian Typhlosion showed the base entry. Bulbapedia marks form-specific entries with
{{Dex/Form|Alolan Form}} lines inside each generation block.

Usage:  python tools/fetch_form_entries.py <cache_dir>
Polite: one request per 0.7s, generic user agent, cached so reruns are free.
"""
import json, os, sys, time, urllib.parse, urllib.request

DATA = os.path.join(os.path.dirname(__file__), '..', 'app', 'src', 'main', 'assets', 'pokemon_data.json')
UA = 'BoriDexDataBuilder/1.0'


def get(url):
    req = urllib.request.Request(url, headers={'User-Agent': UA})
    with urllib.request.urlopen(req, timeout=60) as r:
        return r.read().decode('utf-8')


def base_species(rec, by_name):
    forms = rec.get('forms') or []
    if forms and forms[0] in by_name and by_name[forms[0]]['id'] <= 1025:
        return forms[0]
    parts = rec['name'].split('-')
    # longest prefix that is a real base species (handles mr-mime-galar, kommo-o-totem, ...)
    for i in range(len(parts), 0, -1):
        cand = '-'.join(parts[:i])
        if cand in by_name and by_name[cand]['id'] <= 1025 and cand != rec['name']:
            return cand
    # base record carries a form suffix itself (deoxys-normal, zygarde-50, meowstic-male, ...)
    first = parts[0]
    for n, r in by_name.items():
        if r['id'] <= 1025 and (n == first or n.startswith(first + '-')) and n != rec['name']:
            return n
    return None


def main(cache):
    os.makedirs(cache, exist_ok=True)
    data = json.load(open(DATA, encoding='utf-8'))
    by_name = {x['name']: x for x in data}
    bases = {}
    for rec in data:
        if rec['id'] > 1025:
            b = base_species(rec, by_name)
            if b is None:
                print('NO BASE', rec['name'])
                continue
            bases.setdefault(b, []).append(rec['name'])
    json.dump(bases, open(os.path.join(cache, 'bases.json'), 'w'), indent=1)
    print(len(bases), 'base species with forms')
    for b in sorted(bases):
        out = os.path.join(cache, b + '.wiki')
        if os.path.exists(out) and os.path.getsize(out) > 2000:
            continue
        # display name from PokeAPI (handles Mr. Mime, Farfetch'd, Flabebe...)
        name = None
        parts = b.split('-')
        for i in range(len(parts), 0, -1):  # meowstic-male -> meowstic, zygarde-50 -> zygarde
            try:
                meta = json.loads(get('https://pokeapi.co/api/v2/pokemon-species/' + '-'.join(parts[:i])))
                name = next(n['name'] for n in meta['names'] if n['language']['name'] == 'en')
                break
            except Exception:
                continue
        if name is None:
            print('SPECIES LOOKUP FAILED', b)
            continue
        title = urllib.parse.quote(name.replace(' ', '_') + '_(Pokémon)')
        try:
            txt = get('https://bulbapedia.bulbagarden.net/w/index.php?title=%s&action=raw' % title)
        except Exception as e:
            print('WIKI FAILED', b, name, e)
            continue
        if txt.lower().startswith('#redirect'):  # e.g. Farfetchd -> Farfetch'd
            tgt = txt[txt.index('[[') + 2:txt.index(']]')]
            txt = get('https://bulbapedia.bulbagarden.net/w/index.php?title=%s&action=raw' % urllib.parse.quote(tgt.replace(' ', '_')))
        open(out, 'w', encoding='utf-8').write(txt)
        print('fetched', b, '->', name, len(txt))
        time.sleep(0.7)


if __name__ == '__main__':
    main(sys.argv[1])
