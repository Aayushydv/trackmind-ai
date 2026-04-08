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
// CHAT HISTORY
// ================================================================
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "chat_history")
public class ChatHistory {
    @Id
    private String id;

    private String sessionId;
    private String userMessage;
    private String agentResponse;
    private List<String> toolsUsed;
    private LocalDateTime timestamp;
}
