package ru.qa.weather.assertion;

import com.fasterxml.jackson.databind.JsonNode;
import io.qameta.allure.Allure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Сравнение subset: поля expected должны совпасть; лишние в actual ок. Расхождения — в лог и Allure. */
public final class WeatherResponseAsserter {

    private static final Logger LOG = LoggerFactory.getLogger(WeatherResponseAsserter.class);

    private WeatherResponseAsserter() {
    }

    public static void assertSubsetEquals(JsonNode expected, JsonNode actual, String root) {
        List<String> mismatches = new ArrayList<>();
        collectMismatches(expected, actual, root, mismatches);
        failIfNeeded(mismatches, "field-mismatches", root);
    }

    public static void assertError(JsonNode expectedErrorFixture, int actualStatus, JsonNode actualBody) {
        int expectedStatus = expectedErrorFixture.get("status").asInt();
        List<String> mismatches = new ArrayList<>();
        if (expectedStatus != actualStatus) {
            String msg = "status: expected=" + expectedStatus + ", actual=" + actualStatus;
            mismatches.add(msg);
            LOG.error(msg);
        }
        JsonNode expectedError = expectedErrorFixture.get("error");
        JsonNode actualError = actualBody.path("error");
        collectMismatches(expectedError, actualError, "error", mismatches);
        failIfNeeded(mismatches, "error-mismatches", "error");
    }

    private static void failIfNeeded(List<String> mismatches, String attachmentName, String context) {
        if (mismatches.isEmpty()) {
            LOG.info("Subset OK: {}", context);
            return;
        }
        String report = String.join(System.lineSeparator(), mismatches);
        LOG.error("Mismatches ({}):{}{}", mismatches.size(), System.lineSeparator(), report);
        Allure.addAttachment(attachmentName, "text/plain", report);
        assertThat(mismatches)
                .as("weather mismatches @ %s", context)
                .isEmpty();
    }

    private static void collectMismatches(JsonNode expected, JsonNode actual, String path, List<String> out) {
        if (expected == null || expected.isNull()) {
            return;
        }
        if (actual == null || actual.isMissingNode() || actual.isNull()) {
            String msg = path + ": expected=" + expected + ", actual=<missing>";
            out.add(msg);
            LOG.error(msg);
            return;
        }
        if (expected.isObject()) {
            Iterator<Map.Entry<String, JsonNode>> fields = expected.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> entry = fields.next();
                collectMismatches(entry.getValue(), actual.get(entry.getKey()), path + "." + entry.getKey(), out);
            }
            return;
        }
        if (expected.isNumber() && actual.isNumber()) {
            if (expected.decimalValue().compareTo(actual.decimalValue()) != 0) {
                addMismatch(path, expected, actual, out);
            }
            return;
        }
        if (!expected.equals(actual)) {
            addMismatch(path, expected, actual, out);
        }
    }

    private static void addMismatch(String path, JsonNode expected, JsonNode actual, List<String> out) {
        String msg = path + ": expected=" + expected + ", actual=" + actual;
        out.add(msg);
        LOG.error(msg);
    }
}
