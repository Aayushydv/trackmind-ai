package com.trackmind.agent;

import com.trackmind.model.ChatHistory;
import com.trackmind.model.HitlSession;
import com.trackmind.repository.ChatHistoryRepository;
import com.trackmind.repository.HitlSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class AgentService {

    private static final Logger log = LoggerFactory.getLogger(AgentService.class);
    private final DeliveryAgent deliveryAgent;
    private final HitlSessionRepository hitlSessionRepository;
    private final ChatHistoryRepository chatHistoryRepository;

    public AgentService(DeliveryAgent deliveryAgent, HitlSessionRepository hitlSessionRepository, ChatHistoryRepository chatHistoryRepository) {
        this.deliveryAgent = deliveryAgent;
        this.hitlSessionRepository = hitlSessionRepository;
        this.chatHistoryRepository = chatHistoryRepository;
    }

    /**
     * Main chat entry point
     * Handles HITL phase routing before calling the AI agent
     */
    public String chat(String sessionId, String userMessage) {
        log.info("Chat request - sessionId: {}, message: {}", sessionId, userMessage);

        // Load or create session state from MongoDB
        HitlSession session = hitlSessionRepository.findById(sessionId)
                .orElse(HitlSession.builder()
                        .sessionId(sessionId)
                        .phase("INITIAL")
                        .pendingOrders(new ArrayList<>())
                        .updatedAt(LocalDateTime.now())
                        .build());

        String response;

        // ================================================================
        // HITL Phase Routing
        // Handle cases where we're waiting for user input
        // ================================================================
        switch (session.getPhase()) {

            case "WAITING_PHONE" -> {
                // User just provided their phone number
                session.setPhoneNumber(userMessage.trim());
                session.setPhase("INITIAL");
                session.setUpdatedAt(LocalDateTime.now());
                hitlSessionRepository.save(session);

                // Re-process original query with phone now in context
                String enrichedMessage = "Phone number: " + userMessage.trim()
                        + ". Original question: " + session.getOriginalQuery();
                response = callAgent(enrichedMessage);
            }

            case "WAITING_ORDER_SELECT" -> {
                // User selected one of the listed orders
                // Try to extract tracking ID from response (e.g., "1", "first", "TRK00001")
                String selected = resolveOrderSelection(userMessage, session.getPendingOrders());
                session.setSelectedTrackingId(selected);
                session.setPhase("EXECUTING");
                session.setUpdatedAt(LocalDateTime.now());
                hitlSessionRepository.save(session);

                String enrichedMessage = "User selected order with tracking ID: " + selected
                        + ". Now answer their original question: " + session.getOriginalQuery();
                response = callAgent(enrichedMessage);
            }

            case "HITL_PENDING" -> {
                // Waiting for ops team to resolve delay - inform customer
                response = "⏳ Your delivery concern has been escalated to our operations team. "
                         + "You will receive an email notification once they review and resolve it. "
                         + "Reference ID: " + session.getPendingDelayFlagId();
            }

            default -> {
                // Normal flow — save original query and call agent
                session.setOriginalQuery(userMessage);
                session.setUpdatedAt(LocalDateTime.now());
                hitlSessionRepository.save(session);
                response = callAgent(userMessage);
            }
        }

        // ================================================================
        // Post-process agent response for HITL signals
        // ================================================================
        response = processHitlSignals(response, session, userMessage);

        // Save chat history to MongoDB
        saveChatHistory(sessionId, userMessage, response);

        System.out.println("response "+response);
        return response;
    }

    /**
     * SSE Streaming version — streams response token by token
     * Used by the React frontend for real-time display
     */
    public Flux<String> streamChat(String sessionId, String userMessage) {
        return Flux.create(sink -> {
            try {
                String fullResponse = chat(sessionId, userMessage);

                // Simulate streaming by splitting response into words
                // In production, use LangChain4j's StreamingChatLanguageModel
                String[] words = fullResponse.split(" ");
                for (String word : words) {
                    sink.next(word + " ");
                    try {
                        Thread.sleep(30); // 30ms between words for natural feel
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
                sink.complete();
            } catch (Exception e) {
                sink.error(e);
            }
        });
    }

    // ================================================================
    // PRIVATE HELPERS
    // ================================================================

    private String callAgent(String message) {
        try {
            String res = deliveryAgent.chat(message);
            System.out.println("RAW AGENT RESPONSE: [" + res + "]");
            return res;
//            return deliveryAgent.chat(message);
        } catch (Exception e) {
            log.error("Agent error: {}", e.getMessage());
            return "I'm having trouble processing your request. Please try again.";
        }
    }

    /**
     * Check agent response for special signals and trigger HITL workflows
     */
    private String processHitlSignals(String response, HitlSession session, String userMessage) {

        if (response == null) return "";

        String normalized = response.toUpperCase();

        if (normalized.contains("MISSING_PHONE")) {
            session.setPhase("WAITING_PHONE");
            session.setUpdatedAt(LocalDateTime.now());
            hitlSessionRepository.save(session);

            return "📱 Please provide your phone number so I can look up your orders.";
        }

        if (normalized.contains("AMBIGUITY_DETECTED")) {
            session.setPhase("WAITING_ORDER_SELECT");
            session.setUpdatedAt(LocalDateTime.now());
            hitlSessionRepository.save(session);

            return "📦 I found multiple orders. Please select one:\n" + response;
        }

        if (normalized.contains("DELAY_RISK_HIGH")) {
            session.setPhase("HITL_PENDING");

            String flagId = "FLAG-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            session.setPendingDelayFlagId(flagId);
            session.setUpdatedAt(LocalDateTime.now());
            hitlSessionRepository.save(session);

            return "⚠️ Your delivery may be delayed.\n\n"
                    + "I've escalated this to our operations team.\n"
                    + "Reference: " + flagId;
        }

        return response;
    }

    /**
     * Resolve user's order selection from natural language
     * Handles: "1", "first", "second", "TRK00001234", etc.
     */
    private String resolveOrderSelection(String userInput, List<String> trackingIds) {
        String input = userInput.trim().toLowerCase();

        // Direct tracking ID provided
        for (String tid : trackingIds) {
            if (userInput.toUpperCase().contains(tid)) {
                return tid;
            }
        }

        // Number selection
        if (input.equals("1") || input.contains("first") || input.contains("one")) {
            return trackingIds.isEmpty() ? null : trackingIds.get(0);
        }
        if (input.equals("2") || input.contains("second") || input.contains("two")) {
            return trackingIds.size() > 1 ? trackingIds.get(1) : trackingIds.get(0);
        }
        if (input.equals("3") || input.contains("third") || input.contains("three")) {
            return trackingIds.size() > 2 ? trackingIds.get(2) : trackingIds.get(0);
        }

        // Default to first
        return trackingIds.isEmpty() ? null : trackingIds.get(0);
    }

    private void saveChatHistory(String sessionId, String userMessage, String response) {
        chatHistoryRepository.save(ChatHistory.builder()
                .id(UUID.randomUUID().toString())
                .sessionId(sessionId)
                .userMessage(userMessage)
                .agentResponse(response)
                .timestamp(LocalDateTime.now())
                .build());
    }
}
