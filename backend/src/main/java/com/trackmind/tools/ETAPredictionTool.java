package com.trackmind.tools;

import com.trackmind.model.Order;
import com.trackmind.model.TripHistory;
import com.trackmind.repository.OrderRepository;
import com.trackmind.repository.TripHistoryRepository;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.rag.content.Content;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.Query;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.stream.Collectors;


// ================================================================
// TOOL 2: ETA PREDICTION
// Core algorithm — same delay factor logic as LogiNexus predict_delay
// ================================================================
@Slf4j
@Component
public class ETAPredictionTool {

    private final TripHistoryRepository tripHistoryRepository;

    ETAPredictionTool(TripHistoryRepository tripHistoryRepository) {
        this.tripHistoryRepository = tripHistoryRepository;
    }

    @Tool("Predict delivery ETA and delay risk for a route based on historical trip data. " +
          "Returns risk level (LOW/MODERATE/HIGH) and average delay factor.")
    public String predictETA(
            @P("Source hub name, e.g. 'Delhi Hub'") String sourceHub,
            @P("Destination hub name, e.g. 'Mumbai Hub'") String destHub) {

        log.info("Predicting ETA for route: {} → {}", sourceHub, destHub);

        // Fuzzy keyword matching (like LogiNexus SQL LIKE queries)
        String sourceKeyword = sourceHub.split(" ")[0]; // "Delhi" from "Delhi Hub"
        String destKeyword = destHub.split(" ")[0];     // "Mumbai" from "Mumbai Hub"

        List<TripHistory> trips = tripHistoryRepository
                .findBySourceHubContainingAndDestHubContaining(sourceKeyword, destKeyword);

        if (trips.isEmpty()) {
            return String.format(
                "Route: %s → %s | No historical data available. " +
                "Using standard ETA estimate. Risk: UNKNOWN.",
                sourceHub, destHub
            );
        }

        // Calculate average delay factor (same as LogiNexus algorithm)
        double avgFactor = trips.stream()
                .mapToDouble(TripHistory::getDelayFactor)
                .average()
                .orElse(1.0);

        double avgActualMinutes = trips.stream()
                .mapToDouble(TripHistory::getActualMinutes)
                .average()
                .orElse(0);

        // Risk classification (same thresholds as LogiNexus)
        String risk = avgFactor > 1.3 ? "HIGH" :
                      avgFactor > 1.1 ? "MODERATE" : "LOW";

        String riskEmoji = avgFactor > 1.3 ? "🔴" :
                           avgFactor > 1.1 ? "🟡" : "🟢";

        return String.format(
            "Route: %s → %s | Risk: %s %s | Avg Delay Factor: %.2f | " +
            "Expected Transit: %.0f mins | Based on %d historical trips.",
            sourceHub, destHub, riskEmoji, risk, avgFactor,
            avgActualMinutes, trips.size()
        );
    }
}


