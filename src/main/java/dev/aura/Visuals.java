package dev.aura;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.EntityHitResult;

class Visuals {
    static LivingEntity target;
    private static int keep, age;
    private static boolean wasOnGround = true;
    private static float shownHealth;

    private static LivingEntity attacked;
    private static float lastHealth, damage;
    private static int damageTime, hitTicks;

    static void register() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient() && entity instanceof LivingEntity e) {
                if (e != attacked || hitTicks == 0) lastHealth = e.getHealth();
                attacked = e;
                hitTicks = 15;
            }
            return ActionResult.PASS;
        });
    }

    static void tick(MinecraftClient mc) {
        age++;
        if (mc.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity e) {
            if (e != target) shownHealth = e.getHealth();
            target = e;
            keep = 60;
        } else if (keep > 0) keep--;
        if (target != null && (!target.isAlive() || keep == 0 || target.getEntityWorld() != mc.world)) target = null;

        var p = mc.player;
        if (hitTicks > 0 && attacked != null && attacked.getEntityWorld() == mc.world) {
            hitTicks--;
            float now = attacked.getHealth();
            if (now < lastHealth) {
                if (Aura.HIT.on) for (int i = 0; i < 20; i++) {
                    mc.world.addParticleClient(ParticleTypes.END_ROD, attacked.getX(),
                            attacked.getY() + attacked.getHeight() / 2, attacked.getZ(),
                            (Math.random() - 0.5) * 0.3, Math.random() * 0.2, (Math.random() - 0.5) * 0.3);
                }
                if (Aura.SOUND.on) p.playSound(net.minecraft.sound.SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.5f, 1.4f);
                damage = lastHealth - now;
                damageTime = 20;
                lastHealth = now;
            }
        }
        if (damageTime > 0) damageTime--;
        if (Aura.TARGET_ESP.on && target != null) {
            double a = age * 0.35, h = (Math.sin(age * 0.12) + 1) / 2 * target.getHeight();
            for (int i = 0; i < 2; i++) {
                double b = a + i * Math.PI;
                mc.world.addParticleClient(ParticleTypes.END_ROD,
                        target.getX() + Math.cos(b) * 0.7, target.getY() + h,
                        target.getZ() + Math.sin(b) * 0.7, 0, 0, 0);
            }
        }
        if (Aura.CIRCLES.on && wasOnGround && !p.isOnGround() && p.getVelocity().y > 0) {
            for (int i = 0; i < 32; i++) {
                double a = i * Math.PI / 16, x = Math.cos(a), z = Math.sin(a);
                mc.world.addParticleClient(ParticleTypes.END_ROD,
                        p.getX() + x * 0.4, p.getY() + 0.05, p.getZ() + z * 0.4, x * 0.08, 0, z * 0.08);
            }
        }
        wasOnGround = p.isOnGround();
        if (Aura.TRAILS.on && p.getVelocity().horizontalLengthSquared() > 0.005) {
            mc.world.addParticleClient(ParticleTypes.END_ROD, p.getX(), p.getY() + 0.1, p.getZ(), 0, 0, 0);
        }
    }

    static void draw(DrawContext ctx, MinecraftClient mc) {
        var font = mc.textRenderer;
        int cx = ctx.getScaledWindowWidth() / 2, cy = ctx.getScaledWindowHeight() / 2;
        if (Aura.DAMAGE.on && damageTime > 0) {
            ctx.drawTextWithShadow(font, String.format("-%.1f", damage), cx + 12, cy - 30 + damageTime, 0xFFFF5555);
        }
        if (Aura.TARGET_HUD.on && target != null) {
            int x = cx + 20, y = cy + 20;
            shownHealth += (target.getHealth() - shownHealth) * 0.1f;
            float part = Math.max(0, Math.min(1, shownHealth / target.getMaxHealth()));
            ctx.fill(x, y, x + 120, y + 38, 0xC0101018);
            ctx.fill(x, y, x + 2, y + 38, Aura.accent(0));
            ctx.drawTextWithShadow(font, font.trimToWidth(target.getName().getString(), 108), x + 8, y + 6, 0xFFFFFFFF);
            ctx.drawTextWithShadow(font, String.format("HP %.1f  A %d  %.1fm", target.getHealth(), target.getArmor(), mc.player.distanceTo(target)), x + 8, y + 18, 0xFFA0A0C0);
            ctx.fill(x + 8, y + 30, x + 112, y + 34, 0xFF303040);
            ctx.fill(x + 8, y + 30, x + 8 + (int) (104 * part), y + 34, Aura.accent(2));
        }
        if (Aura.ARMOR.on) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            int x = 6, y = cy - 40;
            for (EquipmentSlot slot : slots) {
                var stack = mc.player.getEquippedStack(slot);
                if (stack.isEmpty()) continue;
                ctx.fill(x - 2, y - 2, x + 46, y + 18, 0xB0101018);
                ctx.drawItem(stack, x, y);
                if (stack.isDamageable()) {
                    int left = 100 * (stack.getMaxDamage() - stack.getDamage()) / stack.getMaxDamage();
                    ctx.drawTextWithShadow(font, left + "%", x + 20, y + 4, 0xFFFFFFFF);
                }
                y += 22;
            }
        }
    }
}
