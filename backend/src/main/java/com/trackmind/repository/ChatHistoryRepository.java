package com.trackmind.repository;

import com.trackmind.model.ChatHistory;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

// ================================================================
// CHAT HISTORY REPOSITORY
// ================================================================
@Repository
public interface ChatHistoryRepository extends MongoRepository<ChatHistory, String> {
    List<ChatHistory> findBySessionIdOrderByTimestampAsc(String sessionId);
}
