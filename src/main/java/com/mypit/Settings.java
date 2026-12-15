package com.mypit;

import com.mypit.core.PlayerLists;
import com.mypit.core.TradeItem;
import com.mypit.hud.Hud;
import com.mypit.hud.HudManager;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Properties;

/** config/mypit.properties 파일에 저장되는 설정. */
public final class Settings {
    public static boolean mentionSound = true;
    public static boolean tradeSound = true;
    public static boolean tradeCheck = true;
    public static boolean enemyAlert = true;
    public static boolean banNotice = true;
    public static boolean nameTagMark = true;
    public static final PlayerLists LISTS = new PlayerLists();
    public static TradeItem tradeItem = TradeItem.VILE;
    public static int tradeAmount = 0;

    private static File file;

    private Settings() {}

    static void init(File configDir) {
        file = new File(configDir, "mypit.properties");
    }

    static void load() {
        Properties p = new Properties();
        if (file != null && file.exists()) {
            try (InputStream in = new FileInputStream(file)) {
                p.load(in);
            } catch (IOException | IllegalArgumentException e) {
                System.out.println("[MyPit] 설정을 읽지 못해 기본값을 씁니다: " + e);
            }
        }
        mentionSound = bool(p, "mentionSound", mentionSound);
        tradeSound = bool(p, "tradeSound", tradeSound);
        tradeCheck = bool(p, "tradeCheck", tradeCheck);
        enemyAlert = bool(p, "enemyAlert", enemyAlert);
        banNotice = bool(p, "banNotice", banNotice);
        nameTagMark = bool(p, "nameTagMark", nameTagMark);
        LISTS.load(PlayerLists.Kind.FRIEND, p.getProperty("friends"));
        LISTS.load(PlayerLists.Kind.ENEMY, p.getProperty("enemies"));
        TradeItem item = TradeItem.fromKey(p.getProperty("tradeItem"));
        if (item != null) tradeItem = item;
        tradeAmount = (int) number(p, "tradeAmount", 0);
        for (Hud hud : HudManager.ALL) {
            hud.enabled = bool(p, hud.id + ".enabled", hud.enabled);
            hud.relX = clamp(number(p, hud.id + ".x", hud.relX), 0, 1);
            hud.relY = clamp(number(p, hud.id + ".y", hud.relY), 0, 1);
            hud.scale = clamp(number(p, hud.id + ".scale", hud.scale), Hud.MIN_SCALE, Hud.MAX_SCALE);
        }
        MyPit.STATS.load(p);
    }

    public static synchronized void save() {
        if (file == null) return;
        Properties p = new Properties();
        p.setProperty("mentionSound", String.valueOf(mentionSound));
        p.setProperty("tradeSound", String.valueOf(tradeSound));
        p.setProperty("tradeCheck", String.valueOf(tradeCheck));
        p.setProperty("enemyAlert", String.valueOf(enemyAlert));
        p.setProperty("banNotice", String.valueOf(banNotice));
        p.setProperty("nameTagMark", String.valueOf(nameTagMark));
        p.setProperty("friends", LISTS.save(PlayerLists.Kind.FRIEND));
        p.setProperty("enemies", LISTS.save(PlayerLists.Kind.ENEMY));
        p.setProperty("tradeItem", tradeItem.key);
        p.setProperty("tradeAmount", String.valueOf(tradeAmount));
        for (Hud hud : HudManager.ALL) {
            p.setProperty(hud.id + ".enabled", String.valueOf(hud.enabled));
            p.setProperty(hud.id + ".x", String.valueOf(hud.relX));
            p.setProperty(hud.id + ".y", String.valueOf(hud.relY));
            p.setProperty(hud.id + ".scale", String.valueOf(hud.scale));
        }
        MyPit.STATS.save(p);
        try (OutputStream out = new FileOutputStream(file)) {
            p.store(out, "MyPit");
        } catch (IOException e) {
            System.out.println("[MyPit] 설정 저장 실패: " + e);
        }
    }

    private static boolean bool(Properties p, String key, boolean fallback) {
        return Boolean.parseBoolean(p.getProperty(key, String.valueOf(fallback)));
    }

    private static float number(Properties p, String key, float fallback) {
        try {
            float value = Float.parseFloat(p.getProperty(key, String.valueOf(fallback)));
            return Float.isNaN(value) ? fallback : value;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
