package com.trackmind.controller;


import com.trackmind.model.DelayFlag;
import com.trackmind.repository.DelayFlagRepository;
import com.trackmind.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

// ================================================================
// HITL CONTROLLER
// Ops team uses this to approve/reject delay escalations
// ================================================================

@RestController
@RequestMapping("/api/hitl")
@CrossOrigin("*")
class HITLController {

    private static final Logger log = LoggerFactory.getLogger(HITLController.class);
    private final DelayFlagRepository delayFlagRepository;
    private final OrderRepository orderRepository;

    HITLController(DelayFlagRepository delayFlagRepository, OrderRepository orderRepository) {
        this.delayFlagRepository = delayFlagRepository;
        this.orderRepository = orderRepository;
    }

    /**
     * Get all pending HITL flags for ops team review
     * GET /api/hitl/pending
     */
    @GetMapping("/pending")
    public ResponseEntity<List<DelayFlag>> getPendingFlags() {
        return ResponseEntity.ok(delayFlagRepository.findByStatus("PENDING"));
    }

    /**
     * Create a delay flag (called when agent detects HIGH delay risk)
     * POST /api/hitl/flag
     */
    @PostMapping("/flag")
    public ResponseEntity<DelayFlag> createFlag(@RequestBody FlagRequest request) {
        DelayFlag flag = DelayFlag.builder()
                .id(UUID.randomUUID().toString())
                .orderId(request.orderId())
                .trackingId(request.trackingId())
                .reason(request.reason())
                .severity(request.severity())
                .status("PENDING")
                .createdAt(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(delayFlagRepository.save(flag));
    }

    /**
     * Ops team resolves a delay flag
     * POST /api/hitl/resolve
     * Body: { "flagId": "...", "action": "RESCHEDULE|REFUND|DISMISS", "resolvedBy": "ops_name" }
     */
    @PostMapping("/resolve")
    public ResponseEntity<Map<String, String>> resolveFlag(@RequestBody ResolveRequest request) {
        return delayFlagRepository.findById(request.flagId())
                .map(flag -> {
                    String newStatus = switch (request.action()) {
                        case "RESCHEDULE" -> "APPROVED_RESCHEDULE";
                        case "REFUND" -> "APPROVED_REFUND";
                        default -> "DISMISSED";
                    };

                    flag.setStatus(newStatus);
                    flag.setResolvedBy(request.resolvedBy());
                    flag.setResolution(request.action() + " approved by " + request.resolvedBy());
                    flag.setResolvedAt(LocalDateTime.now());
                    delayFlagRepository.save(flag);

                    // Update order status if rescheduled
                    if ("RESCHEDULE".equals(request.action())) {
                        orderRepository.findByTrackingId(flag.getTrackingId())
                                .ifPresent(order -> {
                                    order.setStatus("RESCHEDULED");
                                    order.setUpdatedAt(LocalDateTime.now());
                                    orderRepository.save(order);
                                });
                    }

                    log.info("HITL flag {} resolved: {} by {}", request.flagId(), newStatus, request.resolvedBy());
                    return ResponseEntity.ok(Map.of(
                            "message", "Flag resolved successfully",
                            "status", newStatus,
                            "flagId", request.flagId()
                    ));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    record FlagRequest(String orderId, String trackingId, String reason, String severity) {}
    record ResolveRequest(String flagId, String action, String resolvedBy) {}
}
