#!/usr/bin/env python3
"""Execute the real diagnostic against boundary doubles; not native NeoForge/game."""
from pathlib import Path
import os, re, subprocess, tempfile
ROOT=Path(__file__).resolve().parents[1]
JAVA=ROOT/'src/main/java/com/gonzotech/core/validation'
STUBS={
'com/gonzotech/GonzoTechMod.java':'package com.gonzotech;public class GonzoTechMod{public static final String MOD_ID="gonzotech";}',
'net/neoforged/bus/api/SubscribeEvent.java':'package net.neoforged.bus.api;public @interface SubscribeEvent{}',
'net/neoforged/fml/common/EventBusSubscriber.java':'package net.neoforged.fml.common;public @interface EventBusSubscriber{String modid();}',
'net/minecraft/core/BlockPos.java':'package net.minecraft.core;public class BlockPos{}',
'net/minecraft/server/level/ServerLevel.java':'package net.minecraft.server.level;import net.minecraft.core.BlockPos;public class ServerLevel{public boolean loaded,fail;public boolean hasChunkAt(BlockPos p){if(fail)throw new IllegalStateException("probe");return loaded;}}',
'net/minecraft/network/chat/Component.java':'package net.minecraft.network.chat;public record Component(String text){public static Component literal(String s){return new Component(s);}}',
'net/minecraft/commands/CommandSourceStack.java':'package net.minecraft.commands;import net.minecraft.network.chat.Component;import java.util.function.Supplier;public class CommandSourceStack{public int sent,failed;public boolean hasPermission(int p){return true;}public void sendFailure(Component c){failed++;}public void sendSuccess(Supplier<Component> c,boolean broadcast){c.get();sent++;}}',
'com/mojang/brigadier/context/CommandContext.java':'package com.mojang.brigadier.context;public record CommandContext<S>(S getSource){}',
'net/minecraft/commands/Commands.java':'''package net.minecraft.commands;import java.util.function.*;import com.mojang.brigadier.context.CommandContext;public class Commands{public static Builder literal(String s){return new Builder();}public static class Builder{public Builder requires(Predicate<CommandSourceStack> p){return this;}public Builder executes(ToIntFunction<CommandContext<CommandSourceStack>> f){return this;}public Builder then(Builder b){return this;}}}''',
'net/neoforged/neoforge/event/RegisterCommandsEvent.java':'package net.neoforged.neoforge.event;import net.minecraft.commands.Commands;public class RegisterCommandsEvent{public Dispatcher getDispatcher(){return new Dispatcher();}public static class Dispatcher{public void register(Commands.Builder b){}}}',
'net/neoforged/neoforge/event/server/ServerStoppedEvent.java':'package net.neoforged.neoforge.event.server;public class ServerStoppedEvent{}',
'net/minecraft/server/level/ServerPlayer.java':'package net.minecraft.server.level;import net.minecraft.network.chat.Component;public class ServerPlayer{public int messages;public boolean hasPermissions(int n){return true;}public void sendSystemMessage(Component c){messages++;}}',
'net/minecraft/server/MinecraftServer.java':'package net.minecraft.server;import java.util.*;import net.minecraft.server.level.ServerPlayer;public class MinecraftServer{public final ServerPlayer player=new ServerPlayer();public ListHolder getPlayerList(){return new ListHolder(player);}public record ListHolder(ServerPlayer player){public List<ServerPlayer> getPlayers(){return List.of(player);}}}',
'net/neoforged/neoforge/event/tick/ServerTickEvent.java':'package net.neoforged.neoforge.event.tick;import net.minecraft.server.MinecraftServer;public class ServerTickEvent{public record Pre(MinecraftServer getServer){}}',
'org/slf4j/Logger.java':'package org.slf4j;public interface Logger{void info(String s,Object... args);void error(String s,Throwable e);void warn(String s,Throwable e);}',
'com/mojang/logging/LogUtils.java':'''package com.mojang.logging;import java.util.*;import org.slf4j.Logger;public class LogUtils{public static final List<String> LOG=new ArrayList<>();public static int errors,warnings;public static Logger getLogger(){return new Logger(){public void info(String s,Object... a){for(Object x:a)s=s.replaceFirst("\\\\{\\\\}",java.util.regex.Matcher.quoteReplacement(String.valueOf(x)));LOG.add(s);}public void error(String s,Throwable e){errors++;LOG.add(s+" "+e.getClass().getName());}public void warn(String s,Throwable e){warnings++;LOG.add(s);}};}}''',
}
PROBE=r'''
import java.lang.reflect.*;import java.util.*;import com.gonzotech.core.validation.*;import com.mojang.logging.LogUtils;import net.minecraft.commands.CommandSourceStack;import net.minecraft.core.BlockPos;import net.minecraft.server.level.ServerLevel;import net.minecraft.server.MinecraftServer;import net.neoforged.neoforge.event.tick.ServerTickEvent;import net.neoforged.neoforge.event.server.ServerStoppedEvent;
public class Validation341Probe {
 static int checks;static void ok(boolean b,String s){checks++;if(!b)throw new AssertionError(s);}static String logs(){return String.join("\n",LogUtils.LOG);}static int cmd(String name,CommandSourceStack s)throws Exception{Method m=ServerValidation.class.getDeclaredMethod(name,CommandSourceStack.class);m.setAccessible(true);return (int)m.invoke(null,s);}
 public static void main(String[] args)throws Exception{
 CommandSourceStack s=new CommandSourceStack();Runnable plain=()->{};ok(ServerValidation.wrap("cesium",plain)==plain,"inactive path returns same runnable");ok(cmd("stopCommand",s)==0,"stop without session");ok(cmd("start",s)==1&&s.sent>=6,"start and instructions");ok(cmd("start",s)==0,"reject duplicate start");
 final int[] calls={0};Runnable r=ServerValidation.wrap("pipe_flow",()->calls[0]++);r.run();ok(calls[0]==1,"handler runs once");
 for(int i=0;i<10;i++){try{ServerValidation.wrap("board_submit",()->{throw new IllegalStateException("real failure");}).run();throw new AssertionError("not rethrown");}catch(IllegalStateException expected){ok(expected.getMessage().equals("real failure"),"exception preserved");}}
 ok(LogUtils.errors==8,"stack traces bounded to 8");ServerValidation.queue(1);ServerValidation.queue(0);ServerValidation.queue(-1);ServerValidation.guard("ACCEPTED");ServerValidation.guard("EXCEEDED");ServerValidation.guard("CLOSED");ServerValidation.throttle("pipeFlow",false);ServerValidation.throttle("pipeFlow",true);ServerValidation.throttle("pipePortArea",false);
 ServerLevel level=new ServerLevel();BlockPos pos=new BlockPos();ServerValidation.pipeRead(level,pos,false);level.loaded=true;ServerValidation.pipeRead(level,pos,true);level.fail=true;ServerValidation.pipeRead(level,pos,true);ServerValidation.pipeRead(level,pos,true);ok(LogUtils.warnings==1,"diagnostic failure contained and bounded");
 MinecraftServer server=new MinecraftServer();ServerValidation.tick(new ServerTickEvent.Pre(server));ServerValidation.tick(new ServerTickEvent.Pre(server));
 Runnable pending=ServerValidation.wrap("ledger",()->calls[0]++);ok(cmd("stopCommand",s)==1,"manual stop");String report=logs();ok(report.contains("reason=manual"),"manual report");ok(report.contains("target=1 target_unloaded=1 area=1 area_unloaded=0 diagnostic_failures=2"),"loaded observations");ok(report.contains("guard accepted=1 exceeded=1 closed=1"),"guard observations");ok(report.contains("queue accepted=1 exceeded=1 closed=1"),"queue observations");ok(report.contains("route=pipe_flow observed=1 started=1 finished=1 error=0 throttle_allow=1 throttle_reject=1"),"route and throttle");ok(report.contains("route=board_submit observed=10 started=10 finished=10 error=10"),"exceptions counted");ok(report.contains("route=ledger observed=1 started=0 finished=0 error=0")&&report.contains("in_flight=1"),"pending reported");
 ok(cmd("start",s)==1,"second session");pending.run();ok(calls[0]==2,"late old callback still executes");ServerValidation.serverStop(new ServerStoppedEvent());ok(logs().contains("reason=server_stop"),"shutdown flush");
 ok(cmd("start",s)==1,"third session");Field deadline=ServerValidation.class.getDeclaredField("deadline");deadline.setAccessible(true);deadline.setLong(null,System.nanoTime()-1);ServerValidation.tick(new ServerTickEvent.Pre(server));ok(logs().contains("reason=timeout")&&server.player.messages==1,"timeout and notification");ok(ServerValidation.wrap("cesium",plain)==plain,"timeout disables instrumentation");
 ValidationMetrics m=new ValidationMetrics();ok(!m.received("unrecognised-user-data",System.nanoTime()),"unknown labels rejected");for(int i=0;i<6100;i++)m.tickPre(i+1);ok(String.join("\n",m.report(System.nanoTime(),"test")).contains("samples=6000 dropped=99"),"bounded tick samples");
 System.out.println("server validation PASS: "+checks+" checks; production diagnostics with API doubles, not native");}}
'''

def main():
    # Every declared mod handler is instrumented, without changing guarded registration.
    files={
      'GonzoTechMod.java':{'CesiumBlastRequestPayload':'cesium','InventoryLedgerPayload':'ledger'},
      'chalkboard/network/ChalkboardNetwork.java':{'SyncRequestPayload':'board_sync','BoardPresencePayload':'board_presence','SaveExprPayload':'board_save','SubmitPayload':'board_submit'},
      'chalkboard/network/NotesNetwork.java':{'FavoriteNotePayload':'notes_favorite','NotesRequestPayload':'notes_sync'},
      'machines/network/PipeFlowNetwork.java':{'RequestPayload':'pipe_flow','AllFlowRequestPayload':'pipe_all','ItemFlowRequestPayload':'pipe_item','FilterStorageRequestPayload':'pipe_filter','TungstenAbsorberRequestPayload':'pipe_tungsten'},
    }
    base=ROOT/'src/main/java/com/gonzotech'
    for path,labels in files.items():
        text=(base/path).read_text()
        for payload,label in labels.items():
            pattern=r'\.playToServer\s*\(\s*(?:[\w.]+\.)?'+payload+r'\.TYPE\s*,\s*[^,]+,\s*\(payload, context\)\s*->\s*com\.gonzotech\.core\.network\.PayloadQueueGuard\.enqueue\(context, "'+label+r'"'
            assert len(re.findall(pattern,text))==1,(path,payload,label)
    guard=(base/'core/network/PayloadFloodGuard.java').read_text()
    assert guard.count('ServerValidation.wrap("guard_plotnick_fence"')==1
    assert 'if (!window.isClosed()) work.run();' in guard
    with tempfile.TemporaryDirectory(prefix='gt-validate341-') as tmp:
        out=Path(tmp);sources=[]
        for name,text in STUBS.items():
            p=out/name;p.parent.mkdir(parents=True,exist_ok=True);p.write_text(text);sources.append(str(p))
        for p in JAVA.glob('*.java'): sources.append(str(p))
        probe=out/'Validation341Probe.java';probe.write_text(PROBE);sources.append(str(probe))
        java=str(Path(os.environ['JAVA_HOME'])/'bin/java')
        compile=subprocess.run([java,'-jar',os.environ['ECJ_JAR'],'-21','-proc:none','-nowarn','-d',str(out/'classes')]+sources,text=True,capture_output=True)
        assert compile.returncode==0,compile.stdout+compile.stderr
        result=subprocess.run([java,'-cp',str(out/'classes'),'Validation341Probe'],text=True,capture_output=True)
        assert result.returncode==0,result.stdout+result.stderr
        print(result.stdout.strip())
if __name__=='__main__': main()
