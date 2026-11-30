"""NOTES344: real recipe shapes, RU/EN keys and the new source/resource contract.

Model truth tables run in notes_model_test; registry and layout checks run natively.
This is not a visual review of rendered pages.
"""
from pathlib import Path
import json
import re

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / 'src/main/java/com/gonzotech'
src = (JAVA / 'chalkboard/notes/ScholarNotesExpansion.java').read_text(encoding='utf-8')
ids = [int(x) for x in re.findall(r'new ScholarPage\((\d+),', src)]
assert sorted(ids) == list(range(52, 106)), ids
langs = []
for language in ('ru_ru', 'en_us'):
    def unique(pairs):
        result = {}
        for k, v in pairs:
            assert k not in result, ('duplicate translation', k)
            result[k] = v
        return result
    data = json.loads((ROOT / f'src/main/resources/assets/gonzotech/lang/{language}.json').read_text(encoding='utf-8'), object_pairs_hook=unique)
    langs.append(data)
    for number in ids:
        for suffix in ('title', 'body'):
            key = f'gui.gonzotech.notes.n{number}.{suffix}'
            assert data[key].strip() and '\ufffd' not in data[key], key
    for key in re.findall(r'"(gui\.gonzotech\.notes\.[^"]+)"', src):
        assert key in data, key

def strings(s):
    return [json.loads(v) for v in re.findall(r'"(?:[^"\\]|\\.)*"', s)]

def grid(pattern, key):
    result = [''] * 9
    for y, row in enumerate(pattern):
        for x, symbol in enumerate(row):
            if symbol != ' ':
                result[y*3+x] = key[symbol]
    return result

# Expected crafting shapes read from actual runtime recipes, not the notes generator.
recipes = []
for path in (ROOT / 'src/main/resources/data/gonzotech/recipe').glob('*.json'):
    d = json.loads(path.read_text(encoding='utf-8'))
    if d['type'] not in ('minecraft:crafting_shaped', 'minecraft:crafting_shapeless'):
        continue
    result = d['result']['id']
    if d['result'].get('count', 1) != 1:
        result += ':' + str(d['result']['count'])
    if d['type'] == 'minecraft:crafting_shaped':
        shape = grid(d['pattern'], d['key'])
    else:
        shape = d['ingredients'] + [''] * (9-len(d['ingredients']))
    recipes.append((shape, result, path.name))

stats = (JAVA / 'core/item/AlloyEquipmentStats.java').read_text(encoding='utf-8')
for kind in ('HELMET', 'CHESTPLATE', 'LEGGINGS', 'BOOTS'):
    pattern = strings(re.search(kind+r'\(new String\[\] \{([^}]+)\}', stats)[1])
    recipes.append((grid(pattern, {'A': 'gonzotech:custom_alloy'}), 'gonzotech:alloy_'+kind.lower(), kind))
for name, result, mapping in (
    ('AlloyGreatswordRecipe', 'alloy_greatsword', {'I':'gonzotech:custom_alloy','B':'gonzotech:titanium_block','R':'gonzotech:rebar'}),
    ('HeatExchangerCellRecipe', 'heat_exchanger_cell', {'A':'gonzotech:custom_alloy'}),
):
    recipe = (JAVA / f'core/recipe/{name}.java').read_text(encoding='utf-8')
    pattern = strings(re.search(r'PATTERN = \{([^}]+)\}', recipe)[1])
    recipes.append((grid(pattern, mapping), 'gonzotech:'+result, name))

# Only actual crafting windows. Filler diagrams have an explicit third caption argument.
frames = re.findall(r'(?:craftingRight|new NoteIllustration\.Craft)\(List\.of\(([^)]*)\),\s*("[^"]+")\)', src)
assert len(frames) >= 30, len(frames)
for body, result in frames:
    shown, output = strings(body), json.loads(result)
    assert len(shown) == 9
    assert any(shown == shape and output == expected for shape, expected, _ in recipes), (shown, output)

screen = (JAVA / 'chalkboard/client/ScholarNotesScreen.java').read_text(encoding='utf-8')
block = screen.split('case CRAFTING_RIGHT -> {', 1)[1].split('case CRAFTING_FULL', 1)[0]
assert 'pickCraft(il.leftSequence(), il.leftGrid(), il.leftResult(), cycle)' in block
events = (JAVA / 'core/event/NotesKnowledgeEvents.java').read_text(encoding='utf-8')
assert 'event.getOriginalStack().getCount() > event.getCurrentStack().getCount()' in events
assert 'containsAll(NotesObservedItems.FLAGS)' in events
assert 'stack.set(' not in events and 'setItem(' not in events
print(f'NOTES344 resources PASS: {len(ids)} new pages, {len(frames)} real crafting frames, RU/EN, observation contracts')
