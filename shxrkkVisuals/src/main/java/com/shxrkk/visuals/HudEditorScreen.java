package com.shxrkk.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class HudEditorScreen extends Screen {
    private static final String[] NAMES = {"Инфо", "Список", "Клавиши", "Броня", "Цель", "Инвентарь", "Зелья"};
    private int dragged = -1;
    private double grabX, grabY;

    public HudEditorScreen() { super(Text.literal("HUD")); }

    // x, y, ширина, высота
    private int[] box(int i) {
        int[] b = switch (i) {
            case 0 -> new int[]{2, 2, 130, 36};
            case 1 -> new int[]{width - 92, 2, 90, 232};
            case 2 -> new int[]{4, height - 84, 64, 78};
            case 3 -> new int[]{width / 2 + 95, height - 74, 42, 72};
            case 4 -> new int[]{width / 2 + 12, height / 2 + 12, 130, 34};
            case 6 -> new int[]{4, height / 2 - 60, 130, 80};
            default -> new int[]{width / 2 - 82, height - 118, 164, 56};
        };
        b[0] += HudLayout.x[i];
        b[1] += HudLayout.y[i];
        return b;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {}

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        for (int i = 0; i < NAMES.length; i++) {
            int[] b = box(i);
            ctx.drawBorder(b[0], b[1], b[2], b[3], Theme.color());
            ctx.drawTextWithShadow(textRenderer, NAMES[i], b[0] + 3, b[1] + 3, 0xFFFFFFFF);
        }
        ctx.drawCenteredTextWithShadow(textRenderer, "Тащи рамки мышкой, Esc — сохранить",
                width / 2, 20, 0xFFFFFF55);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (int i = NAMES.length - 1; i >= 0; i--) {
            int[] b = box(i);
            if (mouseX >= b[0] && mouseX < b[0] + b[2] && mouseY >= b[1] && mouseY < b[1] + b[3]) {
                dragged = i;
                grabX = mouseX - HudLayout.x[i];
                grabY = mouseY - HudLayout.y[i];
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (dragged < 0) return false;
        HudLayout.x[dragged] = (int) (mouseX - grabX);
        HudLayout.y[dragged] = (int) (mouseY - grabY);
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragged = -1;
        return true;
    }

    @Override
    public void close() {
        HudLayout.save();
        super.close();
    }

    @Override
    public boolean shouldPause() { return false; }
}
