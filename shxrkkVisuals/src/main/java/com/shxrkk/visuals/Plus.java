package com.shxrkk.visuals;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import java.util.*;

// Звуки, профили, уведомления и хотбар
public class Plus {
    public static final String[] SOUNDS = {"выкл", "щелчок", "удар", "звон", "пузырь"};
    private static final String[] FILES = {"", "click", "thump", "chime", "bubble"};
    public static final String[] PROFILES = {"ПвП", "Выживание", "Красота"};
    private static final String[] PRESETS = {
            // ПвП: всё для боя, без лишних украшений
            "M:WATERMARK M:ARRAY_LIST M:FPS M:KEYSTROKES M:ARMOR M:TARGET M:CROSSHAIR M:CPS M:POTIONS M:INVENTORY "
                    + "M:HITMARKER M:LOW_HP M:ITEM_COUNT M:DURABILITY M:PING M:DOWN_SWING "
                    + "P:ATTACK_CD P:ITEM_CD P:ARMOR_WARN P:TOTEMS P:REACH "
                    + "N:LOW_FIRE N:SHAKE N:VIGNETTE N:TOTEM X:COMBO X:ARROWS W:notify W:hotbar",
            // Выживание
            "M:WATERMARK M:FPS M:COORDS M:ARMOR M:TARGET M:INVENTORY M:POTIONS M:COMPASS M:DURABILITY M:PING "
                    + "S:FULLBRIGHT S:FOOD S:DAYTIME S:BLOCK S:MOBS X:DEATH X:SLOTS X:LIGHT X:NETHER X:ARROWS "
                    + "F:CLOCK F:BIOME N:LOW_FIRE P:ARMOR_WARN W:notify W:hotbar W:cape",
            // Красота: все эффекты
            "M:WATERMARK M:CROSSHAIR M:CHINA_HAT M:HIT_PARTICLES M:DOWN_SWING "
                    + "F:JUMP F:TRAIL F:TARGET_RING F:SNOW F:KILL F:HALO F:ORBS F:SLOT F:AURA F:STEPS F:HIT_FX "
                    + "F:FIREFLY F:WINGS F:PULSE F:SPIRAL F:MARK X:SPARKS X:STEPS_COLOR X:GLOW N:LOW_FIRE W:hotbar W:cape"};

    private record Note(String text, long time) {}
    private record Flag(String title, boolean on, Runnable flip) {}
    private static final List<Note> notes = new ArrayList<>();
    private static Map<String, Boolean> before;
    private static LivingEntity attacked;

    public static boolean notifications() { return Config.get("new:notify", 1) == 1; }
    public static boolean hotbar() { return Config.get("new:hotbar", 0) == 1; }
    public static boolean cape() { return Config.get("new:cape", 1) == 1; }
    public static void flip(String key, boolean on) { Config.set("new:" + key, on ? 0 : 1); }

    public static void cycleSound(String slot, int dir) {
        Config.set("snd:" + slot, Math.floorMod(Config.get("snd:" + slot, 0) + dir, SOUNDS.length));
        play(slot);
    }

    public static String sound(String slot) { return SOUNDS[Math.floorMod(Config.get("snd:" + slot, 0), SOUNDS.length)]; }

    public static void play(String slot) {
        int i = Math.floorMod(Config.get("snd:" + slot, 0), SOUNDS.length);
        if (i == 0) return;
        MinecraftClient.getInstance().getSoundManager().play(PositionedSoundInstance.master(
                SoundEvent.of(Identifier.of("shxrkkvisuals", FILES[i])), 1f, 1f));
    }

    // все переключатели клиента одним списком
    private static Map<String, Flag> flags() {
        Map<String, Flag> map = new LinkedHashMap<>();
        for (Module m : Module.values())
            if (!m.name().equals("AUTOSWAP"))
                map.put("M:" + m.name(), new Flag(m.title, m.enabled, () -> { m.enabled = !m.enabled; Module.save(); }));
        for (NoRender n : NoRender.values())
            map.put("N:" + n.name(), new Flag(n.title, n.on, () -> { n.on = !n.on; NoRender.save(); }));
        for (Fx f : Fx.values()) map.put("F:" + f.name(), new Flag(f.title, f.on(), f::toggle));
        for (PvpFx p : PvpFx.values()) map.put("P:" + p.name(), new Flag(p.title, p.on(), p::toggle));
        for (Survival s : Survival.values()) map.put("S:" + s.name(), new Flag(s.title, s.on(), s::toggle));
        for (Extra e : Extra.values()) map.put("X:" + e.name(), new Flag(e.title, e.on(), e::toggle));
        map.put("W:notify", new Flag("Уведомления", notifications(), () -> flip("notify", notifications())));
        map.put("W:hotbar", new Flag("Красивый хотбар", hotbar(), () -> flip("hotbar", hotbar())));
        map.put("W:cape", new Flag("Плащ", cape(), () -> flip("cape", cape())));
        for (Glass g : Glass.values()) map.put("G:" + g.name(), new Flag(g.title, g.on(), g::toggle));
        for (More x : More.values()) map.put("Q:" + x.name(), new Flag(x.title, x.on(), x::toggle));
        for (Duel d : Duel.values()) map.put("D:" + d.name(), new Flag(d.title, d.on(), d::toggle));
        return map;
    }

    public static int profile() { return Math.floorMod(Config.get("profile", 0), PROFILES.length); }

    public static void load(int index) {
        Config.set("profile", index);
        Set<String> on = new HashSet<>(Arrays.asList(Config.P.getProperty("full" + index, PRESETS[index]).split(" ")));
        flags().forEach((id, flag) -> { if (flag.on() != on.contains(id)) flag.flip().run(); });
        before = null;
        note("Профиль: " + PROFILES[index]);
    }

    public static void save() {
        List<String> on = new ArrayList<>();
        flags().forEach((id, flag) -> { if (flag.on()) on.add(id); });
        Config.P.setProperty("full" + profile(), String.join(" ", on));
        Config.save();
        note("Сохранено в «" + PROFILES[profile()] + "»");
    }

    private static void note(String text) {
        notes.add(new Note(text, System.currentTimeMillis()));
        while (notes.size() > 5) notes.remove(0);
    }

    public static void register() {
        KeyBinding next = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Следующий профиль", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "shxrkkVisuals"));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (next.wasPressed()) load((profile() + 1) % PROFILES.length);
            if (attacked != null && !attacked.isAlive()) { play("kill"); attacked = null; }
            if (mc.player == null || mc.player.age % 4 != 0) return;
            Map<String, Boolean> now = new HashMap<>();
            flags().forEach((id, flag) -> {
                now.put(id, flag.on());
                if (before != null && before.containsKey(id) && before.get(id) != flag.on())
                    note(flag.title() + (flag.on() ? " включено" : " выключено"));
            });
            before = now;
        });
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient && entity instanceof LivingEntity living) {
                attacked = living;
                play("hit");
            }
            return ActionResult.PASS;
        });
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof MenuScreen)
                ScreenMouseEvents.afterMouseClick(screen).register((s, x, y, button) -> play("menu"));
        });
        HudRenderCallback.EVENT.register((ctx, counter) -> hud(ctx));
    }

    private static void bar(DrawContext ctx, int x, int y, float part, int color, String text) {
        ctx.fill(x, y, x + 86, y + 9, 0xB0000000);
        ctx.fill(x + 1, y + 1, x + 1 + (int) (84 * Math.max(0f, Math.min(1f, part))), y + 8, color);
        ctx.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, text, x + 43, y + 1, 0xFFFFFFFF);
    }

    private static void hud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        var font = mc.textRenderer;

        if (hotbar()) {
            ctx.drawBorder(w / 2 - 93, h - 24, 186, 24, Theme.color());
            int slot = w / 2 - 92 + mc.player.getInventory().selectedSlot * 20;
            ctx.drawBorder(slot, h - 23, 24, 23, 0xFFFFFFFF);
            var p = mc.player;
            if (!p.isCreative() && !p.isSpectator()) {
                bar(ctx, w / 2 - 91, h - 40, p.getHealth() / p.getMaxHealth(), 0xFFE0404C,
                        (int) Math.ceil(p.getHealth() + p.getAbsorptionAmount()) + " HP");
                bar(ctx, w / 2 + 5, h - 40, p.getHungerManager().getFoodLevel() / 20f, 0xFFC98A32,
                        p.getHungerManager().getFoodLevel() + " еды");
                bar(ctx, w / 2 - 91, h - 51, p.getArmor() / 20f, 0xFF8FA3B8, p.getArmor() + " брони");
                if (p.getAir() < p.getMaxAir())
                    bar(ctx, w / 2 + 5, h - 51, (float) p.getAir() / p.getMaxAir(), 0xFF3FA9D8, "воздух");
            }
        }

        long time = System.currentTimeMillis();
        notes.removeIf(n -> time - n.time() > 2500);
        if (!notifications()) return;
        int y = h - 70;
        for (Note n : notes) {
            long age = time - n.time();
            float shown = Math.min(1f, Math.min(age / 200f, (2500 - age) / 200f));
            int width = font.getWidth(n.text()) + 12;
            int x = w - (int) (width * shown);
            ctx.fill(x, y, x + width, y + 16, 0xD0101018);
            ctx.fill(x, y, x + 2, y + 16, Theme.color());
            ctx.drawTextWithShadow(font, n.text(), x + 7, y + 4, 0xFFFFFFFF);
            y -= 19;
        }
    }
}
