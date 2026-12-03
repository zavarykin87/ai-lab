package com.zavarykin.spring_ai.tools;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.queryParam;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServiceUnavailable;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class WeatherToolsTests {

    private static final String GEOCODING_REQUEST =
        "https://geocoding-api.open-meteo.com/v1/search?name=Paris%2C%20France&count=1&language=en";

    private MockRestServiceServer server;
    private WeatherTools weatherTools;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        weatherTools = new WeatherTools(builder.build());
    }

    @Test
    void geocodesLocationAndFormatsCurrentWeather() {
        server.expect(requestTo(GEOCODING_REQUEST))
            .andRespond(withSuccess("""
                {"results":[{"name":"Paris","admin1":"Île-de-France","country":"France",
                "latitude":48.85,"longitude":2.35,"population":2138551}]}
                """, MediaType.APPLICATION_JSON));
        server.expect(queryParam("latitude", "48.85"))
            .andExpect(queryParam("longitude", "2.35"))
            .andExpect(queryParam("current",
                "temperature_2m,apparent_temperature,relative_humidity_2m,wind_speed_10m,weather_code"))
            .andRespond(withSuccess("""
                {"timezone":"Europe/Paris","current":{"time":"2026-12-02T13:15","interval":900,
                "temperature_2m":8.5,"apparent_temperature":6.2,"relative_humidity_2m":76,
                "wind_speed_10m":12.3,"weather_code":61}}
                """, MediaType.APPLICATION_JSON));

        assertThat(weatherTools.getCurrentWeather(" Paris, France "))
            .contains("Paris, Île-de-France, France", "2026-12-02T13:15 (Europe/Paris)",
                "Conditions: Rain", "8.5 °C", "6.2 °C", "76%", "12.3 km/h", "Open-Meteo");
        server.verify();
    }

    @Test
    void stopsWhenGeocodingFindsNoLocation() {
        server.expect(requestTo(GEOCODING_REQUEST))
            .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        assertThat(weatherTools.getCurrentWeather("Paris, France")).contains("No location found");
        server.verify();
    }

    @Test
    void reportsProviderFailure() {
        server.expect(requestTo(GEOCODING_REQUEST)).andRespond(withServiceUnavailable());

        assertThat(weatherTools.getCurrentWeather("Paris, France")).contains("Current weather is unavailable");
        server.verify();
    }
}
