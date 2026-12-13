#!/usr/bin/env python3
"""Audit physical documents, offline/runtime separation and stable region/document IDs."""
from pathlib import Path
import re, json
root=Path(__file__).resolve().parents[2]
java=root/'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon'
assets=root/'core/src/main/assets'
read=lambda p:p.read_text(encoding='utf-8')
manifest=re.findall(r'\{"([A-Z_]+)", "([a-z0-9_]+)"\}',read(java/'journal/AncientDocuments.java'))
assert len(manifest)==len(set(manifest))==21
book_pages=[p for d,p in manifest if d.startswith('LANG_')]
assert len(book_pages)==15
for file in ['AncientLexicon.java','AncientLanguageLibrary.java','WndLanguageLab.java']:
    assert not list(java.rglob(file)),file
assert not (assets/'apd/language').exists()
assert (root/'tools/languages/data/concepts.tsv').exists()
assert (root/'tools/languages/java/AncientLexicon.java').exists()
assert 'WndLanguageLab' not in read(java/'scenes/TitleScene.java')
assert set(p.stem for p in (assets/'apd/ancient_documents').glob('*.txt'))==set(book_pages)
# All original native text retained (only whitespace between paragraph chunks may change).
for book in ['primer','grammar','phonetics','dictionary','cherry_orchard','sail']:
    src=read(root/f'tools/languages/data/{book}.txt')
    pages=sorted((assets/'apd/ancient_documents').glob(book+'_*.txt'))
    assert ' '.join(src.split())==' '.join(' '.join(read(p).split()) for p in pages),book
    for p in pages:
        assert set(read(p)) <= set('swT𐍐F𐍕𐡀𐡟𐤈𐤇ᛃᛒᛟςϘΩUuũ𐍥𐡐𐡔᛫᛬᛭ \n'),p
ids=re.findall(r'register\("([a-z_]+)"',read(java/'content/RegionIntroAPI.java'))
assert len(ids)==len(set(ids))==25
floors=[d for d in range(11,40) if d%5]
slots=[i*24//len(manifest) for i in range(len(manifest))]
assert len(floors)==24 and len(set(slots))==len(manifest) and max(slots)<24
assert {floors[s]//5 for s in slots}=={2,3,4,5,6,7}
for locale in ('','_ru'):
    journal=read(assets/f'messages/journal/journal{locale}.properties')
    scenes=read(assets/f'messages/scenes/scenes{locale}.properties')
    for id in ids:
        assert f'journal.document.intros.fork_{id}.title=' in journal,id
        assert f'scenes.regionintroapi.{id}=' in scenes,id
    for d,p in manifest:
        assert f'journal.document.{d.lower()}.{p}.title=' in journal,p
        if d=='ANCIENT_MARGINALIA':assert f'journal.document.{d.lower()}.{p}.body=' in journal,p
records=json.loads(read(assets/'apd/prophecy_records.json'))
assert len(records)==68
assert len({100+(i*37+19)%101 for i in range(68)})==68
# Regression: saved journal categories use names, old counters are not reset during move.
for typ, counter in [('Catalog','useCount'),('Bestiary','encounterCount')]:
    s=read(java/f'journal/{typ}.java')
    assert f'int '+('uses' if typ=='Catalog' else 'count')+f'=old.{counter}.remove(c)' in s
    assert 'ForkJournal.ensure' in s
assert 'NORMAL_ONLY,HARD_ONLY' in read(java/'journal/Bestiary.java')
print(f'Document audit: {len(manifest)} pages, {len(ids)} regional introductions, {len(records)} legacy records; all checks passed.')
