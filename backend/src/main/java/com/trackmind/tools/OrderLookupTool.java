package com.trackmind.tools;

import com.trackmind.model.Order;
import com.trackmind.repository.OrderRepository;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

// ================================================================
// TOOL 1: ORDER LOOKUP
// Equivalent to lookup_orders_tool + get_shipment_details_tool in LogiNexus
// ================================================================
@Slf4j
@Component
//@RequiredArgsConstructor
public class OrderLookupTool {

    private final OrderRepository orderRepository;

    OrderLookupTool(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Tool("Look up all orders for a customer using their phone number. " +
          "Returns list of orders with tracking IDs and statuses.")
    public String lookupOrdersByPhone(
            @P("Customer phone number, 10 digits") String phoneNumber) {

        log.info("Looking up orders for phone: {}", phoneNumber);
        List<Order> orders = orderRepository.findByCustomerPhone(phoneNumber);

        if (orders.isEmpty()) {
            return "No orders found for phone number: " + phoneNumber +
                   ". Please check the number or contact support.";
        }

        if (orders.size() == 1) {
            Order o = orders.get(0);
            return formatOrderSummary(o);
        }

        // Multiple orders — agent will trigger [AMBIGUITY_DETECTED]
        StringBuilder sb = new StringBuilder("Found " + orders.size() + " orders:\n");
        for (int i = 0; i < orders.size(); i++) {
            Order o = orders.get(i);
            sb.append(String.format("%d. %s | %s | Status: %s | ETA: %s\n",
                    i + 1, o.getTrackingId(), o.getItem(), o.getStatus(), o.getEstimatedDelivery()));
        }
        return sb.toString();
    }

    @Tool("Get detailed information about a specific order using its tracking ID. " +
          "Returns status, source hub, destination, ETA, and driver info.")
    public String lookupOrderByTrackingId(
            @P("Tracking ID in format TRK followed by 8 digits, e.g. TRK00001234") String trackingId) {

        log.info("Looking up order by tracking ID: {}", trackingId);
        return orderRepository.findByTrackingId(trackingId)
                .map(this::formatOrderDetail)
                .orElse("No order found with tracking ID: " + trackingId);
    }

    private String formatOrderSummary(Order o) {
        return String.format("Order found: %s | Item: %s | Status: %s | ETA: %s | Route: %s → %s",
                o.getTrackingId(), o.getItem(), o.getStatus(),
                o.getEstimatedDelivery(), o.getSourceHub(), o.getDestHub());
    }

    private String formatOrderDetail(Order o) {
        return String.format(
            "Tracking ID: %s\nItem: %s\nStatus: %s\nRoute: %s → %s\n" +
            "Destination City: %s\nDestination Coordinates: %.4f, %.4f\n" +
            "Estimated Delivery: %s\nDriver: %s\nDelay: %d minutes",
            o.getTrackingId(), o.getItem(), o.getStatus(),
            o.getSourceHub(), o.getDestHub(), o.getDestCity(),
            o.getDestLat(), o.getDestLon(),
            o.getEstimatedDelivery(), o.getAssignedDriver(), o.getDelayMinutes()
        );
    }
}
