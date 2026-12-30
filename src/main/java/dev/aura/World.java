package dev.aura;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

class World {
    private static int age;
    private static boolean weatherChanged;
    private static float oldRain;

    static void tick(MinecraftClient mc) {
        age++;
        if (Aura.NIGHT.on || Aura.SUNSET.on) {
            mc.world.setTime(mc.world.getTime(), Aura.NIGHT.on ? 18000L : 12500L, false);
        }
        if (Aura.CLEAR.on || Aura.RAIN.on) {
            if (!weatherChanged) oldRain = mc.world.getRainGradient(1f);
            weatherChanged = true;
            mc.world.setRainGradient(Aura.RAIN.on ? 1f : 0f);
            mc.world.setThunderGradient(0f);
        } else if (weatherChanged) {
            mc.world.setRainGradient(oldRain);
            weatherChanged = false;
        }
        if (Aura.WINTER.on) snow(mc);
        if (Aura.TRAJECTORY.on && age % 4 == 0) trajectory(mc);
    }

    private static void snow(MinecraftClient mc) {
        var p = mc.player;
        for (int i = 0; i < 12; i++) {
            double x = p.getX() + (Math.random() - 0.5) * 24;
            double y = p.getY() + 2 + Math.random() * 6;
            double z = p.getZ() + (Math.random() - 0.5) * 24;
            if (!mc.world.isSkyVisible(net.minecraft.util.math.BlockPos.ofFloored(x, y, z))) continue;
            mc.world.addParticleClient(net.minecraft.particle.ParticleTypes.SNOWFLAKE, x, y, z, 0, -0.05, 0);
        }
    }

    private static void trajectory(MinecraftClient mc) {
        var p = mc.player;
        var main = p.getMainHandStack();
        var off = p.getOffHandStack();
        boolean trident = main.isOf(Items.TRIDENT) || off.isOf(Items.TRIDENT);
        if (!trident && !main.isOf(Items.ENDER_PEARL) && !off.isOf(Items.ENDER_PEARL)) return;
        double gravity = trident ? 0.05 : 0.03;
        Vec3d pos = p.getEyePos().add(0, -0.1, 0);
        Vec3d vel = p.getRotationVec(1f).multiply(trident ? 2.5 : 1.5);
        Vec3d move = p.getVelocity();
        vel = vel.add(move.x, p.isOnGround() ? 0 : move.y, move.z);
        var dot = new DustParticleEffect(0x50C8FF, 0.7f);
        for (int i = 0; i < 100; i++) {
            if (!trident) vel = vel.add(0, -gravity, 0).multiply(0.99);
            Vec3d next = pos.add(vel);
            if (trident) vel = vel.multiply(0.99).add(0, -gravity, 0);
            var hit = mc.world.raycast(new RaycastContext(pos, next,
                    RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, p));
            if (hit.getType() != HitResult.Type.MISS) {
                Vec3d end = hit.getPos();
                for (int k = 0; k < 12; k++) {
                    double a = k * Math.PI / 6;
                    mc.world.addParticleClient(dot, end.x + Math.cos(a) * 0.4, end.y + 0.1,
                            end.z + Math.sin(a) * 0.4, 0, 0, 0);
                }
                return;
            }
            if (i > 1) mc.world.addParticleClient(dot, next.x, next.y, next.z, 0, 0, 0);
            pos = next;
        }
    }
}
