package dev.aura;

import dev.aura.mixin.HandledScreenAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.lwjgl.glfw.GLFW;

class Scroller {
    private static Slot last;

    static void tick(MinecraftClient mc) {
        boolean held = Aura.SCROLLER.on && mc.player != null
                && mc.currentScreen instanceof HandledScreen<?>
                && (Aura.down(mc, GLFW.GLFW_KEY_LEFT_SHIFT) || Aura.down(mc, GLFW.GLFW_KEY_RIGHT_SHIFT))
                && GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        if (!held) {
            last = null;
            return;
        }
        HandledScreen<?> screen = (HandledScreen<?>) mc.currentScreen;
        Slot slot = ((HandledScreenAccessor) screen).aura$getFocusedSlot();
        if (slot != null && slot != last && slot.hasStack()) {
            mc.interactionManager.clickSlot(screen.getScreenHandler().syncId, slot.id, 0,
                    SlotActionType.QUICK_MOVE, mc.player);
        }
        last = slot;
    }
}
