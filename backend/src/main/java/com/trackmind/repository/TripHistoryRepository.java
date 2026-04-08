package com.trackmind.repository;

import com.trackmind.model.TripHistory;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

// ================================================================
// TRIP HISTORY REPOSITORY (for ETA prediction)
// ================================================================
@Repository
public interface TripHistoryRepository extends MongoRepository<TripHistory, String> {

    // Fuzzy match on hub names - used in delay prediction algorithm
    @Query("{ 'sourceHub': { $regex: ?0, $options: 'i' }, 'destHub': { $regex: ?1, $options: 'i' } }")
    List<TripHistory> findBySourceHubContainingAndDestHubContaining(
        String sourceKeyword, String destKeyword);
}
