package com.trackmind.model;

import jdk.jshell.Snippet;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

// ================================================================
// DELAY FLAG (for HITL escalation workflow)
// ================================================================
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "delay_flags")
public class DelayFlag {
    @Id
    private String id;

    private String orderId;
    private String trackingId;
    private String reason;
    private String severity;         // LOW, MEDIUM, HIGH, CRITICAL
    private String status;           // PENDING, APPROVED_RESCHEDULE, APPROVED_REFUND, DISMISSED

    private String resolvedBy;       // ops agent name
    private String resolution;       // what action was taken
    private LocalDateTime createdAt;
    private LocalDateTime resolvedAt;



}
