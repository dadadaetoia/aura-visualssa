package dev.aura;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

class More {
    private static BlockPos death;

    static void always(MinecraftClient mc) {
        var p = mc.player;
        if (p == null) return;
        if (mc.currentScreen instanceof DeathScreen) death = p.getBlockPos();
        var vision = p.getStatusEffect(StatusEffects.NIGHT_VISION);
        boolean ours = vision != null && !vision.shouldShowIcon();
        if (Aura.BRIGHT.on) {
            if (vision == null) p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION,
                    StatusEffectInstance.INFINITE, 0, false, false, false));
        } else if (ours) {
            p.removeStatusEffect(StatusEffects.NIGHT_VISION);
        }
        if (Aura.LEAVE.on && p.isAlive() && p.getHealth() <= 6 && mc.getCurrentServerEntry() != null) {
            Aura.toggle(Aura.LEAVE);
            if (Aura.RECONNECT.on) Aura.toggle(Aura.RECONNECT);
            mc.getNetworkHandler().getConnection().disconnect(Text.literal("Aura: AutoLeave"));
        }
    }

    static void draw(DrawContext ctx, MinecraftClient mc) {
        var font = mc.textRenderer;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        if (Aura.SATURATION.on) {
            String s = String.format("Sat %.1f", mc.player.getHungerManager().getSaturationLevel());
            ctx.drawTextWithShadow(font, s, w / 2 + 10, h - 60, 0xFFFFCC55);
        }
        if (Aura.DEATH.on && death != null && !Aura.STREAMER.on) {
            String s = "Death: " + death.toShortString() + "  "
                    + (int) Math.sqrt(mc.player.getBlockPos().getSquaredDistance(death)) + "m";
            ctx.drawCenteredTextWithShadow(font, s, w / 2, 24, 0xFFFF7777);
        }
        if (Aura.CROSS.on) {
            int x = w / 2, y = h / 2, c = Aura.accent(0);
            ctx.fill(x - 7, y, x - 3, y + 1, c);
            ctx.fill(x + 4, y, x + 8, y + 1, c);
            ctx.fill(x, y - 7, x + 1, y - 3, c);
            ctx.fill(x, y + 4, x + 1, y + 8, c);
        }
        if (Aura.HOTKEYS.on) {
            long listed = Aura.HUD.on ? Aura.MODULES.stream().filter(m -> m.on && m != Aura.HUD).count() : 0;
            int y = Math.max(h / 2 - 20, 8 + (int) listed * 15);
            for (Module m : Aura.MODULES) {
                if (m.key <= 0) continue;
                String s = "[" + Aura.keyName(m.key) + "] " + m.name;
                ctx.drawTextWithShadow(font, s, w - font.getWidth(s) - 4, y, m.on ? 0xFFFFFFFF : 0xFF808090);
                y += 11;
            }
        }
    }
}
