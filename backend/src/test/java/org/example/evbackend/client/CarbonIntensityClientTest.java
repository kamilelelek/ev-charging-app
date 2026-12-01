package org.example.evbackend.client;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Runs against a local HTTP server rather than MockRestServiceServer, so the request
 * goes through the real request factory and the path is checked exactly as sent.
 */
class CarbonIntensityClientTest {
    private static final Instant FROM = Instant.parse("2026-12-01T00:00:00Z");
    private static final Instant TO = Instant.parse("2026-12-02T00:00:00Z");

    private HttpServer server;
    private CarbonIntensityClient client;

    private volatile String requestedPath;
    private volatile int responseStatus;
    private volatile String responseBody;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/", exchange -> {
            requestedPath = exchange.getRequestURI().getRawPath();
            byte[] body = responseBody.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(responseStatus, body.length == 0 ? -1 : body.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(body);
            }
        });
        server.start();

        String baseUrl = "http://localhost:" + server.getAddress().getPort();
        CarbonIntensityProperties properties =
                new CarbonIntensityProperties(baseUrl, Duration.ofSeconds(1), Duration.ofSeconds(1));
        client = new CarbonIntensityClient(RestClient.builder(), properties);
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    void sendsUtcDatetimesWithUnencodedColons() {
        // given
        respondWith(200, """
                {"data": []}
                """);

        // when
        client.getEnergyMix(FROM, TO);

        // then
        assertThat(requestedPath).isEqualTo("/generation/2026-12-01T00:00Z/2026-12-02T00:00Z");
    }

    @Test
    void parsesGenerationIntervals() {
        // given
        respondWith(200, """
                {"data": [{
                    "from": "2026-12-01T00:00Z",
                    "to": "2026-12-01T00:30Z",
                    "generationmix": [
                        {"fuel": "wind", "perc": 42.5},
                        {"fuel": "gas", "perc": 57.5}
                    ]
                }]}
                """);

        // when
        List<GenerationInterval> result = client.getEnergyMix(FROM, TO);

        // then
        assertThat(result).singleElement().satisfies(interval -> {
            assertThat(interval.from()).isEqualTo(OffsetDateTime.parse("2026-12-01T00:00Z"));
            assertThat(interval.to()).isEqualTo(OffsetDateTime.parse("2026-12-01T00:30Z"));
            assertThat(interval.generationMix()).containsExactly(
                    new FuelPercentage("wind", 42.5),
                    new FuelPercentage("gas", 57.5));
        });
    }

    @Test
    void wrapsErrorResponse() {
        // given
        respondWith(500, "");

        // when & then
        assertThatThrownBy(() -> client.getEnergyMix(FROM, TO))
                .isInstanceOf(ExternalApiException.class)
                .hasCauseInstanceOf(RestClientException.class);
    }

    private void respondWith(int status, String body) {
        responseStatus = status;
        responseBody = body;
    }
}
