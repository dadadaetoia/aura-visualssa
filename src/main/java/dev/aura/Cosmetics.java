package dev.aura;

import java.util.HashSet;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.DustParticleEffect;

class Cosmetics {
    private static int age;

    static void tick(MinecraftClient mc) {
        if (++age % 4 != 0) return;
        var dot = new DustParticleEffect(Aura.accent(0) & 0xFFFFFF, 0.5f);
        if (Aura.CHINA.on && !mc.options.getPerspective().isFirstPerson()) {
            var p = mc.player;
            double top = p.getY() + p.getHeight() + 0.35;
            for (int ring = 1; ring <= 3; ring++) {
                for (int i = 0; i < ring * 8; i++) {
                    double a = i * Math.PI * 2 / (ring * 8), r = ring * 0.2;
                    mc.world.addParticleClient(dot, p.getX() + Math.cos(a) * r, top - ring * 0.09,
                            p.getZ() + Math.sin(a) * r, 0, 0, 0);
                }
            }
        }
        if (!Aura.BOXES.on) return;
        for (var e : mc.world.getEntities()) {
            if (e == mc.player || !(e instanceof LivingEntity) || e.isInvisible() || mc.player.distanceTo(e) > 16) continue;
            var b = e.getBoundingBox();
            for (int i = 0; i <= 4; i++) {
                double t = i / 4.0;
                double x = b.minX + (b.maxX - b.minX) * t, z = b.minZ + (b.maxZ - b.minZ) * t;
                double y = b.minY + (b.maxY - b.minY) * t;
                for (double yy : new double[]{b.minY, b.maxY}) {
                    mc.world.addParticleClient(dot, x, yy, b.minZ, 0, 0, 0);
                    mc.world.addParticleClient(dot, x, yy, b.maxZ, 0, 0, 0);
                    mc.world.addParticleClient(dot, b.minX, yy, z, 0, 0, 0);
                    mc.world.addParticleClient(dot, b.maxX, yy, z, 0, 0, 0);
                }
                for (double xx : new double[]{b.minX, b.maxX}) {
                    mc.world.addParticleClient(dot, xx, y, b.minZ, 0, 0, 0);
                    mc.world.addParticleClient(dot, xx, y, b.maxZ, 0, 0, 0);
                }
            }
        }
    }

    static void draw(DrawContext ctx, MinecraftClient mc) {
        var font = mc.textRenderer;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        if (Aura.POSITION.on && !Aura.STREAMER.on) {
            var p = mc.player;
            String s = String.format("XYZ %.1f %.1f %.1f  %s", p.getX(), p.getY(), p.getZ(),
                    p.getHorizontalFacing().asString());
            ctx.drawTextWithShadow(font, s, w - font.getWidth(s) - 4, h - 12, 0xFFFFFFFF);
        }
        if (Aura.COOLDOWNS.on) {
            var inv = mc.player.getInventory();
            var seen = new HashSet<>();
            int y = h / 2 + 50;
            for (int i = 0; i < inv.size(); i++) {
                var stack = inv.getStack(i);
                if (stack.isEmpty() || !seen.add(stack.getItem())) continue;
                float left = mc.player.getItemCooldownManager().getCooldownProgress(stack, 0f);
                if (left <= 0) continue;
                ctx.drawItem(stack, 6, y);
                ctx.drawTextWithShadow(font, (int) Math.ceil(left * 100) + "%", 26, y + 4, 0xFFFFFFFF);
                y += 18;
            }
        }
    }
}
