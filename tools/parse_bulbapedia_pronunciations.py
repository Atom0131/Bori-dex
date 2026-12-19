"""Parse ../bulbapedia_pronunciations.json (raw wiki dump of the official respelling table) into
{species_slug: {"respelling": "BUL-buh-sore", "ipa": "/ˈbʌlbəsɔər/"}}.  First listed respelling wins.

Usage: python tools/parse_bulbapedia_pronunciations.py <dump.json> <out.json>
"""
import json, re, sys


def slug(name):
    s = name.lower().replace('♀', '-f').replace('♂', '-m').replace("'", '').replace('.', '').replace(':', '')
    s = s.replace('é', 'e')
    return re.sub(r'[^a-z0-9]+', '-', s).strip('-')


def main(src, dst):
    d = json.load(open(src, encoding='utf-8'))
    page = next(iter(d['query']['pages'].values()))
    text = page['revisions'][0]['slots']['main']['*']
    out = {}
    cur = None
    for line in text.splitlines():
        m = re.search(r'\{\{p\|([^}|]+)\}\}', line)
        if m and line.startswith('|'):
            cur = slug(m.group(1))
            continue
        if cur and line.startswith('|') and not line.startswith('|-') and 'rowspan' not in line:
            body = re.sub(r'<ref[^>]*/>|<ref.*?</ref>', '', line[1:]).strip()
            if body.startswith('/') and cur in out and 'ipa' not in out[cur]:
                out[cur]['ipa'] = body
            elif cur not in out and re.search(r'[A-Za-z]', body) and not body.startswith('{{') and not body.startswith('/'):
                out[cur] = {'respelling': body}
    json.dump(out, open(dst, 'w', encoding='utf-8'), ensure_ascii=False, indent=1)
    print(len(out), 'species with official respellings;', sum('ipa' in v for v in out.values()), 'with IPA')


if __name__ == '__main__':
    main(sys.argv[1], sys.argv[2])
