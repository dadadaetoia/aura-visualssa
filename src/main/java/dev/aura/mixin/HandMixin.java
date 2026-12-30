package dev.aura.mixin;

import dev.aura.Aura;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HandMixin {
    @Inject(method = "applySwingOffset", at = @At("TAIL"), require = 0)
    private void aura$swing(MatrixStack matrices, Arm arm, float progress, CallbackInfo ci) {
        if (!Aura.HANDS.on) return;
        float wave = MathHelper.sin(progress * MathHelper.PI);
        int side = arm == Arm.RIGHT ? 1 : -1;
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * wave * 45f));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-wave * 60f));
    }
}
