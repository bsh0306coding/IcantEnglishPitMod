package com.mypit.core;

import org.junit.Test;

import java.util.Properties;

import static org.junit.Assert.*;

public class CoreTest {
    private static PitChat.Type type(String s) { return PitChat.parse(s).type; }

    @Test public void readsKill() {
        PitChat c = PitChat.parse("§a§lKILL!§7 on §b[§e120§b] §7Steve §b+1,234XP §6+20.50g");
        assertEquals(PitChat.Type.KILL, c.type);
        assertEquals(1234, c.xp);
        assertEquals(20.5, c.gold, 1e-9);
        assertEquals(PitChat.Type.KILL, type("DOUBLE KILL! on [12] Alex +30XP +10.00g"));
    }

    @Test public void readsOtherNotices() {
        assertEquals(PitChat.Type.ASSIST, type("ASSIST! 35% on [80] Alex +10XP +4.00g"));
        assertEquals(PitChat.Type.DEATH, type("DEATH! by [120] Alex VIEW RECAP"));
        assertEquals(PitChat.Type.MYSTIC_DROP, type("MYSTIC ITEM! dropped from killing Alex!"));
        PitChat t = PitChat.parse("TRADE REQUEST! From [120] portis! [CLICK]");
        assertEquals(PitChat.Type.TRADE_REQUEST, t.type);
        assertEquals("portis", t.player);
        assertEquals("GusStationTruck", PitChat.parse("TRADE COMPLETE! with [83] GusStationTruck!").player);
    }

    @Test public void playersCannotFakeNotices() {
        assertEquals(PitChat.Type.PLAYER_CHAT, type("[120] Alex: KILL! on [1] Steve +999XP"));
        assertEquals(0, PitChat.parse("[120] Alex: KILL! +999XP +5g").xp);
        assertEquals(PitChat.Type.PLAYER_CHAT, type("[120] [MVP++] Alex: MYSTIC ITEM! dropped"));
    }

    @Test public void mentions() {
        assertTrue(PitChat.parse("[120] [MVP+] Alex: hey steve trade?").mentions("Steve"));
        assertFalse(PitChat.parse("[120] Alex: steven is here").mentions("Steve"));
        assertFalse(PitChat.parse("[120] Steve: I am Steve").mentions("Steve"));
        assertFalse(PitChat.parse("KILL! on [1] Steve +1XP").mentions("Steve"));
    }

    @Test public void statsFollowAGame() {
        Stats s = new Stats();
        PitChat kill = PitChat.parse("KILL! on [1] A +10XP +5.00g");
        for (int i = 0; i < 3; i++) s.accept(kill, 1000 + i);
        s.accept(PitChat.parse("MYSTIC ITEM! dropped from killing A!"), 1100);
        s.accept(kill, 1200);
        s.accept(PitChat.parse("DEATH! by [1] A"), 5000);
        s.accept(PitChat.parse("You died!"), 5100);
        assertEquals(0, s.streak);
        assertEquals(4, s.bestStreak);
        assertEquals(1, s.deaths);
        assertEquals(1, s.killsSinceMystic);
        assertEquals(4.0, s.killsPerMystic(), 1e-9);
        assertEquals(40, s.xp);
        assertEquals(800, s.perHour(s.xp, 5000), 1e-6);
        Properties p = new Properties();
        s.save(p);
        Stats again = new Stats();
        again.load(p);
        assertEquals(4, again.totalKills);
        assertEquals(1, again.mysticDrops);
        s.resetSession();
        assertEquals(4, s.totalKills);
        assertEquals(0, s.kills);
    }

    @Test public void cooldown() {
        Cooldown c = new Cooldown();
        c.shoot(0, 0);
        assertEquals(0, c.remaining(0));
        c.shoot(2, 0);
        c.arrowHit(1000);
        assertEquals(41000, c.remaining(1000));
        c.shoot(1, 2000);
        assertEquals(40000, c.remaining(2000));
        c.clear();
        assertEquals(0, c.remaining(2000));
    }

    @Test public void tradeItems() {
        assertEquals(TradeItem.VILE, TradeItem.fromItemName("§5Chunk of Vile"));
        assertEquals(TradeItem.PANTS, TradeItem.fromItemName("§cFresh Red Pants"));
        assertNull(TradeItem.fromItemName("Fresh Aqua Pants"));
        assertNull(TradeItem.fromItemName("Fake Chunk of Vile"));
        assertEquals(TradeItem.CACTUS, TradeItem.fromKey("CACTUS"));
        assertEquals(TradeItem.VILE, TradeItem.fromKey("바일"));
        assertNull(TradeItem.fromKey("dirt"));
    }

    @Test public void format() {
        assertEquals("59초", Format.duration(59999));
        assertEquals("5분 3초", Format.duration(303000));
        assertEquals("2시간 1분", Format.duration(7260000));
        assertEquals("보상 2배", Format.eventName("2x Rewards"));
        assertEquals("KOTH", Format.eventName("KOTH"));
        assertEquals("1,235", Format.number(1234.6));
    }

    @Test public void friendsAndEnemies() {
        PlayerLists l = new PlayerLists();
        assertTrue(l.toggle(PlayerLists.Kind.FRIEND, "Steve"));
        assertTrue(l.has(PlayerLists.Kind.FRIEND, "sTEVE"));
        assertTrue(l.toggle(PlayerLists.Kind.ENEMY, "steve"));
        assertFalse(l.has(PlayerLists.Kind.FRIEND, "Steve"));
        assertFalse(l.toggle(PlayerLists.Kind.ENEMY, "Steve"));
        l.load(PlayerLists.Kind.FRIEND, "Alex, bad name!,,Bob_1");
        assertEquals("Alex,Bob_1", l.save(PlayerLists.Kind.FRIEND));
    }

    private static java.util.List<String> p(String... names) { return java.util.Arrays.asList(names); }

    @Test public void banNotice() {
        String line = "A player has been removed from your game for hacking or abuse. Thanks for reporting it!";
        assertEquals(PitChat.Type.PLAYER_REMOVED, type("\u00A7c" + line));
        assertEquals(PitChat.Type.PLAYER_REMOVED, type("[WATCHDOG CHEAT DETECTION]\n" + line));
        assertEquals(PitChat.Type.PLAYER_CHAT, type("[120] Alex: " + line));

        BanWatcher w = new BanWatcher();
        w.joinLobby(0);
        assertNull(w.update(p("A", "B", "C"), 10000));
        // 알림보다 먼저 사라진 경우
        assertNull(w.update(p("A", "C"), 11000));
        w.notice(12000);
        assertNull(w.update(p("A", "C"), 12250));
        assertEquals(p("B"), w.update(p("A", "C"), 13600));
        assertNull(w.update(p("A", "C"), 13900));
        // 알림보다 늦게 사라진 경우
        w.notice(20000);
        assertNull(w.update(p("A"), 20500));
        assertEquals(p("C"), w.update(p("A"), 21500));
        // 오래전에 나간 사람은 후보가 아니다
        assertNull(w.update(p("A", "D"), 30000));
        assertNull(w.update(p("A"), 30250));
        w.notice(36000);
        assertEquals(p(), w.update(p("A"), 37500));
    }

    @Test public void banNoticeIgnoresLobbyChanges() {
        BanWatcher w = new BanWatcher();
        w.joinLobby(0);
        w.notice(5000);
        assertNull(w.update(p("A"), 9000));
        assertNull(w.update(p("A", "1", "2", "3", "4", "5", "6"), 10000));
        assertNull(w.update(p("A"), 10250));
        w.notice(10300);
        assertEquals(p(), w.update(p("A"), 11900));
    }
}
