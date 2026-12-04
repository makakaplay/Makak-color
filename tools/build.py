from pathlib import Path
import hashlib, shutil, re
root = Path(__file__).resolve().parents[1]
parts = sorted((root / 'parts').glob('game-*.part'))
assert len(parts) == 15
data = b''.join(p.read_bytes() for p in parts)
assert hashlib.sha256(data).hexdigest() == '483015c1c71f618defab6f8e3ff65a6031db7ca083780867967b833a253a7bad', 'Game integrity check failed'
site = root / 'site'
site.mkdir(exist_ok=True)
(site / 'index.html').write_bytes(data.replace(b'</head>', "<link rel=\"manifest\" href=\"./manifest.webmanifest\"><link rel=\"icon\" href=\"./icons/icon-192.png\"><link rel=\"apple-touch-icon\" href=\"./icons/apple-touch-icon.png\"></head>".encode(), 1))
for f in ['manifest.webmanifest', '.nojekyll']:
    shutil.copyfile(root/f, site/f)
shutil.copytree(root/'icons', site/'icons', dirs_exist_ok=True)
(site/'sw.js').write_text(re.sub(r'^const PARTS=.*?;$', 'const PARTS=[];', (root/'sw.js').read_text(), flags=re.M), encoding='utf-8')
(root/'android'/'game.html').write_bytes(data)
print('Verified original game SHA256; prepared site and Android asset')
