#!/usr/bin/env python3
"""Counterexample probe for the current source, not a passing MC multiplayer test.

Executes unchanged CesiumOreBlock.tryBlast/isExposed and its current cooldown
field on tiny boundary doubles. Prints observed blast counts; does not change
production source, launch Minecraft, or establish NeoForge lifecycle behavior.
"""
from pathlib import Path
import os
import re
import shutil
import subprocess
import sys
import tempfile
from _radiation_contracts import read, method

src = read('core/ore/CesiumOreBlock.java')
field = re.search(r'private static final Map<BlockPos, Long> LAST_BLAST_TICK\s*=\s*new ConcurrentHashMap<>\(\);', src)
if not field:
    sys.exit('Source changed: re-review probe; this is not a successful test.')
java = Path(os.environ.get('JAVA_HOME', '')) / 'bin/java' if os.environ.get('JAVA_HOME') else shutil.which('java')
javac = Path(os.environ.get('JAVA_HOME', '')) / 'bin/javac' if os.environ.get('JAVA_HOME') else shutil.which('javac')
if not java or not javac or not Path(java).exists() or not Path(javac).exists():
    sys.exit('Java 21 required: set JAVA_HOME')
code = '''import java.util.*; import java.util.concurrent.ConcurrentHashMap;
record BlockPos(int x,int y,int z) { BlockPos immutable(){return this;} BlockPos relative(Direction d){return this;} }
enum Direction { NORTH }
class FluidTags { static final Object WATER=new Object(); }
class Fluid { boolean is(Object x){return false;} }
class BlockState { boolean isAir(){return true;} Fluid getFluidState(){return new Fluid();} }
class Level { boolean isClientSide=false; long time; Level(long t){time=t;} long getGameTime(){return time;} BlockState getBlockState(BlockPos p){return new BlockState();} enum ExplosionInteraction { NONE } }
class ServerLevel extends Level { int blasts; ServerLevel(long t){super(t);} void explode(Object n,double x,double y,double z,float r,boolean f,Level.ExplosionInteraction e){blasts++;} }
class Vec3 { double x,y,z; static Vec3 atCenterOf(BlockPos p){return new Vec3();} }
public class CesiumProbe {
 private static final float EXPLOSION_RADIUS=2.0F; private static final int COOLDOWN_TICKS=8;
''' + field.group(0) + '\n' + method(src, 'public static void tryBlast(') + '\n' + method(src, 'private static boolean isExposed(') + '''
 public static void main(String[] args){
  var p=new BlockPos(4,64,4);var a=new ServerLevel(100);var b=new ServerLevel(100);
  tryBlast(a,p);tryBlast(a,p);tryBlast(b,p);
  if(a.blasts!=1)throw new AssertionError("same block cooldown setup failed");
  System.out.println("same dimension first/two attempts="+a.blasts+"; second dimension same position="+b.blasts);
  if(b.blasts!=0)throw new AssertionError("counterexample no longer reproduced; review source");
  var newWorld=new ServerLevel(5);tryBlast(newWorld,p);
  System.out.println("new world with earlier clock same position="+newWorld.blasts);
  if(newWorld.blasts!=0)throw new AssertionError("clock rollback counterexample no longer reproduced");
 }
}'''
with tempfile.TemporaryDirectory(prefix='gt-cesium-probe-') as tmp:
    path = Path(tmp) / 'CesiumProbe.java'
    path.write_text(code, encoding='utf-8')
    subprocess.run([str(javac), '-source', '21', '-target', '21', '-proc:none', '-d', tmp, str(path)], check=True)
    subprocess.run([str(java), '-cp', tmp, 'CesiumProbe'], check=True)
print('COUNTEREXAMPLE reproduced on boundary doubles; native multiplayer untested')
