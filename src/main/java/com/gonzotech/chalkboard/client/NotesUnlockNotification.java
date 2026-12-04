package com.gonzotech.chalkboard.client;

import com.gonzotech.GonzoTechMod;
import com.gonzotech.chalkboard.notes.ScholarNotesContent;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemStack;
import com.gonzotech.core.registry.ModItems;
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

/** Author sprite with advancement icon/text geometry, mirrored to the top-left screen edge. */
@EventBusSubscriber(modid=GonzoTechMod.MOD_ID,value=Dist.CLIENT)
public final class NotesUnlockNotification {
    private static final ResourceLocation BACKGROUND=ResourceLocation.fromNamespaceAndPath(GonzoTechMod.MOD_ID,"textures/gui/notes_unlocked.png");
    private static final int WIDTH=160, HEIGHT=32;
    private static final int FILL=0xFFD9C39D, TITLE_COLOR=0xFF2C251B, COUNT_COLOR=0xFF514737;
    private static final Set<Integer> pages=new LinkedHashSet<>();
    private static ItemStack icon=ItemStack.EMPTY;
    private static long started;
    private NotesUnlockNotification() {}

    public static void show(List<Integer> ids) {
        var mc=Minecraft.getInstance();
        if(mc.player==null)return;
        // Merge bursts into one bounded notification instead of queuing dozens of pages.
        for(int id:ids) {
            int index=ScholarNotesContent.indexOfNumber(id);
            if(index>=0 && ScholarNotesContent.PAGES.get(index).titleKey()!=null)pages.add(id);
        }
        if(pages.isEmpty())return;
        icon=new ItemStack(ModItems.SCHOLAR_NOTES.get());
        started=0;
    }

    public static void clear() {pages.clear();icon=ItemStack.EMPTY;started=0;}

    public static void registerLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(GonzoTechMod.MOD_ID,"notes_unlocked"),
            (graphics,partialTick)-> {if(Minecraft.getInstance().screen==null)render(graphics);});
    }

    @SubscribeEvent public static void screenRendered(ScreenEvent.Render.Post event) {
        render(event.getGuiGraphics());
    }

    private static void render(GuiGraphics graphics) {
        var mc=Minecraft.getInstance();
        if(pages.isEmpty() || mc.player==null || mc.options.hideGui)return;
        long now=Util.getMillis();if(started==0)started=now;
        long elapsed=now-started;
        long duration=(long)(5000*mc.getToastManager().getNotificationDisplayTimeMultiplier());
        if(elapsed>=duration){clear();return;}
        float scale=Math.min(1F,graphics.guiWidth()/(float)WIDTH);
        float slide=Math.min(1F,Math.min(elapsed/180F,(duration-elapsed)/180F));
        graphics.pose().pushPose();
        graphics.pose().translate(-(1-slide)*WIDTH*scale,0,500);
        graphics.pose().scale(scale,scale,1);
        graphics.blit(RenderType::guiTextured,BACKGROUND,0,0,0F,0F,WIDTH,HEIGHT,WIDTH,HEIGHT);
        // The supplied draft includes example text and a red icon marker.
        // Preserve its PNG pixels; cover just those placeholders when rendering.
        graphics.fill(8,8,24,24,FILL);
        graphics.fill(29,7,155,15,FILL);
        graphics.fill(29,18,155,26,FILL);
        graphics.renderFakeItem(icon,8,8);
        graphics.drawString(mc.font,Component.translatable("toast.gonzotech.notes.title"),30,7,TITLE_COLOR,false);
        graphics.drawString(mc.font,Component.translatable("toast.gonzotech.notes.count",pages.size()),30,18,COUNT_COLOR,false);
        graphics.pose().popPose();
    }
}
