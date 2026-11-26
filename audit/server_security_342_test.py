#!/usr/bin/env python3
"""Production queue guard/config with API/executor doubles. Not Netty or a load test.
Also executes extracted crisis admission with deterministic RNG and player doubles.
Native HUD and swing-Mixin checks are ServerSecurityGameTests.
"""
from pathlib import Path
import os, re, subprocess, tempfile, sys
from payload_ingress_test import STUBS, FIX
from _radiation_contracts import method

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / 'src/main/java/com/gonzotech'

PROBE = r'''
import java.util.*;import java.util.concurrent.*;
import com.gonzotech.core.network.*;import com.gonzotech.core.config.*;
import net.minecraft.network.*;import net.minecraft.network.chat.*;
import net.minecraft.server.level.*;import net.neoforged.neoforge.network.handling.*;
public class Queue342Probe {
 static int checks;static void ok(boolean v,String s){checks++;if(!v)throw new AssertionError(s);}
 static class Context implements IPayloadContext {
  final Connection conn=new Connection(); final Queue<Runnable> tasks=new ArrayDeque<>();int kicks,calls;boolean fail;
  public Connection connection(){return conn;}
  public net.minecraft.world.entity.player.Player player(){throw new AssertionError("network thread read player");}
  public void disconnect(Component c){kicks++;conn.connected=false;}
  public CompletableFuture<Void> enqueueWork(Runnable r){calls++;if(fail)throw new IllegalStateException("enqueue failure");var f=new CompletableFuture<Void>();tasks.add(()->{try{r.run();f.complete(null);}catch(Throwable t){f.completeExceptionally(t);}});return f;}
  void drain(){while(!tasks.isEmpty())tasks.remove().run();}
 }
 static void offer(Context c,Runnable r){PayloadQueueGuard.enqueue(c,"ledger",r);}
 public static void main(String[] args)throws Exception {
  Context c=new Context();int[] executed={0};
  for(int i=0;i<128;i++){final int n=i;offer(c,()->{ok(executed[0]==n,"FIFO");executed[0]++;});}
  ok(c.tasks.size()==128&&c.kicks==0,"exact pending boundary");c.drain();ok(executed[0]==128,"all accepted work runs");
  for(int i=0;i<1000;i++){offer(c,()->executed[0]++);c.drain();}ok(c.kicks==0,"not a requests-per-second quota");
  c=new Context();for(int i=0;i<10000;i++)offer(c,()->executed[0]++);
  ok(c.calls==128&&c.kicks==1,"one disconnect; bounded backlog under flood");int before=executed[0];c.drain();ok(executed[0]==before,"closed backlog cannot mutate");
  Context[] players=new Context[10];for(int i=0;i<10;i++)players[i]=new Context();
  for(int i=0;i<129;i++)offer(players[0],()->{});
  for(int i=1;i<10;i++){offer(players[i],()->executed[0]++);players[i].drain();ok(players[i].kicks==0,"independent player");}
  ok(executed[0]==before+9,"nine healthy players run");
  c=new Context();offer(c,()->executed[0]++);c.conn.connected=false;c.drain();ok(executed[0]==before+9,"external disconnect skips old work");
  c=new Context();for(int i=0;i<500;i++){offer(c,()->{throw new IllegalStateException("handler failure");});c.drain();}ok(c.kicks==0,"exceptional completion releases slot");
  c=new Context();c.fail=true;for(int i=0;i<500;i++){try{offer(c,()->{});throw new AssertionError("exception swallowed");}catch(IllegalStateException expected){}}c.fail=false;offer(c,()->executed[0]++);c.drain();ok(c.kicks==0,"enqueue exception releases slot");
  c=new Context();offer(c,()->executed[0]++);before=executed[0];PayloadQueueGuard.stop(new net.neoforged.neoforge.event.server.ServerStoppedEvent());c.drain();ok(executed[0]==before,"stop closes retained callbacks");
  // Real guard concurrency: no world access, one bounded window for a connection.
  var concurrent=new Context(){public synchronized CompletableFuture<Void> enqueueWork(Runnable r){return super.enqueueWork(r);} public synchronized void disconnect(Component s){super.disconnect(s);}};
  var pool=Executors.newFixedThreadPool(8);for(int i=0;i<2000;i++)pool.submit(()->offer(concurrent,()->{}));pool.shutdown();ok(pool.awaitTermination(10,TimeUnit.SECONDS),"threads finish");ok(concurrent.calls<=128&&concurrent.kicks==1,"concurrent admission bound");concurrent.drain();
  CrisisProbe.test();System.out.println("server security342 PASS: "+checks+" queue assertions; crisis production-body regressions; API/queue doubles, not native");
 }
}
'''

def sources(guard=None, crisis=None):
    out = dict(STUBS)
    out['net/neoforged/neoforge/network/handling/MainThreadPayloadHandler.java'] = (FIX/'MainThreadPayloadHandler.java.txt').read_text(encoding='utf-8')
    out['com/gonzotech/core/validation/ServerValidation.java'] = 'package com.gonzotech.core.validation;public class ServerValidation{public static void queue(int i){}public static Runnable wrap(String route,Runnable work){return work;}}'
    for name in ('core/config/GonzoServerConfig', 'core/network/PayloadQueueGuard'):
        out['com/gonzotech/'+name+'.java'] = guard if guard is not None and name.endswith('Guard') else (JAVA/(name+'.java')).read_text(encoding='utf-8')
    text=(JAVA/'core/psyche/PsycheCrisis.java').read_text(encoding='utf-8')
    body=crisis or method(text,'public static void onItemUsed(')
    # Deliberately no Minecraft facade here: exact production admission, fake RNG/player and swap effect.
    out['CrisisProbe.java'] = '''import java.util.*;public class CrisisProbe {
    static class ServerPlayer {boolean creative,spectator,dead;int tickCount=1,pct=100,swaps;boolean isCreative(){return creative;}boolean isSpectator(){return spectator;}boolean isDeadOrDying(){return dead;}}
    static int rolls;static final Random RNG=new Random(){public double nextDouble(){rolls++;return 0;}};
    static final int SWAP_MIN_PERCENT=56;static final double SWAP_CHANCE=.018;
    private static final Map<ServerPlayer,Integer> LAST_USE_TICK=new WeakHashMap<>();
    static int percent(ServerPlayer p){return p.pct;}static void swapSlotWithRandom(ServerPlayer p){p.swaps++;}
    ''' + body + '''
    static void check(boolean b){if(!b)throw new AssertionError("crisis admission");}
    static void test(){var a=new ServerPlayer();var b=new ServerPlayer();for(int i=0;i<1000;i++)onItemUsed(a);check(rolls==1&&a.swaps==1);onItemUsed(b);check(rolls==2&&b.swaps==1);a.tickCount++;onItemUsed(a);check(rolls==3);a.tickCount++;a.dead=true;onItemUsed(a);check(rolls==3);a.dead=false;a.creative=true;onItemUsed(a);check(rolls==3);a.creative=false;a.spectator=true;onItemUsed(a);check(rolls==3);a.spectator=false;a.pct=56;onItemUsed(a);check(rolls==3);a.pct=57;onItemUsed(a);check(rolls==4);a.tickCount=-10;onItemUsed(a);check(rolls==5);}
    }'''
    out['Queue342Probe.java'] = PROBE
    return out

def run(**changes):
    jdk=Path(os.environ['JAVA_HOME'])/'bin'
    with tempfile.TemporaryDirectory(prefix='gt-security342-') as tmp:
        root=Path(tmp); files=[]
        for name,source in sources(**changes).items():
            p=root/name;p.parent.mkdir(parents=True,exist_ok=True);p.write_text(source,encoding='utf-8');files.append(str(p))
        p=subprocess.run([str(jdk/'javac'),'--release','21','-encoding','UTF-8','-d',str(root/'classes'),*files],capture_output=True,text=True)
        assert p.returncode==0,'Compilation is not a mutation kill:\n'+p.stdout+p.stderr
        return subprocess.run([str(jdk/'java'),'-cp',str(root/'classes'),'Queue342Probe'],capture_output=True,text=True)

if __name__=='__main__':
    result=run();assert result.returncode==0,result.stdout+result.stderr;print(result.stdout.strip())
    # Inventory of every C2S is checked independently in c2s_inventory_test.
    assert 'ClickPayload' not in (JAVA/'core/psyche/PsycheCrisisNetwork.java').read_text(encoding='utf-8')
    assert 'sendToServer' not in (JAVA/'core/psyche/client/PsycheCrisisClient.java').read_text(encoding='utf-8')
    mixin=(JAVA/'mixin/ServerSwingCrisisMixin.java').read_text(encoding='utf-8')
    assert '@At("TAIL")' in mixin and 'InteractionHand.MAIN_HAND' in mixin
    # Force mutation execution failures, never accept compilation errors as evidence.
    if '--mutation-check' in sys.argv:
        guard=(JAVA/'core/network/PayloadQueueGuard.java').read_text(encoding='utf-8')
        crisis=method((JAVA/'core/psyche/PsycheCrisis.java').read_text(encoding='utf-8'),'public static void onItemUsed(')
        for label,change in [('unbounded',{'guard':guard.replace('pending >= max','false')}),('dead-backlog',{'guard':guard.replace('!window.closed() && connection.isConnected()','true')}),('missing-release',{'guard':guard.replace('window.release()', 'Thread.yield()')}),('repeat-crisis',{'crisis':crisis.replace('if (previous != null && previous == player.tickCount) return;','')}),('dead-player',{'crisis':crisis.replace('player.isDeadOrDying() || ','')})]:
            result=run(**change);assert result.returncode!=0 and 'AssertionError' in result.stderr,label+' survived';print('REJECTED:',label)
