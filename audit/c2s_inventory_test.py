#!/usr/bin/env python3
"""Source inventory gate, not a network, decoder, load or exploit test."""
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / 'src/main/java'
report = (ROOT / 'docs/AUDIT.md').read_text(encoding='utf-8').split('<a id="server-start340"></a>', 1)[1]
expected = {
    'GonzoTechMod:CesiumBlastRequestPayload', 'GonzoTechMod:PlotnickButtonPayload',
    'GonzoTechMod:InventoryLedgerPayload', 'ChalkboardNetwork:SyncRequestPayload',
    'ChalkboardNetwork:BoardPresencePayload', 'ChalkboardNetwork:SaveExprPayload',
    'ChalkboardNetwork:SubmitPayload', 'NotesNetwork:FavoriteNotePayload',
    'NotesNetwork:NotesRequestPayload',
    'PipeFlowNetwork:RequestPayload', 'PipeFlowNetwork:AllFlowRequestPayload',
    'PipeFlowNetwork:ItemFlowRequestPayload', 'PipeFlowNetwork:FilterStorageRequestPayload',
    'PipeFlowNetwork:TungstenAbsorberRequestPayload', 'RadiationViewNetwork:Fence',
}
actual = []
for path in JAVA.rglob('*.java'):
    text = path.read_text(encoding='utf-8')
    # Any registration direction accepting client payloads must be reviewed.
    calls = re.findall(r'\.\s*(playToServer|commonToServer|configurationToServer|playBidirectional|commonBidirectional|configurationBidirectional)\s*\(', text)
    matches = re.findall(r'\.\s*(playToServer|commonToServer|configurationToServer|playBidirectional|commonBidirectional|configurationBidirectional)\s*\(\s*([\w.]+)\.TYPE\b', text)
    assert len(calls) == len(matches), f'{path}: unsupported registration form; review inventory'
    actual.extend(f'{path.stem}:{payload.rsplit(".", 1)[-1]}' for _, payload in matches)
assert len(actual) == len(set(actual)), 'duplicate registrations need manual review'
assert set(actual) == expected, f'C2S inventory changed: added={set(actual)-expected}, removed={expected-set(actual)}'
for item in expected:
    assert f'`{item}`' in report, f'missing inventory row: {item}'
mod = (JAVA / 'com/gonzotech/GonzoTechMod.java').read_text(encoding='utf-8')
view = (JAVA / 'com/gonzotech/radiation/engine/RadiationViewNetwork.java').read_text(encoding='utf-8')
plot = (JAVA / 'com/gonzotech/machines/menu/PlotnickButtonPayload.java').read_text(encoding='utf-8')
assert re.search(r'executesOn\(net\.neoforged\.neoforge\.network\.registration\.HandlerThread\.NETWORK\)\s*\.playToServer\(\s*com\.gonzotech\.machines\.menu\.PlotnickButtonPayload\.TYPE', mod)
assert re.search(r'executesOn\(net\.neoforged\.neoforge\.network\.registration\.HandlerThread\.NETWORK\)\s*\.playToServer\(\s*Fence\.TYPE,\s*Fence\.CODEC,\s*\(v, c\) -> com\.gonzotech\.core\.network\.PayloadFloodGuard\.enqueue', view)
assert 'PayloadFloodGuard.enqueue(context' in plot
print('C2S inventory: 15 registrations, documented; existing NETWORK/pre-enqueue routes retained (source-only) PASS')

# Every current route must enter at NETWORK, before NeoForge's implicit enqueue.
for path in JAVA.rglob('*.java'):
    source = path.read_text(encoding='utf-8')
    for hit in re.finditer(r'\.playToServer\s*\(', source):
        prefix = source[max(0,hit.start()-130):hit.start()]
        assert 'HandlerThread.NETWORK)' in prefix, path
assert sum(p.read_text(encoding='utf-8').count('PayloadQueueGuard.enqueue(context,') for p in JAVA.rglob('*.java')) == 13
