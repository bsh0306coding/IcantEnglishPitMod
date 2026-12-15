package com.mypit.core;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/** 친구와 적 목록. 한 사람은 둘 중 한 곳에만 들어간다. */
public final class PlayerLists {
    public enum Kind { FRIEND, ENEMY }

    private static final Pattern NAME = Pattern.compile("[A-Za-z0-9_]{1,16}");
    private final Map<String, String> friends = new LinkedHashMap<>();
    private final Map<String, String> enemies = new LinkedHashMap<>();

    public static boolean isValidName(String name) {
        return name != null && NAME.matcher(name).matches();
    }

    private static String key(String name) {
        return name.toLowerCase(Locale.ROOT);
    }

    private Map<String, String> map(Kind kind) {
        return kind == Kind.FRIEND ? friends : enemies;
    }

    /** 없으면 넣고 있으면 뺀다. 넣었으면 true. */
    public synchronized boolean toggle(Kind kind, String name) {
        if (map(kind).remove(key(name)) != null) return false;
        add(kind, name);
        return true;
    }

    public synchronized void add(Kind kind, String name) {
        if (!isValidName(name)) return;
        map(kind == Kind.FRIEND ? Kind.ENEMY : Kind.FRIEND).remove(key(name));
        map(kind).put(key(name), name);
    }

    public synchronized boolean has(Kind kind, String name) {
        return name != null && map(kind).containsKey(key(name));
    }

    public synchronized List<String> names(Kind kind) {
        return new ArrayList<>(map(kind).values());
    }

    public String save(Kind kind) {
        return String.join(",", names(kind));
    }

    public void load(Kind kind, String saved) {
        if (saved == null) return;
        for (String name : saved.split(",")) add(kind, name.trim());
    }
}
