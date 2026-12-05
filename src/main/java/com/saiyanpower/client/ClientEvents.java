package com.saiyanpower.client;

import com.saiyanpower.SaiyanMod;
import com.saiyanpower.data.ClientData;
import com.saiyanpower.data.PlayerStats;
import com.saiyanpower.network.ActionPacket;
import com.saiyanpower.network.Network;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ComputeFovModifierEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SaiyanMod.MODID, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() {}

    private static void send(int action) {
        Network.CHANNEL.sendToServer(new ActionPacket(action));
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        if (ClientData.cutsceneTicks > 0) ClientData.cutsceneTicks--;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        while (Keys.MENU.consumeClick()) {
            if (mc.screen == null) mc.setScreen(new StatsScreen());
        }
        while (Keys.SSJ.consumeClick()) send(Network.ACTION_SSJ);
        while (Keys.KAIOKEN.consumeClick()) send(Network.ACTION_KAIOKEN);
        while (Keys.KAMEHAMEHA.consumeClick()) send(Network.ACTION_KAMEHAMEHA);
        while (Keys.GENKIDAMA.consumeClick()) send(Network.ACTION_GENKIDAMA);
        // ki blasts can be held down
        while (Keys.KI_BLAST.consumeClick()) { /* clear queued clicks */ }
        if (mc.screen == null && Keys.KI_BLAST.isDown()) send(Network.ACTION_KI_BLAST);
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        GuiGraphics g = e.getGuiGraphics();
        int w = e.getWindow().getGuiScaledWidth();
        int h = e.getWindow().getGuiScaledHeight();

        if (ClientData.cutsceneTicks > 0) {
            if (ClientData.cutsceneType == 2) KaiokenCutscene.render(g, w, h, e.getPartialTick());
            else CutsceneRenderer.render(g, w, h, e.getPartialTick());
            return;
        }
        if (mc.options.hideGui || ClientData.form == PlayerStats.FORM_NONE) return;

        boolean ssj = ClientData.form == PlayerStats.FORM_SSJ;
        int bw = 110;
        int bh = 8;
        int x = w - bw - 14;
        int y = h - 30;

        // panel + title
        g.fill(x - 6, y - 17, x + bw + 6, y + bh + 6, 0x99000000);
        g.renderOutline(x - 6, y - 17, bw + 12, bh + 23, ssj ? 0xFFFFD21A : 0xFFFF4040);
        g.drawString(mc.font, ssj ? "SUPER SAIYAN" : "KAIOKEN x2", x, y - 13, ssj ? 0xFFD21A : 0xFF4040, true);

        if (ssj) {
            float ratio = Mth.clamp(ClientData.ki / PlayerStats.MAX_KI, 0.0F, 1.0F);
            int fill = (int) (bw * ratio);
            g.fill(x, y, x + bw, y + bh, 0xFF1A1A1A);
            if (fill > 0) g.fillGradient(x, y, x + fill, y + bh, 0xFF9AD8FF, 0xFF1E6FE0);
            g.renderOutline(x - 1, y - 1, bw + 2, bh + 2, 0xFFFFFFFF);
            g.drawString(mc.font, "KI " + (int) ClientData.ki, x + bw - 38, y - 13, 0x7FC8FF, true);
        }
    }

    /** With 4x speed the vanilla FOV effect becomes extreme, so keep it tame. */
    @SubscribeEvent
    public static void onFov(ComputeFovModifierEvent e) {
        e.setNewFovModifier(Mth.clamp(e.getNewFovModifier(), 0.9F, 1.2F));
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut e) {
        ClientData.reset();
    }
}
