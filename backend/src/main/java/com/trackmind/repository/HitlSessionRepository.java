package com.trackmind.repository;

import com.trackmind.model.HitlSession;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

// ================================================================
// HITL SESSION REPOSITORY
// ================================================================
@Repository
public interface HitlSessionRepository extends MongoRepository<HitlSession, String> {
    // sessionId is the @Id so findById works directly
}
