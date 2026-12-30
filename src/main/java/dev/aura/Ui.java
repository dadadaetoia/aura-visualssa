package dev.aura;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Общий стиль Aura: цвета, скругления и шрифт. */
class Ui {
    static final int BG = 0xF00E141B, CARD = 0xFF19222C, CARD_OFF = 0xFF121921, HOVER = 0xFF22303D;
    static final int ACCENT = 0xFF2BB3A3, TEXT = 0xFFE8F1F2, DIM = 0xFF647482, HUD_BG = 0xD00E141B;
    private static final Style FONT = Style.EMPTY.withFont(new StyleSpriteSource.Font(Identifier.of("aura", "ui")));

    static Text t(String s) {
        return Text.literal(s).setStyle(FONT);
    }

    static int width(String s) {
        return MinecraftClient.getInstance().textRenderer.getWidth(t(s));
    }

    static void text(DrawContext ctx, String s, int x, int y, int color) {
        ctx.drawText(MinecraftClient.getInstance().textRenderer, t(s), x, y, color, false);
    }

    static void round(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        r = Math.min(r, Math.min(w, h) / 2);
        ctx.fill(x, y + r, x + w, y + h - r, color);
        for (int i = 0; i < r; i++) {
            double d = r - i - 0.5;
            int cut = (int) Math.round(r - Math.sqrt(r * r - d * d));
            ctx.fill(x + cut, y + i, x + w - cut, y + i + 1, color);
            ctx.fill(x + cut, y + h - i - 1, x + w - cut, y + h - i, color);
        }
    }

    static void toggle(DrawContext ctx, int x, int y, boolean on) {
        round(ctx, x, y, 20, 11, 5, on ? ACCENT : 0xFF2A3540);
        round(ctx, on ? x + 11 : x + 2, y + 2, 7, 7, 3, on ? 0xFFFFFFFF : DIM);
    }

    static void snow(DrawContext ctx, int w, int h) {
        long time = System.currentTimeMillis();
        for (int i = 0; i < 90; i++) {
            int y = (int) ((time * (12 + i % 5 * 5) / 1000 + i * 97L) % h);
            int x = Math.floorMod((int) (i * 137L + Math.sin(time / 1100.0 + i) * 7), w);
            ctx.fill(x, y, x + 1 + i % 7 / 6, y + 1 + i % 7 / 6, 0x90FFFFFF);
        }
    }
}
