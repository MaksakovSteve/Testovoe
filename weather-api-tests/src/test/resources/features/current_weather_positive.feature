@positive @weather
Feature: Current weather
  Проверка текущего weather через WireMock (не live API).

  Background:
    Given WireMock WeatherAPI stubs are running

  Scenario Outline: weather for city matches fixture
    When I request current weather for city "<city>"
    Then the response status should be 200
    And the current weather should match expected fixture for that city

    Examples:
      | city     |
      | Moscow   |
      | London   |
      | Tokyo    |
      | New York |
