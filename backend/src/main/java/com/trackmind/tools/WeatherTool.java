package com.trackmind.tools;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

// ================================================================
// TOOL 3: WEATHER
// Calls Open-Meteo free API — no API key needed
// ================================================================
@Slf4j
@Component
public class WeatherTool {

    // Open-Meteo is free, no auth needed
    // CHANGE THIS: base URL is in application.yml
    @Value("${openmeteo.base-url}")
    private String openMeteoBaseUrl;

    private final WebClient webClient = WebClient.create();

    @Tool("Get current weather conditions for a delivery destination. " +
          "Used to assess weather-related delay risks.")
    public String getWeather(
            @P("Destination city name, e.g. 'Mumbai'") String city,
            @P("Latitude of destination") double latitude,
            @P("Longitude of destination") double longitude) {

        log.info("Fetching weather for {} ({}, {})", city, latitude, longitude);

        try {
            String url = openMeteoBaseUrl +
                    "/forecast?latitude=" + latitude +
                    "&longitude=" + longitude +
                    "&current_weather=true" +
                    "&hourly=precipitation_probability,windspeed_10m,visibility";

            String response = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            return parseWeatherResponse(response, city);

        } catch (Exception e) {
            log.error("Weather API error for {}: {}", city, e.getMessage());
            return "Weather data unavailable for " + city + ". Proceeding with standard ETA.";
        }
    }

    private String parseWeatherResponse(String json, String city) {
        // Simple JSON parsing without extra library
        // In production, use ObjectMapper for proper parsing
        if (json == null) return "No weather data for " + city;

        String weatherCode = extractJsonValue(json, "weathercode");
        String windspeed = extractJsonValue(json, "windspeed");
        String temperature = extractJsonValue(json, "temperature");

        String condition = interpretWeatherCode(weatherCode);

        boolean delayRisk = false;
        try {
            double wind = Double.parseDouble(windspeed != null ? windspeed : "0");
            if (wind > 60) delayRisk = true;
        } catch (NumberFormatException ignored) {}

        return String.format(
            "Weather at %s: %s | Temperature: %s°C | Wind: %s km/h | Delay Risk: %s",
            city, condition, temperature, windspeed, delayRisk ? " YES" : " NO"
        );
    }

    private String extractJsonValue(String json, String key) {
        try {
            int idx = json.indexOf("\"" + key + "\":");
            if (idx == -1) return null;
            int start = idx + key.length() + 3;
            int end = json.indexOf(",", start);
            if (end == -1) end = json.indexOf("}", start);
            return json.substring(start, end).trim().replace("\"", "");
        } catch (Exception e) {
            return null;
        }
    }

    private String interpretWeatherCode(String code) {
        if (code == null) return "Unknown";
        int c = Integer.parseInt(code.trim());
        if (c == 0) return "Clear Sky ";
        if (c <= 3) return "Partly Cloudy ";
        if (c <= 67) return "Rain ";
        if (c <= 77) return "Snow ";
        if (c <= 82) return "Heavy Rain ";
        return "Storm ";
    }
}
