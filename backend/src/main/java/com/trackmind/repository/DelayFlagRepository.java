package com.trackmind.repository;

import com.trackmind.model.DelayFlag;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// ================================================================
// DELAY FLAG REPOSITORY
// ================================================================
@Repository
public interface DelayFlagRepository extends MongoRepository<DelayFlag, String> {
    List<DelayFlag> findByStatus(String status);
    List<DelayFlag> findByOrderId(String orderId);
    Optional<DelayFlag> findByTrackingId(String trackingId);
}
