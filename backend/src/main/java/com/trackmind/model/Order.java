package com.trackmind.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

// ================================================================
// ORDER
// ================================================================
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "orders")
public class Order {

    @Id
    private String id;

    private String customerId;
    private String customerPhone;

    @Indexed(unique = true)
    private String trackingId;   // Format: TRK + 8 digits

    private String item;
    private String status;       // PLACED, IN_TRANSIT, etc.

    private String sourceHub;
    private String destHub;
    private String destCity;

    private double destLat;
    private double destLon;

    private String assignedDriver;

    private String estimatedDelivery;   // ISO date string
    private String actualDelivery;

    private int delayMinutes;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}