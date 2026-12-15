package com.mypit.core;

/** 텔레보우 대기 시간. 1단계 90초, 2단계 45초, 3단계 20초이며 화살을 맞히면 3초씩 줄어든다. */
public final class Cooldown {
    private long endsAt;

    public void shoot(int level, long now) {
        if (level <= 0 || remaining(now) > 0) return;
        endsAt = now + (level == 1 ? 90000L : level == 2 ? 45000L : 20000L);
    }

    public void arrowHit(long now) {
        if (remaining(now) > 0) endsAt -= 3000L;
    }

    public void clear() {
        endsAt = 0;
    }

    public long remaining(long now) {
        return Math.max(0, endsAt - now);
    }
}
