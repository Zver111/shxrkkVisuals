package com.shxrkk.visuals;

public enum PvpFx {
    ATTACK_CD("Кулдаун удара"), ITEM_CD("Кулдаун предметов"), ARMOR_WARN("Броня ломается"),
    TOTEMS("Счётчик тотемов"), REACH("Дистанция удара");

    public final String title;
    PvpFx(String title) { this.title = title; }
    public boolean on() { return Config.get("pvp:" + name(), 1) == 1; }
    public void toggle() { Config.set("pvp:" + name(), on() ? 0 : 1); }
}
