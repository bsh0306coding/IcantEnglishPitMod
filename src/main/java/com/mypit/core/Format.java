package com.mypit.core;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class Format {
    private static final Map<String, String> EVENTS = new HashMap<>();

    static {
        String[][] names = {
                {"2x rewards", "보상 2배"}, {"all bounty", "전원 현상금"}, {"auction", "경매"}, {"beast", "비스트"},
                {"blockhead", "블록헤드"}, {"care package", "보급 상자"}, {"dragon egg", "드래곤 알"},
                {"giant cake", "대형 케이크"}, {"pizza", "피자"}, {"quick maths", "빠른 계산"}, {"raffle", "래플"},
                {"rage pit", "레이지 핏"}, {"robbery", "강도"}, {"spire", "스파이어"}, {"squads", "스쿼드"},
                {"team deathmatch", "팀 데스매치"}
        };
        for (String[] n : names) EVENTS.put(n[0], n[1]);
    }

    private Format() {}

    public static String eventName(String english) {
        String korean = EVENTS.get(english.toLowerCase(Locale.ROOT));
        return korean == null ? english : korean;
    }

    public static String duration(long ms) {
        long s = Math.max(0, ms) / 1000;
        if (s < 60) return s + "초";
        if (s < 3600) return (s / 60) + "분 " + (s % 60) + "초";
        return (s / 3600) + "시간 " + (s / 60 % 60) + "분";
    }

    public static String number(double value) {
        return String.format(Locale.ROOT, "%,d", Math.round(value));
    }

    public static String decimal(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }
}
