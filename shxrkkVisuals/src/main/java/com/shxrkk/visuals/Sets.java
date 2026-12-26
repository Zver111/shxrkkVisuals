package com.shxrkk.visuals;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;

// Новогодние булавы и броня: выбранные текстуры копируются в наш ресурспак
public class Sets {
    public static final String[] MACES = {"Обычная", "Подарок", "Снеговик", "Пряничная звезда"};
    public static final String[] ARMOR = {"Обычная", "Санта", "Снеговик", "Пряник"};

    public static int mace() { return Math.floorMod(Config.get("mace", 0), MACES.length); }
    public static int armor() { return Math.floorMod(Config.get("armorset", 0), ARMOR.length); }

    public static void write(Path root) throws IOException {
        Path out = root.resolve("assets/minecraft/textures/item/mace.png");
        if (mace() == 0) Files.deleteIfExists(out);
        else copy("mace/m" + mace() + ".png", out);

        // обычную броню уже записал или удалил Skins, поэтому здесь только перекрываем
        if (armor() == 0) return;
        Path base = root.resolve("assets/minecraft/textures/entity/equipment");
        for (String mat : new String[]{"diamond", "netherite"}) {
            copy("armor/a" + armor() + ".png", base.resolve("humanoid/" + mat + ".png"));
            copy("armor/a" + armor() + "_legs.png", base.resolve("humanoid_leggings/" + mat + ".png"));
        }
    }

    private static void copy(String source, Path out) throws IOException {
        try (InputStream in = Sets.class.getResourceAsStream("/assets/shxrkkvisuals/" + source)) {
            if (in == null) throw new IOException("Нет текстуры " + source);
            Files.createDirectories(out.getParent());
            Files.copy(in, out, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
