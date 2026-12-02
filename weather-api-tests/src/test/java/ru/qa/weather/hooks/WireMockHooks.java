package ru.qa.weather.hooks;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import io.cucumber.java.AfterAll;
import io.cucumber.java.BeforeAll;
import ru.qa.weather.client.WeatherApiClient;
import ru.qa.weather.support.WireMockStubRegistrar;

/**
 * Suite lifecycle: dynamic port WireMock, stubs from fixtures, stop after suite.
 */
public final class WireMockHooks {

    private static WireMockServer server;
    private static WeatherApiClient client;

    private WireMockHooks() {
    }

    @BeforeAll
    public static void startWireMock() {
        server = new WireMockServer(WireMockConfiguration.options().dynamicPort());
        server.start();
        WireMockStubRegistrar.registerAll(server);
        client = new WeatherApiClient(server.baseUrl());
    }

    @AfterAll
    public static void stopWireMock() {
        if (server != null) {
            server.stop();
            server = null;
        }
        client = null;
    }

    public static WeatherApiClient client() {
        if (client == null) {
            throw new IllegalStateException("WireMock client is not initialized");
        }
        return client;
    }

    public static String baseUrl() {
        if (server == null) {
            throw new IllegalStateException("WireMock server is not started");
        }
        return server.baseUrl();
    }
}
