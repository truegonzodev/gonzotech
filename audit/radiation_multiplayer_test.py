#!/usr/bin/env python3
"""Multiplayer radiation accounting contract, production statements on doubles.

Executes the unchanged per-player inventory/shed/cleanse transfer statements,
production constants and transferTowardChunk, inside a tiny world model. Players
and server tick scheduling are simulated. This is NOT NeoForge, network, real
Minecraft, dose/contour computation, TPS, persistence or a concurrency test.
The existing per-player and soft-ceiling formulas are deliberately preserved.
"""
from pathlib import Path
import os
import re
import shutil
import subprocess
import sys
import tempfile
from _radiation_contracts import read, method
from radiation_engine_test import declaration

system = read('radiation/RadiationSystem.java')
player = method(system, 'public static void onPlayerTick(')
start = player.index('double contam = data.contaminationOf(chunkKey);')
end_marker = method(player, 'if (inventoryTransfer > 0.0)')
end = player.index(end_marker, start) + len(end_marker)
inventory = player[start:end]
shed = method(player, 'if (shedPermille > 0)')
cleanse = method(player, 'if (cleansed > 0)')
transfer = method(system, 'private static double transferTowardChunk(')
constants = '\n'.join(declaration(system, n) for n in (
    'NZT_PER_PERMILLE', 'INVENTORY_TO_CHUNK_RATE', 'INVENTORY_TRANSFER_EFFICIENCY',
    'SHED_TO_CHUNK', 'SHED_CEILING'))
# Static evidence only: the active path is server-owned and per-player; the client
# ledger is a diagnostics assertion, not a radiation input. This doesn't prove
# event-bus delivery, multiplayer threading or security against all packets.
assert 'instanceof ServerPlayer player' in player
assert 'player.tickCount % PLAYER_PERIOD_TICKS' in player
assert 'playerSlots(player)' in player
assert 'player.getUUID()' in player
assert 'double chunkNzt = data.value(level, chunkKey);' in player
assert 'double rawDose = totalNzt + chunkNzt * CHUNK_DOSE_WEIGHT + containmentDose;' in player
assert 'LEDGER_CLIENT.get(player.getUUID())' in player
assert 'LEDGER_CLIENT' not in inventory + shed + cleanse
assert 'player.getInventory().items' in method(system, 'public static List<ItemStack> playerSlots(')
assert 'getEnderChestInventory' not in method(system, 'public static List<ItemStack> playerSlots(')
view = read('radiation/engine/RadiationViewNetwork.java')
assert 'HandlerThread.NETWORK' in view and 'PayloadFloodGuard.enqueue' in view
assert 'Map<ServerPlayer, PendingFence> PENDING' in view

PROBE = r'''
import java.util.*;
public class MultiplayerRadiationProbe {
  static final double M=1000000.0;
  static int checks;
  static void ok(boolean v,String label){checks++;if(!v)throw new AssertionError(label);}
  static void eq(double v,double expected,String label){
    ok(Double.isFinite(v)&&Math.abs(v-expected)<=Math.max(1e-7,Math.abs(expected)*1e-12),
       label+": "+v+" != "+expected);
  }
  static class RadUnits { static final double MILLI=M; }
  static class ServerLevel { }
  static class Player { final int id; final double factor; Player(int id,double factor){this.id=id;this.factor=factor;} Object blockPosition(){return id;} }
  static class Containment { static double factor(ServerLevel l,Object p){return ((PlayerContext)ctx).factor;} }
  static class PlayerContext { final double factor; PlayerContext(double f){factor=f;} }
  static Object ctx;
  static class Summary { final double target; Summary(double t){target=t;} double chunkTarget(){return target;} }
  static class Data {
    final Map<Long,Double> c=new HashMap<>(); final Map<Long,Integer> writes=new HashMap<>();
    double contaminationOf(long k){return c.getOrDefault(k,0.0);}
    void addContamination(ServerLevel level,long k,double d,String cause){
      c.put(k,Math.max(0,contaminationOf(k)+d)); writes.merge(k,1,Integer::sum);
    }
  }
''' + constants + '\n' + transfer + r'''
  static void pass(Data data,ServerLevel level,long chunkKey,Player player,Summary result,
                   int shedPermille,int cleansed){
    boolean tracing=false; ctx=new PlayerContext(player.factor);
''' + inventory + '\n' + shed + '\n' + cleanse + r'''
  }
  public static void main(String[]args){
    ServerLevel level=new ServerLevel(),other=new ServerLevel();
    Data data=new Data(),otherData=new Data(); long same=11,otherChunk=12;
    data.c.put(same,10*M);data.c.put(otherChunk,7*M);otherData.c.put(same,8*M);
    double expected=10*M;
    for(int n=0;n<10;n++){
      expected+=Math.max(100*M-expected,0)*.01*.95;
      pass(data,level,same,new Player(n,1),new Summary(100*M),0,0);
      eq(data.contaminationOf(same),expected,"per-owner contribution "+n);
      ok(data.writes.get(same)==n+1,"each accepted owner contributes "+n);
    }
    eq(data.contaminationOf(otherChunk),7*M,"other chunk isolated");
    eq(otherData.contaminationOf(same),8*M,"other dimension isolated in fixture");
    double before=data.contaminationOf(same);
    pass(data,level,same,new Player(10,1),new Summary(0),0,0);
    eq(data.contaminationOf(same),before,"empty source/no shed is read-only");
    ok(data.writes.get(same)==10,"empty source no write");
    Data cleanup=new Data(); double cleanseExpected=0;
    for(int n=0;n<10;n++){
      cleanseExpected+=1*135*M*.2*(1-cleanseExpected/(100*M));
      pass(cleanup,level,same,new Player(n,1),new Summary(0),0,1);
      eq(cleanup.contaminationOf(same),cleanseExpected,"each player's cleanse "+n);
      ok(cleanup.writes.get(same)==n+1,"each cleanse independently applied");
    }
    ok(cleanup.contaminationOf(same)>27*M,"ten cleanses not collapsed to one");
    ok(cleanup.contaminationOf(same)<100*M,"existing soft ceiling preserved");
    Data shedData=new Data();
    pass(shedData,level,same,new Player(0,.5),new Summary(0),1,0);
    eq(shedData.contaminationOf(same),13.5*M,"personal contour factor preserved");
    pass(shedData,level,same,new Player(1,1),new Summary(0),0,1);
    eq(shedData.contaminationOf(same),13.5*M+27*M*.865,"cleanse reads current chunk");
    double after=shedData.contaminationOf(same);
    pass(shedData,level,otherChunk,new Player(2,1),new Summary(100*M),0,0);
    eq(shedData.contaminationOf(same),after,"other chunk contribution leaves first unchanged");
    pass(otherData,other,same,new Player(3,1),new Summary(100*M),0,0);
    eq(data.contaminationOf(same),before,"separate dimension does not touch original");
    System.out.println("Multiplayer radiation production-transfer statements: "+checks+" checks PASS (simulated players/world; not Minecraft)");
  }
}
'''

def run(source):
    home = os.environ.get('JAVA_HOME')
    java = str(Path(home)/'bin/java') if home else shutil.which('java')
    javac = str(Path(home)/'bin/javac') if home else shutil.which('javac')
    ecj = os.environ.get('ECJ_JAR')
    if not java or not Path(java).is_file():
        raise SystemExit('Java 21 required: set JAVA_HOME')
    compiler = ([java, '-jar', ecj, '-21'] if ecj else [javac, '--release', '21']) if ecj or javac else None
    if compiler is None:
        raise SystemExit('Java 21 required: javac or ECJ_JAR needed')
    with tempfile.TemporaryDirectory(prefix='gt-multi-rad-') as tmp:
        path = Path(tmp)/'MultiplayerRadiationProbe.java'
        path.write_text(source, encoding='utf-8')
        compiled = subprocess.run(compiler+['-proc:none','-d',tmp,str(path)], text=True, capture_output=True)
        if compiled.returncode:
            raise RuntimeError('compiler failure is NOT a mutation kill:\n'+compiled.stdout+compiled.stderr)
        return subprocess.run([java,'-ea','-cp',tmp,'MultiplayerRadiationProbe'],text=True,capture_output=True)

r = run(PROBE)
if r.returncode:
    raise SystemExit(r.stdout+r.stderr)
print(r.stdout.strip())
if '--mutation-check' in sys.argv:
    mutations = [
        ('divide-by-ten', 'INVENTORY_TO_CHUNK_RATE * inventoryContourFactor * INVENTORY_TRANSFER_EFFICIENCY',
         'INVENTORY_TO_CHUNK_RATE * inventoryContourFactor * INVENTORY_TRANSFER_EFFICIENCY / 10'),
        ('drop-cleanse', 'if (cleansed > 0)', 'if (cleansed > 1)'),
        ('lose-personal-factor', 'Containment.factor(level, player.blockPosition())', '1.0'),
    ]
    for label, old, new in mutations:
        assert old in PROBE, label
        m = run(PROBE.replace(old,new,1))
        if m.returncode == 0 or 'AssertionError' not in m.stderr:
            raise SystemExit(label+' survived or failed outside assertion: '+m.stdout+m.stderr)
        print('REJECTED:',label)
