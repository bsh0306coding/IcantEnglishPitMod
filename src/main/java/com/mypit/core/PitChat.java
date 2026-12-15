package com.mypit.core;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 더 핏 채팅 한 줄을 해석한다. 마인크래프트 코드에 의존하지 않아 따로 시험할 수 있다. */
public final class PitChat {
    public enum Type { KILL, ASSIST, DEATH, RESPAWN, MYSTIC_DROP, TRADE_REQUEST, TRADE_COMPLETE, PLAYER_REMOVED, PLAYER_CHAT, OTHER }

    private static final Pattern COLOR = Pattern.compile("§.");
    /** 서버 알림은 "KILL! on ..." 처럼 대문자 꼬리표와 느낌표로 시작한다. */
    private static final Pattern TAG = Pattern.compile("^([A-Z][A-Z0-9 ]*)!");
    private static final Pattern XP = Pattern.compile("\\+([0-9][0-9,]*)XP");
    private static final Pattern GOLD = Pattern.compile("\\+([0-9][0-9,]*(?:\\.[0-9]+)?)g");
    /** "[120] [MVP+] 이름: 내용" */
    private static final Pattern PLAYER = Pattern.compile("^(?:.*[\\s\\]])?([A-Za-z0-9_]{1,16}): (.*)$");
    private static final Pattern TRADE_FROM = Pattern.compile("([A-Za-z0-9_]{1,16})!");

    public final Type type;
    public final long xp;
    public final double gold;
    /** 채팅을 쓴 사람 또는 거래 상대. 없으면 빈 문자열. */
    public final String player;
    /** 일반 채팅의 내용. 없으면 빈 문자열. */
    public final String body;

    private PitChat(Type type, long xp, double gold, String player, String body) {
        this.type = type;
        this.xp = xp;
        this.gold = gold;
        this.player = player;
        this.body = body;
    }

    public static String stripColors(String text) {
        return text == null ? "" : COLOR.matcher(text).replaceAll("");
    }

    public static PitChat parse(String raw) {
        String line = stripColors(raw).trim();
        Matcher tagMatcher = TAG.matcher(line);
        if (tagMatcher.find()) {
            String tag = tagMatcher.group(1);
            long xp = sumXp(line);
            double gold = sumGold(line);
            String rest = line.substring(tagMatcher.end());
            if (tag.equals("KILL") || tag.endsWith(" KILL")) return new PitChat(Type.KILL, xp, gold, "", "");
            if (tag.equals("ASSIST")) return new PitChat(Type.ASSIST, xp, gold, "", "");
            if (tag.equals("DEATH")) return new PitChat(Type.DEATH, 0, 0, "", "");
            if (tag.equals("RESPAWNED")) return new PitChat(Type.RESPAWN, 0, 0, "", "");
            if (tag.equals("MYSTIC ITEM") && rest.contains("dropped")) {
                return new PitChat(Type.MYSTIC_DROP, xp, gold, "", "");
            }
            if (tag.equals("TRADE REQUEST")) return new PitChat(Type.TRADE_REQUEST, 0, 0, tradePartner(rest), "");
            if (tag.equals("TRADE COMPLETE")) return new PitChat(Type.TRADE_COMPLETE, 0, 0, tradePartner(rest), "");
            return new PitChat(Type.OTHER, xp, gold, "", "");
        }
        for (String part : line.split("\n")) {
            if (part.trim().startsWith("A player has been removed from your ")) {
                return new PitChat(Type.PLAYER_REMOVED, 0, 0, "", "");
            }
        }
        if (line.startsWith("You died!")) return new PitChat(Type.DEATH, 0, 0, "", "");

        int colon = line.indexOf(": ");
        if (colon > 0) {
            Matcher m = PLAYER.matcher(line.substring(0, colon) + ": ");
            if (m.matches()) return new PitChat(Type.PLAYER_CHAT, 0, 0, m.group(1), line.substring(colon + 2));
        }
        return new PitChat(Type.OTHER, 0, 0, "", "");
    }

    /** 다른 사람이 일반 채팅에서 내 이름을 (단어 전체로) 불렀는지. */
    public boolean mentions(String myName) {
        if (type != Type.PLAYER_CHAT || myName == null || myName.isEmpty()) return false;
        if (player.equalsIgnoreCase(myName)) return false;
        String name = Pattern.quote(myName.toLowerCase(Locale.ROOT));
        return Pattern.compile("(?<![a-z0-9_])" + name + "(?![a-z0-9_])")
                .matcher(body.toLowerCase(Locale.ROOT)).find();
    }

    private static String tradePartner(String rest) {
        Matcher m = TRADE_FROM.matcher(rest);
        return m.find() ? m.group(1) : "";
    }

    private static long sumXp(String line) {
        long total = 0;
        Matcher m = XP.matcher(line);
        while (m.find()) total += Long.parseLong(m.group(1).replace(",", ""));
        return total;
    }

    private static double sumGold(String line) {
        double total = 0;
        Matcher m = GOLD.matcher(line);
        while (m.find()) total += Double.parseDouble(m.group(1).replace(",", ""));
        return total;
    }
}
