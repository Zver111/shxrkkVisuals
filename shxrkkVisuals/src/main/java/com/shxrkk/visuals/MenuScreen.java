package com.shxrkk.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    public MenuScreen() { super(Text.literal("shxrkkVisuals")); }

    @Override
    protected void init() {
        Module[] mods = Module.values();
        for (int i = 0; i < mods.length; i++) {
            Module m = mods[i];
            int x = width / 2 - 155 + (i % 2) * 160;
            int y = height / 2 - 100 + (i / 2) * 22;
            addDrawableChild(ButtonWidget.builder(label(m), b -> {
                m.enabled = !m.enabled;
                b.setMessage(label(m));
                Module.save();
            }).dimensions(x, y, 150, 20).build());
        }
        for (int i = 0; i < Skins.NAMES.length; i++) skinButton(i);
    }

    private boolean texturesChanged;

    private void skinButton(int i) {
        int x = width / 2 - 155 + (i % 2) * 160;
        int y = height / 2 + 14 + (i / 2) * 22;
        addDrawableChild(ButtonWidget.builder(skinLabel(i), btn -> {
            Skins.choice[i] = (Skins.choice[i] + 1) % Skins.COLORS.length;
            if (i < 6) texturesChanged = true;
            btn.setMessage(skinLabel(i));
            Skins.save();
        }).dimensions(x, y, 150, 20).build());
    }

    private Text skinLabel(int i) {
        return Text.literal(Skins.NAMES[i] + ": " + Skins.COLORS[Skins.choice[i]]);
    }

    @Override
    public void close() {
        super.close();
        if (texturesChanged) Skins.apply();
    }

    private Text label(Module m) {
        return Text.literal(m.title + ": " + (m.enabled ? "§aON" : "§cOFF"));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 114, 0xFF55FFFF);
    }

    @Override
    public boolean shouldPause() { return false; }
}
