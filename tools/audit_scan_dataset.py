"""Phase 3 audit: per-class image counts for the scanner training set, split by source folder.

Usage: python tools/audit_scan_dataset.py <Pokemon_ref_imgs_videos dir> <out.csv>
Writes one row per class (labels.txt order) with a column per varaiants* source, the total, and a
FLAG column (LOW total, NO_REAL_PHOTOS, SINGLE_SOURCE) so the weakest classes can be fed first.
"""
import csv, os, sys

root, out = sys.argv[1], sys.argv[2]
labels = [l.strip() for l in open(os.path.join(os.path.dirname(__file__), '..', 'app', 'src', 'main', 'assets', 'labels.txt'), encoding='utf-8') if l.strip()]
sources = sorted(d for d in os.listdir(root) if d.startswith('varaiants') and os.path.isdir(os.path.join(root, d)))
counts = {l: {} for l in labels}
for s in sources:
    for cls in os.listdir(os.path.join(root, s)):
        p = os.path.join(root, s, cls)
        if os.path.isdir(p):
            counts.setdefault(cls, {})[s] = sum(1 for _ in os.scandir(p))
real = [s for s in sources if 'real' in s or 'phone' in s]
with open(out, 'w', newline='', encoding='utf-8') as f:
    w = csv.writer(f)
    w.writerow(['class'] + sources + ['total', 'sources_used', 'FLAG'])
    rows = []
    for cls, c in counts.items():
        total = sum(c.values())
        flags = []
        if total < 600: flags.append('LOW')
        if len(c) <= 3: flags.append('SINGLE_SOURCE')
        if not any(c.get(s) for s in real): flags.append('NO_REAL_PHOTOS')
        rows.append([cls] + [c.get(s, 0) for s in sources] + [total, len(c), ' '.join(flags)])
    for r in sorted(rows, key=lambda r: r[len(sources) + 1]):
        w.writerow(r)
print('sources:', sources)
print('classes:', len(counts), 'LOW:', sum('LOW' in r[-1] for r in rows), 'NO_REAL:', sum('NO_REAL' in r[-1] for r in rows))
