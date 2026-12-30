package dev.abyssaledge.client.render;

import dev.abyssaledge.client.ClientSkirkData;
import dev.abyssaledge.item.AbyssalBladeItem;
import dev.abyssaledge.network.SyncStatePayload;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class SubtletyHud {
    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !(mc.player.getMainHandItem().getItem() instanceof AbyssalBladeItem)) return;
        SyncStatePayload s = ClientSkirkData.get(mc.player.getId());
        if (s == null) return;

        int w = 120, x = (g.guiWidth() - w) / 2, y = g.guiHeight() - 64;
        g.fill(x - 2, y - 2, x + w + 2, y + 7, 0xC0100820);
        int filled = w * s.points() / 100;
        g.fillGradient(x, y, x + filled, y + 5, s.points() >= 50 ? 0xFFB8F0FF : 0xFF9A7BFF, 0xFF3B1C8F);
        g.fill(x + w / 2, y - 2, x + w / 2 + 1, y + 7, 0xFFFFFFFF); // порог Ruin

        StringBuilder text = new StringBuilder(String.valueOf(s.points()));
        if (s.stanceTicks() > 0) text.append(" | 7-Phase ").append((s.stanceTicks() + 19) / 20).append('s');
        if (s.witherStacks() > 0) text.append(" | x").append(s.witherStacks());
        g.drawCenteredString(mc.font, text.toString(), g.guiWidth() / 2, y - 12, 0xFFD8CCFF);

        if (s.skillCooldown() > 0) g.drawString(mc.font, "R " + (s.skillCooldown() + 19) / 20, x - 30, y - 2, 0xFF8890B0);
        if (s.burstCooldown() > 0) g.drawString(mc.font, "V " + (s.burstCooldown() + 19) / 20, x + w + 8, y - 2, 0xFF8890B0);
    }
}
