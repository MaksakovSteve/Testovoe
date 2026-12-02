package ru.qa.weather.steps;

import com.fasterxml.jackson.databind.JsonNode;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.qameta.allure.Allure;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.qa.weather.assertion.WeatherResponseAsserter;
import ru.qa.weather.config.TestConfig;
import ru.qa.weather.hooks.WireMockHooks;
import ru.qa.weather.support.FixtureLoader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class WeatherSteps {

    private static final Logger LOG = LoggerFactory.getLogger(WeatherSteps.class);

    private Response response;
    private TestConfig.City city;
    private TestConfig.ApiError apiError;

    @Given("WireMock WeatherAPI stubs are running")
    public void stubsRunning() {
        String base = WireMockHooks.baseUrl();
        LOG.info("Using WireMock baseUrl={}", base);
        Allure.addAttachment("wiremock-baseUrl", "text/plain", base);
        assertTrue(base.startsWith("http://localhost:") || base.startsWith("http://127.0.0.1:"),
                "Client must target local WireMock, got: " + base);
    }

    @When("I request current weather for city {string}")
    public void requestCurrentWeather(String cityName) {
        city = TestConfig.City.fromQuery(cityName);
        Allure.addAttachment("city", "text/plain", city.query());
        response = WireMockHooks.client().getCurrentWeatherValidKey(city.query());
        attachResponse();
    }

    @Then("the response status should be {int}")
    public void statusShouldBe(int status) {
        assertEquals(status, response.statusCode(), "Unexpected HTTP status");
    }

    @Then("the current weather should match expected fixture for that city")
    public void weatherMatchesFixture() {
        JsonNode expected = FixtureLoader.positiveWeather(city);
        JsonNode actual = parseBody();
        // Policy: subset — assert all expected fields; extra actual fields OK
        WeatherResponseAsserter.assertSubsetEquals(expected, actual, "root");
    }

    @When("I request current weather without API key for city {string}")
    public void requestWithoutKey(String cityName) {
        apiError = TestConfig.ApiError.KEY_NOT_PROVIDED;
        response = WireMockHooks.client().getCurrentWeather(null, cityName);
        attachResponse();
    }

    @When("I request current weather with invalid API key for city {string}")
    public void requestWithInvalidKey(String cityName) {
        apiError = TestConfig.ApiError.INVALID_KEY;
        response = WireMockHooks.client().getCurrentWeather(TestConfig.INVALID_API_KEY, cityName);
        attachResponse();
    }

    @When("I request current weather without query parameter")
    public void requestWithoutQuery() {
        apiError = TestConfig.ApiError.Q_NOT_PROVIDED;
        response = WireMockHooks.client().getCurrentWeather(TestConfig.VALID_API_KEY, null);
        attachResponse();
    }

    @When("I request current weather for unknown location {string}")
    public void requestUnknownLocation(String location) {
        apiError = TestConfig.ApiError.LOCATION_NOT_FOUND;
        response = WireMockHooks.client().getCurrentWeatherValidKey(location);
        attachResponse();
    }

    @Then("the API error should match expected fixture code {int}")
    public void errorMatchesFixture(int code) {
        TestConfig.ApiError expectedError = TestConfig.ApiError.fromCode(code);
        if (apiError != null) {
            assertEquals(expectedError, apiError, "Scenario error mapping mismatch");
        }
        JsonNode fixture = FixtureLoader.errorFixture(expectedError);
        WeatherResponseAsserter.assertError(fixture, response.statusCode(), parseBody());
    }

    private JsonNode parseBody() {
        try {
            return FixtureLoader.mapper().readTree(response.asString());
        } catch (Exception e) {
            throw new AssertionError("Failed to parse JSON body: " + response.asString(), e);
        }
    }

    private void attachResponse() {
        Allure.addAttachment("http-status", "text/plain", String.valueOf(response.statusCode()));
        Allure.addAttachment("response-body", "application/json", response.asString());
    }
}
