package com.customercareai.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "businesses")
public class Business {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 160)
    private String name;
    @Column(name = "business_type", nullable = false, length = 40)
    private String businessType;
    @Column(nullable = false, length = 20)
    private String status = "ACTIVE";
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    protected Business() {}
    public Business(String name, String businessType) {
        this.name = name;
        this.businessType = businessType;
    }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getBusinessType() { return businessType; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
