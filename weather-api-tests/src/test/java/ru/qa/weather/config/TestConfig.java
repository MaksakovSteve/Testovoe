package ru.qa.weather.config;

/**
 * Constants for WeatherAPI stubs. Live api.weatherapi.com is never used.
 */
public final class TestConfig {

    public static final String VALID_API_KEY = "test-api-key";
    public static final String INVALID_API_KEY = "invalid-key";
    public static final String CURRENT_PATH = "/v1/current.json";
    public static final String UNKNOWN_LOCATION = "NowhereLandXYZ";

    /** Cities used in positive scenarios (file stem under testdata/weather/positive). */
    public enum City {
        MOSCOW("Moscow", "moscow"),
        LONDON("London", "london"),
        TOKYO("Tokyo", "tokyo"),
        NEW_YORK("New York", "new_york");

        private final String query;
        private final String fixtureStem;

        City(String query, String fixtureStem) {
            this.query = query;
            this.fixtureStem = fixtureStem;
        }

        public String query() {
            return query;
        }

        public String fixtureStem() {
            return fixtureStem;
        }

        public static City fromQuery(String query) {
            for (City city : values()) {
                if (city.query.equalsIgnoreCase(query) || city.fixtureStem.equalsIgnoreCase(query.replace(' ', '_'))) {
                    return city;
                }
            }
            throw new IllegalArgumentException("Unknown city: " + query);
        }
    }

    /** API Errors chosen from https://www.weatherapi.com/docs/error-codes/ */
    public enum ApiError {
        KEY_NOT_PROVIDED("1002_key_not_provided", 1002),
        INVALID_KEY("2006_invalid_key", 2006),
        Q_NOT_PROVIDED("1003_q_not_provided", 1003),
        LOCATION_NOT_FOUND("1006_location_not_found", 1006);

        private final String fixtureStem;
        private final int code;

        ApiError(String fixtureStem, int code) {
            this.fixtureStem = fixtureStem;
            this.code = code;
        }

        public String fixtureStem() {
            return fixtureStem;
        }

        public int code() {
            return code;
        }

        public static ApiError fromCode(int code) {
            for (ApiError error : values()) {
                if (error.code == code) {
                    return error;
                }
            }
            throw new IllegalArgumentException("Unknown error code: " + code);
        }
    }

    private TestConfig() {
    }
}
