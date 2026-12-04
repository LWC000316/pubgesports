package com.pubg.esports.service;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 같은 방문자가 같은 선수를 짧은 간격으로 반복 조회해도 한 번만 센다.
 * 새로고침이나 반복 호출로 HOT 순위를 올리지 못하게 막는다.
 *
 * 메모리에만 두므로 서버를 다시 띄우면 비워진다. 조회수 집계 목적에는 충분하다.
 */
@Component
public class ViewThrottle {

    static final Duration WINDOW = Duration.ofMinutes(30);
    static final int MAX_ENTRIES = 50_000;

    private final Map<String, Long> lastSeen = new ConcurrentHashMap<>();
    private final Clock clock;

    public ViewThrottle() {
        this(Clock.systemUTC());
    }

    ViewThrottle(Clock clock) {
        this.clock = clock;
    }

    /** 이번 조회를 세어도 되면 true. 같은 방문자·선수가 WINDOW 안에 다시 오면 false. */
    public boolean allow(String visitor, Long playerId) {
        long now = clock.millis();
        if (lastSeen.size() > MAX_ENTRIES) {
            evictExpired(now);
        }
        String key = visitor + "|" + playerId;
        boolean[] allowed = {false};
        lastSeen.compute(key, (k, prev) -> {
            if (prev == null || now - prev >= WINDOW.toMillis()) {
                allowed[0] = true;
                return now;
            }
            return prev;
        });
        return allowed[0];
    }

    private void evictExpired(long now) {
        lastSeen.values().removeIf(t -> now - t >= WINDOW.toMillis());
    }
}
