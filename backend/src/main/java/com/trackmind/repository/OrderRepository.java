package com.trackmind.repository;

import com.trackmind.model.Order;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// ================================================================
// ORDER REPOSITORY
// ================================================================
@Repository
public interface OrderRepository extends MongoRepository<Order, String> {
    Optional<Order> findByTrackingId(String trackingId);
    List<Order> findByCustomerPhone(String phone);
    List<Order> findByStatus(String status);

    // Find orders that are delayed (for ops dashboard)
    @Query("{ 'status': { $in: ['DELAYED', 'IN_TRANSIT'] }, 'delayMinutes': { $gt: 0 } }")
    List<Order> findDelayedOrders();
}
