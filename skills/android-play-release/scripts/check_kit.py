"""Check a phone release kit with the skill's file layout. Requires a JDK."""
from pathlib import Path
import struct
import subprocess
import sys
import zipfile


def require(ok, message):
    if not ok:
        raise SystemExit(message)


def png(path, color, size=None):
    with path.open('rb') as file:
        header = file.read(26)
    require(header[:8] == bytes.fromhex('89504e470d0a1a0a'), f'Invalid PNG {path}')
    w, h, depth, mode = struct.unpack('>IIBB', header[16:])
    require((depth, mode) == (8, color), f'Wrong PNG color mode {path}')
    if size:
        require((w, h) == size, f'Wrong dimensions {path}')
    else:
        require(1080 <= min(w, h) and max(w, h) <= min(3840, 2 * min(w, h)), f'Check phone size {path}')


root = Path(sys.argv[1])
icon = root / 'app-icon-512x512.png'
feature = root / 'feature-graphic-1024x500.png'
png(icon, 6, (512, 512))
png(feature, 2, (1024, 500))
require(icon.stat().st_size <= 1024 * 1024, 'Icon exceeds 1 MB')
shots = sorted((root / 'screenshots').glob('*.png'))
require(4 <= len(shots) <= 8, 'Expected 4 to 8 phone shots for this kit')
for shot in shots:
    png(shot, 2)
docs = [root / f for f in ('listing.md', 'privacy-policy.html', 'PLAY_CONSOLE.md')]
require(all(p.stat().st_size for p in docs), 'Empty document')
sections = docs[0].read_text(encoding='utf8').split('## ')
require(len(sections) >= 4, 'Missing listing fields')
values = [sections[0].lstrip('# ')] + [s.partition(chr(10))[2] for s in sections[1:4]]
for value, limit in zip(values, (30, 80, 4000, 500)):
    require(0 < len(value.strip()) <= limit, f'Invalid listing field with limit {limit}')
bundles = list(root.glob('*.aab'))
require(len(bundles) == 1, 'Stage one signed bundle')
bundle = bundles[0]
with zipfile.ZipFile(bundle) as z:
    require('base/manifest/AndroidManifest.xml' in z.namelist() and z.testzip() is None, 'Invalid AAB')
result = subprocess.run(['jarsigner', '-J-Duser.language=en', '-verify', str(bundle)],
                        capture_output=True, text=True, check=True)
require('jar verified.' in result.stdout and 'unsigned entries' not in result.stdout, 'Check signing')
allowed = {p.relative_to(root).as_posix() for p in [icon, feature, bundle, *docs, *shots]}
for archive in root.glob('*.zip'):
    with zipfile.ZipFile(archive) as z:
        names = z.namelist()
        require(len(names) == len(set(names)) and allowed <= set(names) <= allowed | {'PRIVACY_POLICY.md'},
                'Missing, duplicate or unexpected ZIP entries. Inspect before distributing.')
        for name in allowed:
            require(z.read(name) == (root / name).read_bytes(), f'Stale ZIP entry {name}')
print(f'Kit checks passed for {bundle.name} with {len(shots)} screenshots. Review content and signer identity separately.')
