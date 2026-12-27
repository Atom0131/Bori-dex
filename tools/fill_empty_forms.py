"""Fill the `forms` field for species whose records have it empty, so the
Forms dialog can reach their alternate forms (deoxys-normal -> attack/defense/speed...).
Only empty `forms` lists are filled; existing lists are untouched.
Usage: python tools/fill_empty_forms.py [--write]
"""
import json, os, sys
sys.path.insert(0, os.path.dirname(__file__))
from fetch_form_entries import base_species, DATA

data = json.load(open(DATA, encoding='utf-8'))
by_name = {x['name']: x for x in data}
groups = {}
for rec in data:
    if rec['id'] > 1025:
        b = base_species(rec, by_name)
        if b:
            groups.setdefault(b, []).append(rec['name'])
changed = []
for base, forms in groups.items():
    members = [base] + sorted(forms)
    for n in members:
        rec = by_name[n]
        if not rec.get('forms'):
            rec['forms'] = [m for m in members if m != n]
            changed.append(n)
print(len(changed), 'records filled across', len(groups), 'species groups')
for n in changed:
    print(' ', n, by_name[n]['forms'])
if '--write' in sys.argv:
    with open(DATA, 'w', encoding='utf-8', newline='\n') as f:
        json.dump(data, f, indent=2, ensure_ascii=False)
        f.write('\n')
    print('written')
