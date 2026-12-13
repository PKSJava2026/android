package com.beta.expedition.android.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderDto {
    private Long id;
    private Long customerId;
    private String customerNickname;
    private String cargoDescription;
    private BigDecimal weightKg;
    private BigDecimal volumeM3;
    private String origin;
    private String destination;
    private LocalDate desiredDate;
    private OrderStatus status;
    private OffsetDateTime createdAt;

    public OrderDto() {}

    public Long id() { return id; }
    public Long customerId() { return customerId; }
    public String customerNickname() { return customerNickname; }
    public String cargoDescription() { return cargoDescription; }
    public BigDecimal weightKg() { return weightKg; }
    public BigDecimal volumeM3() { return volumeM3; }
    public String origin() { return origin; }
    public String destination() { return destination; }
    public LocalDate desiredDate() { return desiredDate; }
    public OrderStatus status() { return status; }
    public OffsetDateTime createdAt() { return createdAt; }
}
