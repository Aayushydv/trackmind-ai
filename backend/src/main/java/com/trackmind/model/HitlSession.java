package com.trackmind.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

// ================================================================
// HITL SESSION STATE (stored in MongoDB instead of Redis)
// ================================================================
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "hitl_sessions")
public class HitlSession {
    @Id
    private String sessionId;

    private String phase;           // WAITING_PHONE, WAITING_ORDER_SELECT, EXECUTING, HITL_PENDING
    private String phoneNumber;
    private String selectedTrackingId;
    private String originalQuery;
    private List<String> pendingOrders;
    private String pendingDelayFlagId;  // if HITL triggered for delay
    private LocalDateTime updatedAt;
}
