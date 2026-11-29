#!/usr/bin/env python3
"""Production cesium admission/lifecycle bodies on doubles; native tests cover worlds/menus."""
from pathlib import Path
import os, re, subprocess, tempfile, sys
from _radiation_contracts import read, method
src=read('core/ore/CesiumOreBlock.java')
field=re.search(r'private static final Map<ServerLevel, Map<BlockPos, Long>> LAST_BLAST_TICK = new WeakHashMap<>\(\);',src)
assert field, 'cooldown must be level scoped with weak keys'
methods='\n'.join(method(src,sig) for sig in ('private static boolean admitBlast(', 'public static void onLevelTick(', 'public static void onLevelUnload(', 'public static void onServerStopped('))
prefix='''import java.util.*;
record BlockPos(int x,int y,int z) {BlockPos immutable(){return this;}}
class ServerLevel {long time;long getGameTime(){return time;}}
class LevelTickEvent {record Post(Object level) {Object getLevel(){return level;}}}
class LevelEvent {record Unload(Object level) {Object getLevel(){return level;}}}
class ServerStoppedEvent {}
public class WorldIsolationProbe {
static final int COOLDOWN_TICKS=8; static int checks;
static void ok(boolean b,String s){checks++;if(!b)throw new AssertionError(s);}
'''
probe='''public static void main(String[] args) {
var a=new ServerLevel();var b=new ServerLevel();var p=new BlockPos(1,64,1);
ok(admitBlast(a,p,100),"first admission");
for(int i=0;i<100;i++)ok(!admitBlast(a,p,100),"players share block cooldown");
ok(admitBlast(b,p,100),"other dimension independent");
ok(!admitBlast(a,p,107),"before boundary");ok(admitBlast(a,p,108),"exact boundary");
ok(admitBlast(new ServerLevel(),p,1),"new server lower clock");
ok(admitBlast(a,p,5),"rollback releases stale stamp");
onLevelUnload(new LevelEvent.Unload(a));ok(admitBlast(a,p,5),"unload clears this world");
ok(!admitBlast(b,p,101),"unload preserves other world");
a.time=20;onLevelTick(new LevelTickEvent.Post(a));ok(!LAST_BLAST_TICK.containsKey(a),"expired positions pruned");
b.time=100;onLevelTick(new LevelTickEvent.Post(b));ok(LAST_BLAST_TICK.containsKey(b),"recent positions retained");
b.time=120;onLevelTick(new LevelTickEvent.Post(b));ok(!LAST_BLAST_TICK.containsKey(b),"empty bucket removed");
onServerStopped(new ServerStoppedEvent());ok(LAST_BLAST_TICK.isEmpty(),"stop releases state");
System.out.println("world isolation PASS: "+checks+" assertions (production bodies, boundary doubles)");
}}
'''
jdk=Path(os.environ['JAVA_HOME'])/'bin'
def run(body):
    with tempfile.TemporaryDirectory(prefix='gt-world343-') as tmp:
        p=Path(tmp)/'WorldIsolationProbe.java';p.write_text(prefix+field[0]+'\n'+body+probe,encoding='utf8')
        c=subprocess.run([str(jdk/'javac'),'-encoding','UTF-8','-d',tmp,str(p)],capture_output=True,text=True)
        if c.returncode: raise AssertionError(c.stderr)
        return subprocess.run([str(jdk/'java'),'-cp',tmp,'WorldIsolationProbe'],capture_output=True,text=True)
r=run(methods);assert r.returncode==0,r.stdout+r.stderr;print(r.stdout.strip())
if '--mutation-check' in sys.argv:
    for old,new in [('now >= last && ',''),('LAST_BLAST_TICK.remove(level);','LAST_BLAST_TICK.clear();'),('entries.values().removeIf(last -> now < last || now - last >= COOLDOWN_TICKS);','')]:
        assert old in methods
        m=run(methods.replace(old,new));assert m.returncode!=0,'survived mutation '+old
    print('3 mutants rejected: clock rollback, cross-world unload, missing expiry')
screen=method(read('radiation/ChunkRadiationData.java'),'private double screenFactor(')
assert screen.index('getChunkNow(')<screen.index('level.getBlockState(pos)')
assert 'double emission = placedEmission.get(packed);' in screen and 'screenFactorCache.get(packed)' in screen
assert 'level.getServer().overworld().getDataStorage()' in read('sunevent/SunEventNetwork.java')
assert 'player.serverLevel().getServer().overworld()' in read('sunevent/SunEventServer.java')
assert 'shellKindWithoutProxy(level, pos)' in read('cleanroom/CleanRoomDetector.java')
print('Source boundary pins PASS; these pins alone are not gameplay validation')
