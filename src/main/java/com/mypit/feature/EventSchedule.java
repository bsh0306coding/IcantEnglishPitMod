package com.mypit.feature;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStreamReader;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** 공개 일정 파일을 10분마다 내려받는다. 내 정보는 보내지 않는다. */
public final class EventSchedule {
    private static final String ADDRESS = "https://raw.githubusercontent.com/BrookeAFK/brookeafk-api/main/events.js";
    private static final long REFRESH_MS = 600000L;
    private static final long RETRY_MS = 60000L;

    public static final class Entry {
        public final String name;
        public final long time;
        public final boolean major;

        Entry(String name, long time, boolean major) {
            this.name = name;
            this.time = time;
            this.major = major;
        }
    }

    private static volatile List<Entry> entries = Collections.emptyList();
    private static volatile boolean failed;
    private static volatile long nextFetch;

    private EventSchedule() {}

    public static boolean hasFailed() {
        return failed;
    }

    public static List<Entry> upcoming(int count, long now) {
        if (now >= nextFetch) {
            nextFetch = now + REFRESH_MS;
            Thread thread = new Thread(EventSchedule::fetch, "MyPit events");
            thread.setDaemon(true);
            thread.start();
        }
        List<Entry> result = new ArrayList<>();
        for (Entry entry : entries) {
            if (entry.time <= now) continue;
            result.add(entry);
            if (result.size() == count) break;
        }
        return result;
    }

    private static void fetch() {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(ADDRESS).openConnection();
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(10000);
            try (Reader reader = new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8)) {
                entries = parse(reader);
            }
            failed = false;
        } catch (Exception e) {
            failed = true;
            nextFetch = System.currentTimeMillis() + RETRY_MS;
            System.out.println("[MyPit] 이벤트 일정을 받지 못했습니다: " + e);
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    static List<Entry> parse(Reader reader) {
        JsonArray array = new JsonParser().parse(reader).getAsJsonArray();
        List<Entry> list = new ArrayList<>();
        for (JsonElement element : array) {
            JsonObject o = element.getAsJsonObject();
            if (!o.has("event") || !o.has("timestamp")) continue;
            boolean major = o.has("type") && "major".equals(o.get("type").getAsString());
            list.add(new Entry(o.get("event").getAsString(), o.get("timestamp").getAsLong(), major));
        }
        list.sort(Comparator.comparingLong(e -> e.time));
        return list;
    }
}
