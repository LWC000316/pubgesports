package com.pubg.esports.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class HotPlayerServiceTest {

    @Test
    void 조회_기간은_ISO_주차_형식이다() {
        assertThat(HotPlayerService.currentPeriod()).matches("\\d{4}-W\\d{2}");
    }
}
