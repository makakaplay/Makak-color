from pathlib import Path
import hashlib, shutil, re, json, subprocess
root = Path(__file__).resolve().parents[1]
parts = sorted((root / 'parts').glob('game-*.part'))
assert len(parts) == 15
data = b''.join(p.read_bytes() for p in parts)
assert hashlib.sha256(data).hexdigest() == '483015c1c71f618defab6f8e3ff65a6031db7ca083780867967b833a253a7bad', 'Game integrity check failed'
html = data.decode('utf-8')
for old, new in json.loads((root / 'hotfix.json').read_text(encoding='utf-8')):
    assert html.count(old) == 1, 'Hotfix anchor missing or duplicated: ' + old[:80]
    html = html.replace(old, new, 1)
data = html.encode('utf-8')
# Validate both embedded JSON catalogs and ensure all original artwork IDs survive.
catalogs = re.findall(r'<script type="application/json" id="makak-(?:art|hd)">(.*?)</script>', html, re.S)
assert len(catalogs) == 2
artworks = [art for catalog in catalogs for art in json.loads(catalog)]
assert len(artworks) == 774 and len({art['id'] for art in artworks}) == 774
# Syntax check every inline script using the runner's installed Node.js.
for i, script in enumerate(re.findall(r'<script>(.*?)</script>', html, re.S)):
    subprocess.run(['node', '--check'], input=script, text=True, check=True)
site = root / 'site'
site.mkdir(exist_ok=True)
(site / 'index.html').write_bytes(data.replace(b'</head>', "<link rel=\"manifest\" href=\"./manifest.webmanifest\"><link rel=\"icon\" href=\"./icons/icon-192.png\"><link rel=\"apple-touch-icon\" href=\"./icons/apple-touch-icon.png\"></head>".encode(), 1))
for f in ['manifest.webmanifest', '.nojekyll', 'hotfix.json']:
    shutil.copyfile(root/f, site/f)
shutil.copytree(root/'icons', site/'icons', dirs_exist_ok=True)
(site/'sw.js').write_text(re.sub(r'^const PARTS=.*?;$', 'const PARTS=[];', (root/'sw.js').read_text(), flags=re.M), encoding='utf-8')
(root/'android'/'game.html').write_bytes(data)
print('Verified original game SHA256 and hotfix script syntax; prepared site and Android asset')
