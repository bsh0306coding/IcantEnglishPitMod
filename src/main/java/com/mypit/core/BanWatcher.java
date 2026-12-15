package com.mypit.core;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * "플레이어가 제거되었습니다" 알림과 비슷한 때에 로비에서 사라진 사람을 찾는다.
 * 우연히 같은 때에 나간 사람일 수도 있으므로 결과는 추정이다.
 */
public final class BanWatcher {
    private static final long GRACE_MS = 10000L;
    private static final long BEFORE_MS = 3000L;
    private static final long AFTER_MS = 1500L;
    /** 한꺼번에 이보다 많이 사라지면 로비가 바뀐 것으로 본다. */
    private static final int TOO_MANY = 5;

    private final Map<String, Long> left = new LinkedHashMap<>();
    private Set<String> previous = Collections.emptySet();
    private long readyAt;
    private long noticeAt = -1;

    public void joinLobby(long now) {
        left.clear();
        previous = Collections.emptySet();
        readyAt = now + GRACE_MS;
        noticeAt = -1;
    }

    /** 게임 채팅에 제거 알림이 떴을 때. */
    public void notice(long now) {
        if (now >= readyAt) noticeAt = now;
    }

    /** 지금 로비에 있는 사람들을 알려 준다. 판단이 끝나면 이름 목록을, 아니면 null을 돌려준다. */
    public List<String> update(Collection<String> players, long now) {
        Set<String> current = new HashSet<>(players);
        if (now >= readyAt) {
            List<String> gone = new ArrayList<>();
            for (String name : previous) if (!current.contains(name)) gone.add(name);
            if (gone.size() <= TOO_MANY) for (String name : gone) left.put(name, now);
        }
        previous = current;
        left.values().removeIf(time -> now - time > BEFORE_MS + AFTER_MS);

        if (noticeAt < 0 || now - noticeAt < AFTER_MS) return null;
        List<String> result = new ArrayList<>();
        for (Map.Entry<String, Long> e : left.entrySet()) {
            if (e.getValue() >= noticeAt - BEFORE_MS && !current.contains(e.getKey())) result.add(e.getKey());
        }
        noticeAt = -1;
        left.clear();
        return result;
    }
}
