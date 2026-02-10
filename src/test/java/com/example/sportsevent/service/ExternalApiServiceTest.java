package com.example.sportsevent.service;

import com.example.sportsevent.model.EventScore;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.client.RestClientTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.client.MockRestServiceServer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

/**
 * Unit tests for ExternalApiService using MockRestServiceServer.
 */
@RestClientTest(ExternalApiService.class)
@Import(com.example.sportsevent.config.RestTemplateConfig.class)
@TestPropertySource(properties = {
        "app.external-api.base-url=http://localhost:8081/mock/score",
        "app.external-api.timeout-ms=1000"
})
class ExternalApiServiceTest {

    @Autowired
    private ExternalApiService externalApiService;

    @Autowired
    private MockRestServiceServer mockServer;

    @Test
    @DisplayName("Should return EventScore when API call is successful")
    void fetchScore_Success_ShouldReturnScore() {
        String eventId = "event-123";
        String responseBody = """
                {
                    "eventId": "event-123",
                    "currentScore": "2:1"
                }
                """;

        mockServer.expect(requestTo("http://localhost:8081/mock/score?eventId=event-123"))
                .andRespond(withSuccess(responseBody, MediaType.APPLICATION_JSON));

        EventScore score = externalApiService.fetchScore(eventId);

        assertThat(score).isNotNull();
        assertThat(score.eventId()).isEqualTo("event-123");
        assertThat(score.currentScore()).isEqualTo("2:1");
    }

    @Test
    @DisplayName("Should return null when API returns 404")
    void fetchScore_NotFound_ShouldReturnNull() {
        String eventId = "event-404";

        mockServer.expect(requestTo("http://localhost:8081/mock/score?eventId=event-404"))
                .andRespond(withResourceNotFound());

        EventScore score = externalApiService.fetchScore(eventId);

        assertThat(score).isNull();
    }

    @Test
    @DisplayName("Should return null when API returns 500")
    void fetchScore_ServerError_ShouldReturnNull() {
        String eventId = "event-500";

        mockServer.expect(requestTo("http://localhost:8081/mock/score?eventId=event-500"))
                .andRespond(withServerError());

        EventScore score = externalApiService.fetchScore(eventId);

        assertThat(score).isNull();
    }
}
