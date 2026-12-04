package com.gonzotech.chalkboard.client;

import com.gonzotech.GonzoTechMod;
import com.gonzotech.chalkboard.notes.ScholarNotesContent;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Vanilla notification appearance, independently placed on the LEFT. No right-toast queue changes. */
@EventBusSubscriber(modid=GonzoTechMod.MOD_ID,value=Dist.CLIENT)
public final class NotesUnlockNotification {
    private static final SystemToast.SystemToastId TYPE=new SystemToast.SystemToastId();
    private static final Set<Integer> pages=new LinkedHashSet<>();
    private static SystemToast toast;
    private static long started;
    private NotesUnlockNotification() {}

    public static void show(List<Integer> ids) {
        var mc=Minecraft.getInstance();
        if(mc.player==null)return;
        // Merge bursts into one bounded notification instead of queuing dozens of pages.
        for(int id:ids)if(ScholarNotesContent.indexOfNumber(id)>=0)pages.add(id);
        if(pages.isEmpty())return;
        Component message;
        if(pages.size()==1) {
            var page=ScholarNotesContent.PAGES.get(ScholarNotesContent.indexOfNumber(pages.iterator().next()));
            message=Component.translatable(page.titleKey());
        } else message=Component.translatable("toast.gonzotech.notes.count",pages.size());
        toast=SystemToast.multiline(mc,TYPE,Component.translatable("toast.gonzotech.notes.title"),message);
        started=0;
    }

    public static void clear() {pages.clear();toast=null;started=0;}

    public static void registerLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(GonzoTechMod.MOD_ID,"notes_unlocked"),
            (graphics,partialTick)-> {if(Minecraft.getInstance().screen==null)render(graphics);});
    }

    @SubscribeEvent public static void screenRendered(ScreenEvent.Render.Post event) {
        render(event.getGuiGraphics());
    }

    private static void render(GuiGraphics graphics) {
        var mc=Minecraft.getInstance();
        if(toast==null || mc.player==null || mc.options.hideGui)return;
        long now=Util.getMillis();if(started==0)started=now;
        long elapsed=now-started;
        long duration=(long)(5000*mc.getToastManager().getNotificationDisplayTimeMultiplier());
        if(elapsed>=duration){clear();return;}
        float scale=Math.min(1F,(graphics.guiWidth()-12F)/toast.width());
        float slide=Math.min(1F,Math.min(elapsed/180F,(duration-elapsed)/180F));
        graphics.pose().pushPose();
        graphics.pose().translate(6-(1-slide)*toast.width()*scale,6,500);
        graphics.pose().scale(scale,scale,1);
        toast.render(graphics,mc.font,elapsed);
        graphics.pose().popPose();
    }
}
