package dev.aura;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class AuraTitleScreen extends Screen {
    private static final String[] NAMES = {"Зима", "Ночь", "Закат"};
    private static final int[][] COLORS = {
            {0xFF2B4A7A, 0xFF9DB8D8, 0xFF5A7096, 0xFFEAF2FA},
            {0xFF05061A, 0xFF23285A, 0xFF151838, 0xFF39406E},
            {0xFF3A2058, 0xFFF09060, 0xFF70406A, 0xFF2C1C38}};
    private static int theme;

    AuraTitleScreen() {
        super(Text.literal("Aura"));
    }

    @Override
    protected void init() {
        int y = height / 2 - 40;
        button("Одиночная игра", 16, y, 120, () -> client.setScreen(new SelectWorldScreen(this)));
        button("Сетевая игра", 16, y + 24, 120, () -> client.setScreen(new MultiplayerScreen(this)));
        button("Настройки", 16, y + 48, 120, () -> client.setScreen(new OptionsScreen(this, client.options)));
        button("Выход", 16, y + 72, 120, () -> client.scheduleStop());
        for (int i = 0; i < NAMES.length; i++) {
            int t = i;
            button(NAMES[i], width / 2 - 92 + i * 62, height - 28, 60, () -> theme = t);
        }
    }

    private void button(String name, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(name), b -> action.run())
                .dimensions(x, y, w, 20).build());
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        int[] c = COLORS[theme];
        ctx.fillGradient(0, 0, width, height, c[0], c[1]);
        // mountains
        for (int x = 0; x < width; x += 2) {
            double d = Math.abs(x - width * 0.6) / width;
            int top = (int) (height * (0.3 + d * 0.9) + Math.sin(x * 0.05) * 6 + Math.sin(x * 0.17) * 3);
            ctx.fill(x, Math.min(top, height), x + 2, height, c[2]);
            int hill = (int) (height * 0.8 + Math.pow((x - width / 2.0) / width, 2) * height * 0.5);
            ctx.fill(x, hill, x + 2, height, c[3]);
        }
        long time = System.currentTimeMillis();
        for (int i = 0; i < 150; i++) {
            int speed = 20 + i % 5 * 8;
            int y = (int) ((time * speed / 1000 + i * 97L) % height);
            int x = Math.floorMod((int) (i * 137L + Math.sin(time / 900.0 + i) * 8), width);
            int size = 1 + i % 2;
            ctx.fill(x, y, x + size, y + size, 0xC0FFFFFF);
        }
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        ctx.drawTextWithShadow(textRenderer, client.getSession().getUsername(), 8, 8, 0xFFFFFFFF);
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(16f, height / 2f - 68);
        ctx.getMatrices().scale(2f, 2f);
        ctx.drawTextWithShadow(textRenderer, "Aura Visuals", 0, 0, Aura.accent(0));
        ctx.getMatrices().popMatrix();
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
