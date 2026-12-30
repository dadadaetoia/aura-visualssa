package dev.aura;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;

class Reconnect {
    private static ServerInfo last;
    private static int wait;

    static void tick(MinecraftClient mc) {
        if (mc.getCurrentServerEntry() != null) last = mc.getCurrentServerEntry();
        if (!Aura.RECONNECT.on || last == null || !(mc.currentScreen instanceof DisconnectedScreen)) {
            wait = 0;
            return;
        }
        if (++wait >= 100) {
            wait = 0;
            ConnectScreen.connect(new TitleScreen(), mc, ServerAddress.parse(last.address), last, false, null);
        }
    }
}
