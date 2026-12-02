package ru.qa.weather.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ru.qa.weather.config.TestConfig;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

/**
 * Loads JSON fixtures. Stub bodies and expected assertions share these files (no drift).
 */
public final class FixtureLoader {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private FixtureLoader() {
    }

    public static JsonNode positiveWeather(TestConfig.City city) {
        return read("testdata/weather/positive/" + city.fixtureStem() + ".json");
    }

    public static JsonNode errorFixture(TestConfig.ApiError error) {
        return read("testdata/weather/errors/" + error.fixtureStem() + ".json");
    }

    public static ObjectMapper mapper() {
        return MAPPER;
    }

    private static JsonNode read(String classpath) {
        try (InputStream in = FixtureLoader.class.getClassLoader().getResourceAsStream(classpath)) {
            if (in == null) {
                throw new IllegalStateException("Fixture not found on classpath: " + classpath);
            }
            return MAPPER.readTree(in);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read fixture: " + classpath, e);
        }
    }
}
