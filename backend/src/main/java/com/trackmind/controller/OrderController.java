package com.trackmind.controller;

import com.trackmind.model.Order;
import com.trackmind.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/orders")
@CrossOrigin("*")
class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);
    private final OrderRepository orderRepository;

    OrderController(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    /**
     * Get order by tracking ID
     * GET /api/orders/{trackingId}
     */
    @GetMapping("/{trackingId}")
    public ResponseEntity<?> getOrder(@PathVariable String trackingId) {
        return orderRepository.findByTrackingId(trackingId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get orders by phone number
     * GET /api/orders/phone/{phone}
     */
    @GetMapping("/phone/{phone}")
    public ResponseEntity<List<Order>> getOrdersByPhone(@PathVariable String phone) {
        List<Order> orders = orderRepository.findByCustomerPhone(phone);
        return ResponseEntity.ok(orders);
    }

    /**
     * Get all delayed orders — for ops dashboard
     * GET /api/orders/delayed
     */
    @GetMapping("/delayed")
    public ResponseEntity<List<Order>> getDelayedOrders() {
        return ResponseEntity.ok(orderRepository.findDelayedOrders());
    }
}
