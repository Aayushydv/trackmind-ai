package com.trackmind.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

// ================================================================
// CUSTOMER
// ================================================================
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "customers")
public class Customer {
    @Id
    private String id;

    private String name;

    @Indexed(unique = true)
    private String phone;     // Used for identity resolution (like LogiNexus)

    private String email;
    private String tier;      // STANDARD, PREMIUM, VIP
    private LocalDateTime createdAt;
}
