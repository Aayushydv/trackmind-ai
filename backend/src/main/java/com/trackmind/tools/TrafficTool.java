package com.trackmind.tools;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

// ================================================================
// TOOL 4: TRAFFIC CONDITIONS
// Calls TomTom Traffic API
// CHANGE THIS: Get free key at https://developer.tomtom.com
// ================================================================
@Slf4j
@Component
public class TrafficTool {

    // CHANGE THIS: Set your TomTom API key in application.yml
    @Value("${tomtom.api-key}")
    private String tomtomApiKey;

    @Value("${tomtom.base-url}")
    private String tomtomBaseUrl;

    private final WebClient webClient = WebClient.create();

    @Tool("Get current traffic conditions on the delivery route. " +
          "Returns congestion level and estimated delay due to traffic.")
    public String getTrafficConditions(
            @P("Source hub city, e.g. 'Delhi'") String sourceCity,
            @P("Destination hub city, e.g. 'Mumbai'") String destCity) {

        log.info("Fetching traffic for route: {} → {}", sourceCity, destCity);

        // NOTE: TomTom's traffic API requires coordinates for precision
        // For simplicity, we use city-level traffic flow API
        // CHANGE THIS: For production, geocode cities to coordinates first

        try {
            // TomTom Traffic Flow Segment endpoint
            // This is a simplified call — in production you'd geocode first
            String url = tomtomBaseUrl + "/traffic/services/4/flowSegmentData/relative0/10/json" +
                         "?key=" + tomtomApiKey +
                         "&point=28.6139,77.2090"; // CHANGE THIS: use actual geocoded coordinates

            String response = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            return parseTrafficResponse(response, sourceCity, destCity);

        } catch (Exception e) {
            log.warn("Traffic API error: {}. Using fallback.", e.getMessage());
            // Graceful fallback — don't fail the whole request
            return String.format(
                "Traffic route %s → %s: Data temporarily unavailable. " +
                "Using standard route time estimates.", sourceCity, destCity
            );
        }
    }

    private String parseTrafficResponse(String json, String source, String dest) {
        if (json == null) return "Traffic data unavailable for " + source + " → " + dest;

        String currentSpeed = extractValue(json, "currentSpeed");
        String freeFlowSpeed = extractValue(json, "freeFlowSpeed");

        String congestion = "LOW";
        String emoji = "🟢";
        try {
            double current = Double.parseDouble(currentSpeed != null ? currentSpeed : "60");
            double freeFlow = Double.parseDouble(freeFlowSpeed != null ? freeFlowSpeed : "80");
            double ratio = current / freeFlow;

            if (ratio < 0.5) { congestion = "HIGH"; emoji = "🔴"; }
            else if (ratio < 0.75) { congestion = "MEDIUM"; emoji = "🟡"; }
        } catch (NumberFormatException ignored) {}

        return String.format(
            "Traffic on route %s → %s: %s %s congestion | " +
            "Current Speed: %s km/h | Free Flow: %s km/h",
            source, dest, emoji, congestion, currentSpeed, freeFlowSpeed
        );
    }

    private String extractValue(String json, String key) {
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
}
