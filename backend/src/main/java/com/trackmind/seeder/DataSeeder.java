package com.trackmind.seeder;

import com.trackmind.model.*;
import com.trackmind.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
//import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Seeds MongoDB with sample data for demo/testing
 * Only runs if collections are empty
 *
 * CHANGE THIS: Replace sample data with your own realistic test data
 * Particularly: phone numbers, names, cities, hub names
 */
@Slf4j
@Component
@org.springframework.core.annotation.Order(1) // Run before PolicyVectorizer
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;
    private final TripHistoryRepository tripHistoryRepository;

    @Override
    public void run(ApplicationArguments args) {
        if (customerRepository.count() > 0) {
            log.info("Database already seeded. Skipping.");
            return;
        }

        log.info("Seeding MongoDB with sample data...");
        seedCustomers();
        seedOrders();
        seedTripHistory();
        log.info("✅ MongoDB seeded successfully.");
    }

    private void seedCustomers() {
        // CHANGE THIS: Add your own test customers
        List<Customer> customers = List.of(
            Customer.builder()
                .id("CUST001")
                .name("Rahul Sharma")
                .phone("9999999999")    // CHANGE THIS - test phone number
                .email("rahul@example.com")
                .tier("PREMIUM")
                .createdAt(LocalDateTime.now().minusDays(90))
                .build(),

            Customer.builder()
                .id("CUST002")
                .name("Priya Patel")
                .phone("8888888888")    // CHANGE THIS
                .email("priya@example.com")
                .tier("STANDARD")
                .createdAt(LocalDateTime.now().minusDays(30))
                .build(),

            Customer.builder()
                .id("CUST003")
                .name("Arjun Mehta")
                .phone("7777777777")    // CHANGE THIS
                .email("arjun@example.com")
                .tier("VIP")
                .createdAt(LocalDateTime.now().minusDays(180))
                .build()
        );
        customerRepository.saveAll(customers);
        log.info("Seeded {} customers", customers.size());
    }

    private void seedOrders() {
        // CHANGE THIS: Add realistic orders matching your customers
        List<Order> orders = List.of(

            // Rahul has 2 orders (triggers HITL ambiguity resolution)
            Order.builder()
                .id("ORD001")
                .customerId("CUST001")
                .customerPhone("9999999999")
                .trackingId("TRK00001234")
                .item("Samsung Galaxy S24 Ultra")
                .status("IN_TRANSIT")
                .sourceHub("Delhi Hub")
                .destHub("Mumbai Hub")
                .destCity("Mumbai")
                .destLat(19.0760)       // Mumbai coordinates
                .destLon(72.8777)
                .assignedDriver("Vikram Singh")
                .estimatedDelivery("2026-04-06")
                .delayMinutes(0)
                .createdAt(LocalDateTime.now().minusDays(2))
                .updatedAt(LocalDateTime.now())
                .build(),

            Order.builder()
                .id("ORD002")
                .customerId("CUST001")
                .customerPhone("9999999999")
                .trackingId("TRK00005678")
                .item("Apple MacBook Pro M3")
                .status("DELAYED")
                .sourceHub("Bangalore Hub")
                .destHub("Delhi Hub")
                .destCity("Delhi")
                .destLat(28.6139)       // Delhi coordinates
                .destLon(77.2090)
                .assignedDriver("Rajesh Kumar")
                .estimatedDelivery("2026-04-04")
                .delayMinutes(180)      // 3 hour delay
                .createdAt(LocalDateTime.now().minusDays(5))
                .updatedAt(LocalDateTime.now())
                .build(),

            // Priya has 1 order (no ambiguity)
            Order.builder()
                .id("ORD003")
                .customerId("CUST002")
                .customerPhone("8888888888")
                .trackingId("TRK00009012")
                .item("Nike Running Shoes")
                .status("OUT_FOR_DELIVERY")
                .sourceHub("Mumbai Hub")
                .destHub("Pune Hub")
                .destCity("Pune")
                .destLat(18.5204)       // Pune coordinates
                .destLon(73.8567)
                .assignedDriver("Suresh Patil")
                .estimatedDelivery("2026-04-04")
                .delayMinutes(0)
                .createdAt(LocalDateTime.now().minusDays(1))
                .updatedAt(LocalDateTime.now())
                .build(),

            // Arjun has 1 delivered order
            Order.builder()
                .id("ORD004")
                .customerId("CUST003")
                .customerPhone("7777777777")
                .trackingId("TRK00003456")
                .item("Sony WH-1000XM5 Headphones")
                .status("DELIVERED")
                .sourceHub("Chennai Hub")
                .destHub("Bangalore Hub")
                .destCity("Bangalore")
                .destLat(12.9716)       // Bangalore coordinates
                .destLon(77.5946)
                .assignedDriver("Karthik Raju")
                .estimatedDelivery("2026-04-02")
                .actualDelivery("2026-04-02")
                .delayMinutes(0)
                .createdAt(LocalDateTime.now().minusDays(7))
                .updatedAt(LocalDateTime.now().minusDays(2))
                .build()
        );
        orderRepository.saveAll(orders);
        log.info("Seeded {} orders", orders.size());
    }

    private void seedTripHistory() {
        // Historical trip data for ETA prediction algorithm
        // CHANGE THIS: Add more routes relevant to your test cases
        // delayFactor = actualMinutes / estimatedMinutes
        List<TripHistory> trips = List.of(

            // Delhi → Mumbai route (historically moderate delay)
            TripHistory.builder().id(UUID.randomUUID().toString())
                .sourceHub("Delhi Hub").destHub("Mumbai Hub")
                .actualMinutes(1620).estimatedMinutes(1440)  // 27hrs actual vs 24hrs estimated
                .delayFactor(1.125).date("2026-03-15")
                .weatherCondition("CLEAR").trafficLevel("MEDIUM").build(),

            TripHistory.builder().id(UUID.randomUUID().toString())
                .sourceHub("Delhi Hub").destHub("Mumbai Hub")
                .actualMinutes(1800).estimatedMinutes(1440)
                .delayFactor(1.25).date("2026-03-20")
                .weatherCondition("RAIN").trafficLevel("HIGH").build(),

            TripHistory.builder().id(UUID.randomUUID().toString())
                .sourceHub("Delhi Hub").destHub("Mumbai Hub")
                .actualMinutes(1500).estimatedMinutes(1440)
                .delayFactor(1.042).date("2026-03-25")
                .weatherCondition("CLEAR").trafficLevel("LOW").build(),

            // Bangalore → Delhi route (historically high delay)
            TripHistory.builder().id(UUID.randomUUID().toString())
                .sourceHub("Bangalore Hub").destHub("Delhi Hub")
                .actualMinutes(2160).estimatedMinutes(1680)
                .delayFactor(1.286).date("2026-03-10")
                .weatherCondition("CLEAR").trafficLevel("HIGH").build(),

            TripHistory.builder().id(UUID.randomUUID().toString())
                .sourceHub("Bangalore Hub").destHub("Delhi Hub")
                .actualMinutes(2400).estimatedMinutes(1680)
                .delayFactor(1.429).date("2026-03-18")
                .weatherCondition("STORM").trafficLevel("HIGH").build(),

            // Mumbai → Pune route (historically on time)
            TripHistory.builder().id(UUID.randomUUID().toString())
                .sourceHub("Mumbai Hub").destHub("Pune Hub")
                .actualMinutes(180).estimatedMinutes(180)
                .delayFactor(1.0).date("2026-03-22")
                .weatherCondition("CLEAR").trafficLevel("LOW").build(),

            TripHistory.builder().id(UUID.randomUUID().toString())
                .sourceHub("Mumbai Hub").destHub("Pune Hub")
                .actualMinutes(200).estimatedMinutes(180)
                .delayFactor(1.111).date("2026-03-28")
                .weatherCondition("RAIN").trafficLevel("MEDIUM").build(),

            // Chennai → Bangalore route
            TripHistory.builder().id(UUID.randomUUID().toString())
                .sourceHub("Chennai Hub").destHub("Bangalore Hub")
                .actualMinutes(360).estimatedMinutes(360)
                .delayFactor(1.0).date("2026-03-12")
                .weatherCondition("CLEAR").trafficLevel("LOW").build()
        );
        tripHistoryRepository.saveAll(trips);
        log.info("Seeded {} trip history records", trips.size());
    }
}
