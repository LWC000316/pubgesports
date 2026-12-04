package com.pubg.esports.service;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class ViewThrottleTest {

    /** 테스트에서 시간을 직접 움직이는 시계. */
    static class MutableClock extends Clock {
        private Instant now = Instant.parse("2026-12-01T00:00:00Z");

        void advance(Duration d) { now = now.plus(d); }

        @Override public ZoneOffset getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(java.time.ZoneId zone) { return this; }
        @Override public Instant instant() { return now; }
    }

    @Test
    void 같은_방문자의_반복_조회는_창_안에서_한_번만_센다() {
        MutableClock clock = new MutableClock();
        ViewThrottle throttle = new ViewThrottle(clock);

        assertThat(throttle.allow("1.2.3.4", 7L)).isTrue();
        assertThat(throttle.allow("1.2.3.4", 7L)).isFalse();

        clock.advance(ViewThrottle.WINDOW.minusSeconds(1));
        assertThat(throttle.allow("1.2.3.4", 7L)).isFalse();

        clock.advance(Duration.ofSeconds(1));
        assertThat(throttle.allow("1.2.3.4", 7L)).isTrue();
    }

    @Test
    void 다른_선수나_다른_방문자는_따로_센다() {
        ViewThrottle throttle = new ViewThrottle(new MutableClock());

        assertThat(throttle.allow("1.2.3.4", 7L)).isTrue();
        assertThat(throttle.allow("1.2.3.4", 8L)).isTrue();
        assertThat(throttle.allow("5.6.7.8", 7L)).isTrue();
    }
}
