package com.shxrkk.visuals;

import net.minecraft.client.gui.DrawContext;

// «Жидкое стекло»: скруглённые полупрозрачные панели с бликом и светлой кромкой
public class Ui {
    public static void glass(DrawContext ctx, int x, int y, int w, int h, int color) {
        if (w <= 0 || h <= 0) return;
        int r = Math.min(7, Math.min(w, h) / 2);
        for (int row = 0; row < h; row++) {
            int edge = Math.min(row, h - 1 - row);
            int inset = 0;
            if (edge < r) {
                double d = r - edge - 0.5;
                inset = (int) Math.round(r - Math.sqrt(Math.max(0, r * r - d * d)));
            }
            int left = x + inset, right = x + w - inset, py = y + row;
            ctx.fill(left, py, right, py + 1, color);
            if (h < 14) continue;
            if (row == 0 || row == h - 1) ctx.fill(left, py, right, py + 1, 0x1CFFFFFF);
            else {
                ctx.fill(left, py, left + 1, py + 1, 0x14FFFFFF);
                ctx.fill(right - 1, py, right, py + 1, 0x14FFFFFF);
            }
        }
    }

    // парящие светящиеся кристаллы вокруг меню
    public static void shine(DrawContext ctx, int x, int y, int w, int h, int mouseX, int mouseY) {
        double time = System.currentTimeMillis() % 1_000_000 / 900.0;
        int[][] spots = {{x - 34, y + 30}, {x + w + 30, y + h / 2}, {x - 26, y + h - 40}, {x + w + 24, y + 24}};
        for (int i = 0; i < spots.length; i++) {
            int cx = spots[i][0], cy = spots[i][1] + (int) (Math.sin(time + i * 1.7) * 6);
            for (int r = 30; r > 6; r -= 4)
                for (int dy = -r; dy <= r; dy += 2) {
                    int dx = (int) Math.sqrt(r * r - dy * dy);
                    ctx.fill(cx - dx, cy + dy, cx + dx, cy + dy + 2, 0x07000000 | Theme.color() & 0xFFFFFF);
                }
            ctx.getMatrices().push();
            ctx.getMatrices().translate(cx - 16, cy - 16, 0);
            ctx.getMatrices().scale(2f, 2f, 1f);
            ctx.drawItem(new net.minecraft.item.ItemStack(net.minecraft.item.Items.AMETHYST_SHARD), 0, 0);
            ctx.getMatrices().pop();
        }
    }
}
