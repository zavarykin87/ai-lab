package com.zavarykin.spring_ai.tools;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class WeatherTools {

    private static final Logger log = LoggerFactory.getLogger(WeatherTools.class);
    private static final String GEOCODING_URL = "https://geocoding-api.open-meteo.com/v1/search";
    private static final String FORECAST_URL = "https://api.open-meteo.com/v1/forecast";
    private static final String UNAVAILABLE = "Current weather is unavailable from Open-Meteo.";

    private final RestClient restClient;

    public WeatherTools(@Qualifier("weatherRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    @Tool(name = "getCurrentWeather", description = """
        Get current weather conditions for a city or town, including temperature, feels-like
        temperature, humidity and wind speed. When known, include the country or region
        to distinguish places with the same name. Credit Open-Meteo in the response.
        """)
    public String getCurrentWeather(
        @ToolParam(description = "City or town, optionally followed by a country or region, e.g. Paris, France")
        String location
    ) {
        if (location == null || location.isBlank()) {
            return "A city or town is required to look up current weather.";
        }

        log.info("Tool called: getCurrentWeather");
        try {
            GeocodingResponse geocoding = restClient.get()
                .uri(GEOCODING_URL + "?name={location}&count=1&language=en", location.strip())
                .retrieve()
                .body(GeocodingResponse.class);
            if (geocoding == null) {
                return UNAVAILABLE;
            }
            if (geocoding.results() == null || geocoding.results().isEmpty()) {
                return "No location found for \"%s\". Try adding a country or region.".formatted(location.strip());
            }

            Place place = geocoding.results().getFirst();
            if (place.latitude() == null || place.longitude() == null) {
                return UNAVAILABLE;
            }
            ForecastResponse forecast = restClient.get()
                .uri(FORECAST_URL + "?latitude={latitude}&longitude={longitude}"
                    + "&current=temperature_2m,apparent_temperature,relative_humidity_2m,wind_speed_10m,weather_code"
                    + "&temperature_unit=celsius&wind_speed_unit=kmh&timezone=auto",
                    place.latitude(), place.longitude())
                .retrieve()
                .body(ForecastResponse.class);
            if (forecast == null || forecast.current() == null || forecast.current().temperature() == null) {
                return UNAVAILABLE;
            }

            CurrentWeather current = forecast.current();
            return """
                Current weather in %s at %s (%s)
                Conditions: %s
                Temperature: %s
                Feels like: %s
                Humidity: %s
                Wind speed: %s
                Source: Open-Meteo (https://open-meteo.com/)
                """.formatted(place.displayName(), current.time(), forecast.timezone(), describeWeather(current.weatherCode()),
                measurement(current.temperature(), " °C"), measurement(current.feelsLike(), " °C"),
                measurement(current.humidity(), "%"), measurement(current.windSpeed(), " km/h"));
        }
        catch (RestClientException exception) {
            log.warn("Open-Meteo weather lookup failed: {}", exception.getClass().getSimpleName());
            return UNAVAILABLE;
        }
    }

    private static String measurement(Number value, String unit) {
        return value == null ? "Unavailable" : value + unit;
    }

    private static String describeWeather(Integer code) {
        return switch (code) {
            case null -> "Unavailable";
            case 0 -> "Clear sky";
            case 1 -> "Mostly clear";
            case 2 -> "Partly cloudy";
            case 3 -> "Overcast";
            case 45, 48 -> "Fog";
            case 51, 53, 55 -> "Drizzle";
            case 56, 57 -> "Freezing drizzle";
            case 61, 63, 65 -> "Rain";
            case 66, 67 -> "Freezing rain";
            case 71, 73, 75, 77 -> "Snow";
            case 80, 81, 82 -> "Rain showers";
            case 85, 86 -> "Snow showers";
            case 95, 97 -> "Thunderstorm";
            case 96, 99 -> "Thunderstorm with hail";
            default -> "Unknown (weather code %d)".formatted(code);
        };
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record GeocodingResponse(List<Place> results) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record Place(String name, String admin1, String country, Double latitude, Double longitude) {
        String displayName() {
            return Stream.of(name, admin1, country).filter(Objects::nonNull).distinct()
                .collect(Collectors.joining(", "));
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record ForecastResponse(String timezone, CurrentWeather current) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record CurrentWeather(
        String time,
        @JsonProperty("temperature_2m") Double temperature,
        @JsonProperty("apparent_temperature") Double feelsLike,
        @JsonProperty("relative_humidity_2m") Integer humidity,
        @JsonProperty("wind_speed_10m") Double windSpeed,
        @JsonProperty("weather_code") Integer weatherCode
    ) {
    }
}
