@negative @weather @api-errors
Feature: Weather API errors
  Негативы из docs error-codes, ответы от WireMock.

  Background:
    Given WireMock WeatherAPI stubs are running

  Scenario: key missing (1002)
    When I request current weather without API key for city "Moscow"
    Then the API error should match expected fixture code 1002

  Scenario: invalid key (2006)
    When I request current weather with invalid API key for city "Moscow"
    Then the API error should match expected fixture code 2006

  Scenario: q missing (1003)
    When I request current weather without query parameter
    Then the API error should match expected fixture code 1003

  Scenario: unknown location (1006)
    When I request current weather for unknown location "NowhereLandXYZ"
    Then the API error should match expected fixture code 1006
