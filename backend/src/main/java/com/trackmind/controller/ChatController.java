package com.trackmind.controller;

import com.trackmind.agent.AgentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.Map;
import java.util.UUID;




// ================================================================
// CHAT CONTROLLER
// Handles chat + SSE streaming endpoints
// ================================================================

@RestController
@RequestMapping("/api/chat")
@CrossOrigin("*")
class ChatController {

    private static final Logger log = LoggerFactory.getLogger(ChatController.class);
    private final AgentService agentService;

    ChatController(AgentService agentService) {
        this.agentService = agentService;
    }

    /**
     * Regular chat endpoint (non-streaming)
     * POST /api/chat
     * Body: { "sessionId": "abc123", "message": "where is my package?" }
     */
    @PostMapping
    public ResponseEntity<Map<String, String>> chat(@RequestBody ChatRequest request) {
        String sessionId = request.sessionId() != null
                ? request.sessionId()
                : UUID.randomUUID().toString();

        String response = agentService.chat(sessionId, request.message());

        return ResponseEntity.ok(Map.of(
                "sessionId", sessionId,
                "response", response
        ));
    }

    /**
     * SSE Streaming endpoint — streams response token by token
     * GET /api/chat/stream?sessionId=abc123&message=where+is+my+package
     *
     * React frontend connects to this for real-time streaming display
     */
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamChat(
            @RequestParam String sessionId,
            @RequestParam String message) {

        log.info("SSE stream request - session: {}", sessionId);
        return agentService.streamChat(sessionId, message);
    }

    record ChatRequest(String sessionId, String message) {}
}


