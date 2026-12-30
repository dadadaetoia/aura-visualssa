package dev.aura;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.StatsScreen;
import net.minecraft.client.gui.screen.advancement.AdvancementsScreen;
import net.minecraft.client.gui.screen.option.KeybindsScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.input.MouseInput;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;

public class PauseScreen extends Screen {
    private static final int W = 220, H = 24, GAP = 5;
    private final Screen vanilla;

    PauseScreen(Screen vanilla) {
        super(Text.literal("Aura"));
        this.vanilla = vanilla;
    }

    // {x, y, ширина}: одна широкая, две пары, две широкие
    private int[][] layout() {
        int x = width / 2 - W / 2, y = height / 2 - (5 * H + 4 * GAP) / 2, half = (W - GAP) / 2, s = H + GAP;
        return new int[][]{{x, y, W},
                {x, y + s, half}, {x + half + GAP, y + s, W - half - GAP},
                {x, y + 2 * s, half}, {x + half + GAP, y + 2 * s, W - half - GAP},
                {x, y + 3 * s, W}, {x, y + 4 * s, W}};
    }

    private String[] labels() {
        return new String[]{"Вернуться к игре", "Достижения", "Статистика", "Настройки", "Управление",
                "Визуалы Aura", client.isInSingleplayer() ? "Сохранить и выйти" : "Отключиться"};
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        if (Aura.WINTER.on) Ui.snow(ctx, width, height);
        int[][] b = layout();
        String[] names = labels();
        for (int i = 0; i < b.length; i++) {
            boolean hover = mx >= b[i][0] && mx < b[i][0] + b[i][2] && my >= b[i][1] && my < b[i][1] + H;
            int color = i == 0 ? (hover ? 0xFF35CBB9 : Ui.ACCENT) : hover ? Ui.HOVER : Ui.BG;
            Ui.round(ctx, b[i][0], b[i][1], b[i][2], H, 8, color);
            Ui.text(ctx, names[i], b[i][0] + (b[i][2] - Ui.width(names[i])) / 2, b[i][1] + 8, Ui.TEXT);
        }
        Ui.text(ctx, "Aura Visuals 1.21.11", 8, height - 16, Ui.TEXT);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0) return false;
        int[][] b = layout();
        for (int i = 0; i < b.length; i++) {
            if (click.x() < b[i][0] || click.x() >= b[i][0] + b[i][2] || click.y() < b[i][1] || click.y() >= b[i][1] + H) continue;
            switch (i) {
                case 0 -> close();
                case 1 -> client.setScreen(new AdvancementsScreen(client.getNetworkHandler().getAdvancementHandler()));
                case 2 -> client.setScreen(new StatsScreen(this, client.player.getStatHandler()));
                case 3 -> client.setScreen(new OptionsScreen(this, client.options));
                case 4 -> client.setScreen(new KeybindsScreen(this, client.options));
                case 5 -> client.setScreen(new MenuScreen());
                default -> leave();
            }
            return true;
        }
        return false;
    }

    // нажимаем обычную кнопку выхода ванильного меню, чтобы мир сохранился штатно
    private void leave() {
        for (var child : vanilla.children()) {
            if (!(child instanceof ButtonWidget w)) continue;
            if (!(w.getMessage().getContent() instanceof TranslatableTextContent t)) continue;
            if (!t.getKey().equals("menu.returnToMenu") && !t.getKey().equals("menu.disconnect")) continue;
            w.mouseClicked(new Click(w.getX() + 1, w.getY() + 1, new MouseInput(0, 0)), false);
            return;
        }
        client.setScreen(vanilla);
    }
}
