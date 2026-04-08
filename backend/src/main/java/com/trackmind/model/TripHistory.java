package com.trackmind.model;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

import java.time.LocalDateTime;
import java.util.List;

// ================================================================
// TRIP HISTORY (for ETA prediction algorithm - like LogiNexus trips table)
// ================================================================
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "trip_history")
public class TripHistory {
    @Id
    private String id;

    private String sourceHub;
    private String destHub;
    private double actualMinutes;    // how long it actually took
    private double estimatedMinutes; // OSRM/planned estimate
    private double delayFactor;      // actualMinutes / estimatedMinutes

    private String date;
    private String weatherCondition; // CLEAR, RAIN, STORM, FOG
    private String trafficLevel;     // LOW, MEDIUM, HIGH

    public double getDelayFactor() {
        return this.delayFactor;
    }

    public double getActualMinutes() {
        return this.actualMinutes;
    }
}

