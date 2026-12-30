package dev.aura;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

class Extra {
    private static boolean eating;
    private static int oldSlot;

    private static boolean edible(ItemStack s) {
        return s.contains(DataComponentTypes.FOOD)
                && !(s.isOf(Items.GOLDEN_APPLE) || s.isOf(Items.ENCHANTED_GOLDEN_APPLE)
                || s.isOf(Items.CHORUS_FRUIT) || s.isOf(Items.ROTTEN_FLESH) || s.isOf(Items.PUFFERFISH)
                || s.isOf(Items.SPIDER_EYE) || s.isOf(Items.POISONOUS_POTATO) || s.isOf(Items.CHICKEN)
                || s.isOf(Items.SUSPICIOUS_STEW));
    }

    private static void eat(MinecraftClient mc) {
        mc.options.useKey.setPressed(true);
        // use the item directly, so chests and villagers are not opened
        if (!mc.player.isUsingItem()) mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
    }

    static void always(MinecraftClient mc) {
        if (Aura.RESPAWN.on && mc.player != null && mc.currentScreen instanceof DeathScreen) {
            mc.player.requestRespawn();
            mc.setScreen(null);
        }
        if (eating && (mc.player == null || mc.currentScreen != null)) stop(mc);
    }

    static void tick(MinecraftClient mc) {
        var inv = mc.player.getInventory();
        boolean hungry = mc.player.getHungerManager().getFoodLevel() <= 14;
        if (eating) {
            if (!Aura.EAT.on || !hungry || !edible(inv.getStack(inv.getSelectedSlot()))) stop(mc);
            else eat(mc);
        } else if (Aura.EAT.on && hungry) {
            for (int i = 0; i < 9; i++) {
                if (!edible(inv.getStack(i))) continue;
                oldSlot = inv.getSelectedSlot();
                inv.setSelectedSlot(i);
                eating = true;
                eat(mc);
                break;
            }
        }
    }

    private static void stop(MinecraftClient mc) {
        eating = false;
        mc.options.useKey.setPressed(false);
        if (mc.player != null) mc.player.getInventory().setSelectedSlot(oldSlot);
    }

    static void draw(DrawContext ctx, MinecraftClient mc) {
        var font = mc.textRenderer;
        int h = ctx.getScaledWindowHeight();
        if (Aura.EFFECTS.on) effects(ctx, mc);
        if (Aura.KEYS.on) {
            var o = mc.options;
            key(ctx, mc, o.forwardKey, "W", 26, h - 66, 20);
            key(ctx, mc, o.leftKey, "A", 4, h - 44, 20);
            key(ctx, mc, o.backKey, "S", 26, h - 44, 20);
            key(ctx, mc, o.rightKey, "D", 48, h - 44, 20);
            key(ctx, mc, o.jumpKey, "SPACE", 4, h - 22, 64);
        }
        if (Aura.TOTEMS.on) {
            int count = 0;
            var inv = mc.player.getInventory();
            for (int i = 0; i < inv.size(); i++) {
                if (inv.getStack(i).isOf(Items.TOTEM_OF_UNDYING)) count += inv.getStack(i).getCount();
            }
            int x = ctx.getScaledWindowWidth() / 2 + 100;
            ctx.drawItem(Items.TOTEM_OF_UNDYING.getDefaultStack(), x, h - 20);
            ctx.drawTextWithShadow(font, "x" + count, x + 18, h - 15, 0xFFFFFFFF);
        }
    }

    private static void effects(DrawContext ctx, MinecraftClient mc) {
        var list = mc.player.getStatusEffects().stream().filter(e -> e.shouldShowIcon()).toList();
        if (list.isEmpty()) return;
        String[] names = new String[list.size()], times = new String[list.size()];
        int w = 90;
        for (int i = 0; i < list.size(); i++) {
            var e = list.get(i);
            int s = e.getDuration() / 20;
            names[i] = e.getEffectType().value().getName().getString()
                    + (e.getAmplifier() > 0 ? " " + (e.getAmplifier() + 1) : "");
            times[i] = e.isInfinite() ? "∞" : String.format("%d:%02d", s / 60, s % 60);
            w = Math.max(w, Ui.width(names[i]) + Ui.width(times[i]) + 34);
        }
        Ui.round(ctx, 4, 4, w, 20 + list.size() * 14, 6, Ui.HUD_BG);
        Ui.text(ctx, "Эффекты", 12, 9, Ui.ACCENT);
        for (int i = 0; i < list.size(); i++) {
            int y = 22 + i * 14;
            ctx.fill(10, y + 1, 12, y + 10, 0xFF000000 | list.get(i).getEffectType().value().getColor());
            Ui.text(ctx, names[i], 17, y + 1, Ui.TEXT);
            int tw = Ui.width(times[i]);
            Ui.round(ctx, 4 + w - tw - 12, y - 1, tw + 8, 12, 4, Ui.CARD);
            Ui.text(ctx, times[i], 4 + w - tw - 8, y + 1, Ui.TEXT);
        }
    }

    private static void key(DrawContext ctx, MinecraftClient mc, KeyBinding k, String name, int x, int y, int w) {
        ctx.fill(x, y, x + w, y + 20, k.isPressed() ? 0xD0505AFF : 0xB0101018);
        ctx.drawCenteredTextWithShadow(mc.textRenderer, name, x + w / 2, y + 6, 0xFFFFFFFF);
    }
}
