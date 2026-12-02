package ru.qa.weather.client;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import ru.qa.weather.config.TestConfig;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * HTTP client bound exclusively to WireMock base URL.
 */
public class WeatherApiClient {

    private final String baseUrl;

    public WeatherApiClient(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public Response getCurrentWeather(String apiKey, String query) {
        Map<String, String> params = new LinkedHashMap<>();
        if (apiKey != null) {
            params.put("key", apiKey);
        }
        if (query != null) {
            params.put("q", query);
        }
        return request().queryParams(params).get(TestConfig.CURRENT_PATH);
    }

    public Response getCurrentWeatherValidKey(String query) {
        return getCurrentWeather(TestConfig.VALID_API_KEY, query);
    }

    private RequestSpecification request() {
        return RestAssured.given()
                .baseUri(baseUrl)
                .filter(new AllureRestAssured())
                .accept("application/json")
                .redirects().follow(false);
    }
}
