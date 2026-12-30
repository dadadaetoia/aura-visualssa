package dev.aura;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class MenuScreen extends Screen {
    private static final int W = 390, H = 250, CW = 182, CH = 24, STEP = 28, TOP = 40;
    private static final String[] TABS = {"Визуал", "HUD", "Утилиты"};
    private static int tab;
    private int scroll;
    private Module binding;

    MenuScreen() {
        super(Text.literal("Aura"));
    }

    private static int tabOf(Module m) {
        for (Module h : new Module[]{Aura.HUD, Aura.TARGET_HUD, Aura.ARMOR, Aura.KEYS, Aura.EFFECTS, Aura.TOTEMS,
                Aura.SATURATION, Aura.HOTKEYS, Aura.COOLDOWNS, Aura.POSITION}) if (h == m) return 1;
        for (Module u : new Module[]{Aura.EAT, Aura.RESPAWN, Aura.SCROLLER, Aura.RECONNECT, Aura.ZOOM,
                Aura.DEATH, Aura.LEAVE, Aura.STREAMER}) if (u == m) return 2;
        return 0;
    }

    private static List<Module> list() {
        List<Module> out = new ArrayList<>();
        for (Module m : Aura.MODULES) if (tabOf(m) == tab) out.add(m);
        return out;
    }

    private float scale() {
        return Math.min(1f, Math.min((width - 12f) / W, (height - 12f) / H));
    }

    private double localX(double x) {
        return (x - width / 2.0) / scale() + W / 2.0;
    }

    private double localY(double y) {
        return (y - height / 2.0) / scale() + H / 2.0;
    }

    private int maxScroll() {
        return Math.max(0, (list().size() + 1) / 2 * STEP - (H - TOP - 8));
    }

    private static int tabX(int i) {
        int x = 76;
        for (int k = 0; k < i; k++) x += Ui.width(TABS[k]) + 20;
        return x;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        if (Aura.WINTER.on) Ui.snow(ctx, width, height);
        float s = scale();
        int mx = (int) localX(mouseX), my = (int) localY(mouseY);
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(width / 2f, height / 2f);
        ctx.getMatrices().scale(s, s);
        ctx.getMatrices().translate(-W / 2f, -H / 2f);

        Ui.round(ctx, 0, 0, W, H, 10, Ui.BG);
        Ui.text(ctx, "aura", 14, 15, Ui.ACCENT);
        for (int i = 0; i < TABS.length; i++) {
            int x = tabX(i);
            if (i == tab) Ui.round(ctx, x - 8, 10, Ui.width(TABS[i]) + 16, 19, 9, Ui.CARD);
            Ui.text(ctx, TABS[i], x, 15, i == tab ? Ui.TEXT : Ui.DIM);
        }

        ctx.enableScissor(0, TOP, W, H - 8);
        List<Module> list = list();
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int x = 10 + i % 2 * (CW + 6), y = TOP + i / 2 * STEP - scroll;
            boolean hover = mx >= x && mx < x + CW && my >= y && my < y + CH && my >= TOP && my < H - 8;
            Ui.round(ctx, x, y, CW, CH, 6, hover ? Ui.HOVER : m.on ? Ui.CARD : Ui.CARD_OFF);
            Ui.text(ctx, m.name, x + 10, y + 8, m.on ? Ui.TEXT : Ui.DIM);
            String key = binding == m ? "..." : m.key > 0 ? Aura.keyName(m.key) : "";
            Ui.text(ctx, key, x + CW - 34 - Ui.width(key), y + 8, Ui.DIM);
            Ui.toggle(ctx, x + CW - 28, y + 6, m.on);
        }
        ctx.disableScissor();
        ctx.getMatrices().popMatrix();

        String hint = "ЛКМ включить, ПКМ назначить клавишу";
        Ui.text(ctx, hint, (width - Ui.width(hint)) / 2, (int) (height / 2f + H * s / 2 + 3), Ui.DIM);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double x = localX(click.x()), y = localY(click.y());
        for (int i = 0; i < TABS.length; i++) {
            if (y >= 10 && y < 29 && x >= tabX(i) - 8 && x < tabX(i) + Ui.width(TABS[i]) + 8) {
                tab = i;
                scroll = 0;
                binding = null;
                return true;
            }
        }
        if (y < TOP || y >= H - 8) return false;
        List<Module> list = list();
        for (int i = 0; i < list.size(); i++) {
            int cx = 10 + i % 2 * (CW + 6), cy = TOP + i / 2 * STEP - scroll;
            if (x >= cx && x < cx + CW && y >= cy && y < cy + CH) {
                if (click.button() == 0) Aura.toggle(list.get(i));
                else if (click.button() == 1) binding = list.get(i);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) (vertical * STEP)));
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (binding != null) {
            int key = input.key();
            binding.key = key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_DELETE ? 0 : key;
            binding.wasDown = true;
            binding = null;
            Aura.save();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
