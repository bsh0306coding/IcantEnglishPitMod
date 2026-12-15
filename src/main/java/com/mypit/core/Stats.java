package com.mypit.core;

import java.util.Properties;

/** 킬, 연속 킬, 미스틱, 경험치, 골드 기록. */
public final class Stats {
    private static final long SAME_DEATH_MS = 2000L;

    public int streak, bestStreak, kills, assists, deaths;
    public long xp;
    public double gold;
    private long startedAt;
    private long lastDeathAt = -SAME_DEATH_MS;

    /** 아래 세 값은 게임을 꺼도 저장된다. */
    public int totalKills, mysticDrops, killsSinceMystic;
    public boolean dirty;

    public void accept(PitChat chat, long now) {
        switch (chat.type) {
            case KILL:
                kills++;
                streak++;
                bestStreak = Math.max(bestStreak, streak);
                totalKills++;
                killsSinceMystic++;
                dirty = true;
                break;
            case ASSIST:
                assists++;
                break;
            case MYSTIC_DROP:
                mysticDrops++;
                killsSinceMystic = 0;
                dirty = true;
                break;
            case DEATH:
                // 죽음 알림이 두 줄로 와도 한 번만 센다.
                if (now - lastDeathAt >= SAME_DEATH_MS) deaths++;
                lastDeathAt = now;
                streak = 0;
                break;
            case RESPAWN:
                streak = 0;
                break;
            default:
                break;
        }
        xp += chat.xp;
        gold += chat.gold;
        if (startedAt == 0 && (chat.xp > 0 || chat.gold > 0 || chat.type == PitChat.Type.KILL)) startedAt = now;
    }

    public void leaveLobby() {
        streak = 0;
    }

    public void resetSession() {
        streak = bestStreak = kills = assists = deaths = 0;
        xp = 0;
        gold = 0;
        startedAt = 0;
    }

    public void resetMystic() {
        totalKills = mysticDrops = killsSinceMystic = 0;
        dirty = true;
    }

    public long elapsed(long now) {
        return startedAt == 0 ? 0 : Math.max(0, now - startedAt);
    }

    /** 시작 직후 숫자가 튀지 않도록 최소 3분으로 나눈다. */
    public double perHour(double amount, long now) {
        return startedAt == 0 ? 0 : amount * 3600000.0 / Math.max(180000L, elapsed(now));
    }

    public double killsPerDeath() {
        return kills / (double) Math.max(1, deaths);
    }

    public double killsPerMystic() {
        return mysticDrops == 0 ? 0 : totalKills / (double) mysticDrops;
    }

    public void save(Properties p) {
        p.setProperty("stats.totalKills", String.valueOf(totalKills));
        p.setProperty("stats.mysticDrops", String.valueOf(mysticDrops));
        p.setProperty("stats.killsSinceMystic", String.valueOf(killsSinceMystic));
        dirty = false;
    }

    public void load(Properties p) {
        totalKills = intOf(p, "stats.totalKills");
        mysticDrops = intOf(p, "stats.mysticDrops");
        killsSinceMystic = intOf(p, "stats.killsSinceMystic");
    }

    private static int intOf(Properties p, String key) {
        try {
            return Math.max(0, Integer.parseInt(p.getProperty(key, "0").trim()));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
