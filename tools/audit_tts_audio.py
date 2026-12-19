"""Transcribe the WAVs made by PronunciationSynthAuditTest and rank names that do not sound like the name.

Usage: python tools/audit_tts_audio.py <audit_dir> <out_csv> [--compare <other_audit_dir>]
Needs: pip install faster-whisper   (model base.en is downloaded on first run)

Whisper is only a triage tool: rare invented names can be mis-heard even when spoken correctly, so the
CSV is sorted worst-first for human review rather than treated as pass/fail. With --compare the
transcripts of two voices (e.g. iom-network vs iom-local) are diffed; names whose transcript differs are
the ones that can flip-flop when the engine switches voice.
"""
import csv, difflib, os, re, sys
from faster_whisper import WhisperModel


def norm(s):
    return re.sub(r'[^a-z0-9]', '', s.lower())


def transcribe(dirpath, model):
    rows = {}
    for line in open(os.path.join(dirpath, 'manifest.tsv'), encoding='utf-8'):
        idx, name, display, spoken, size = line.rstrip('\n').split('\t')
        wav = os.path.join(dirpath, idx + '.wav')
        if int(size) < 2000 or not os.path.exists(wav):
            rows[idx] = (name, display, spoken, '')
            continue
        if int(idx) % 100 == 0:
            print(dirpath, idx, flush=True)
        segs, _ = model.transcribe(wav, language='en', beam_size=1, without_timestamps=True, condition_on_previous_text=False)
        rows[idx] = (name, display, spoken, ' '.join(s.text.strip() for s in segs))
    return rows


def main():
    audit, out = sys.argv[1], sys.argv[2]
    other = sys.argv[sys.argv.index('--compare') + 1] if '--compare' in sys.argv else None
    model = WhisperModel('base.en', device='cpu', compute_type='int8')
    a = transcribe(audit, model)
    b = transcribe(other, model) if other else {}
    with open(out, 'w', newline='', encoding='utf-8') as f:
        w = csv.writer(f)
        w.writerow(['idx', 'name', 'display', 'spoken_text', 'heard', 'score', 'heard_other', 'voices_agree'])
        res = []
        for idx, (name, display, spoken, heard) in a.items():
            score = difflib.SequenceMatcher(None, norm(display), norm(heard)).ratio()
            ho = b.get(idx, ('', '', '', ''))[3]
            agree = '' if not other else ('yes' if norm(heard) == norm(ho) else 'NO')
            res.append((score, idx, name, display, spoken, heard, ho, agree))
        for r in sorted(res):
            w.writerow([r[1], r[2], r[3], r[4], r[5], '%.2f' % r[0], r[6], r[7]])
    print('wrote', out)


if __name__ == '__main__':
    main()
