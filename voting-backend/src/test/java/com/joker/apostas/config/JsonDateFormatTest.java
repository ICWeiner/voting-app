package com.joker.apostas.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.joker.apostas.model.Contest;
import com.joker.apostas.model.Vote;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Dates must serialize as ISO-8601 strings. An @EnableWebMvc override once
 * replaced Spring Boot's Jackson defaults, which made java.time values
 * serialize as arrays ([2026,12,2,21,0]) — the frontend then rendered
 * "Invalid Date" everywhere. This pins the correct behavior.
 */
@JsonTest
class JsonDateFormatTest {

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void localDateTimeSerializesAsIsoString() throws Exception {
        Contest contest = new Contest();
        contest.setStartDateTime(LocalDateTime.of(2026, 12, 2, 21, 0));

        String json = objectMapper.writeValueAsString(contest);

        assertThat(json).contains("\"startDateTime\":\"2026-12-02T21:00:00\"");
    }

    @Test
    void localDateSerializesAsIsoString() throws Exception {
        Vote vote = new Vote("diogo", new Contest(), 3000, LocalDate.of(2026, 12, 2));

        String json = objectMapper.writeValueAsString(vote);

        assertThat(json).contains("\"date\":\"2026-12-02\"");
        assertThat(json).doesNotContain("\"date\":[");
    }
}
