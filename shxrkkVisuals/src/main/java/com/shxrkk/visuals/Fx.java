package com.shxrkk.visuals;

public enum Fx {
    JUMP("Кольца прыжка"), TRAIL("Шлейф"), TARGET_RING("Кольцо цели"), SNOW("Снежинки"),
    KILL("Эффект убийства"), HALO("Нимб (F5)"), ORBS("Орбиты (F5)"), SPEED("Скорость"),
    CLOCK("Часы"), BIOME("Биом"), SESSION("Время в игре"), SLOT("Подсветка слота");

    public final String title;
    Fx(String title) { this.title = title; }
    public boolean on() { return Config.get("fx:" + name(), 0) == 1; }
    public void toggle() { Config.set("fx:" + name(), on() ? 0 : 1); }
}
