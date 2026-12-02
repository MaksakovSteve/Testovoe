package ru.qa.weather.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder;
import com.github.tomakehurst.wiremock.client.WireMock;
import ru.qa.weather.config.TestConfig;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;

/**
 * Registers current-weather stubs from shared fixtures. Unmatched requests → 404 (no live fallback).
 */
public final class WireMockStubRegistrar {

    private WireMockStubRegistrar() {
    }

    public static void registerAll(WireMockServer server) {
        for (TestConfig.City city : TestConfig.City.values()) {
            JsonNode body = FixtureLoader.positiveWeather(city);
            server.stubFor(get(urlPathEqualTo(TestConfig.CURRENT_PATH))
                    .withQueryParam("key", equalTo(TestConfig.VALID_API_KEY))
                    .withQueryParam("q", equalTo(city.query()))
                    .willReturn(json(200, body.toString())));
        }

        // 1002 — API key not provided (docs: HTTP 401)
        server.stubFor(get(urlPathEqualTo(TestConfig.CURRENT_PATH))
                .withQueryParam("key", WireMock.absent())
                .withQueryParam("q", equalTo("Moscow"))
                .atPriority(1)
                .willReturn(errorResponse(TestConfig.ApiError.KEY_NOT_PROVIDED)));

        // 2006 — invalid API key (docs: HTTP 401)
        server.stubFor(get(urlPathEqualTo(TestConfig.CURRENT_PATH))
                .withQueryParam("key", equalTo(TestConfig.INVALID_API_KEY))
                .withQueryParam("q", equalTo("Moscow"))
                .willReturn(errorResponse(TestConfig.ApiError.INVALID_KEY)));

        // 1003 — q not provided (docs: HTTP 400)
        server.stubFor(get(urlPathEqualTo(TestConfig.CURRENT_PATH))
                .withQueryParam("key", equalTo(TestConfig.VALID_API_KEY))
                .withQueryParam("q", WireMock.absent())
                .willReturn(errorResponse(TestConfig.ApiError.Q_NOT_PROVIDED)));

        // 1006 — no location matching q (docs: HTTP 400)
        server.stubFor(get(urlPathEqualTo(TestConfig.CURRENT_PATH))
                .withQueryParam("key", equalTo(TestConfig.VALID_API_KEY))
                .withQueryParam("q", equalTo(TestConfig.UNKNOWN_LOCATION))
                .willReturn(errorResponse(TestConfig.ApiError.LOCATION_NOT_FOUND)));

        server.stubFor(get(urlPathEqualTo(TestConfig.CURRENT_PATH))
                .atPriority(10)
                .willReturn(json(404,
                        "{\"error\":{\"code\":404,\"message\":\"No stub matched — refuse live fallback\"}}")));
    }

    private static ResponseDefinitionBuilder errorResponse(TestConfig.ApiError apiError) {
        JsonNode fixture = FixtureLoader.errorFixture(apiError);
        ObjectNode body = FixtureLoader.mapper().createObjectNode();
        body.set("error", fixture.get("error"));
        return json(fixture.get("status").asInt(), body.toString());
    }

    private static ResponseDefinitionBuilder json(int status, String body) {
        return aResponse()
                .withStatus(status)
                .withHeader("Content-Type", "application/json")
                .withBody(body);
    }
}
