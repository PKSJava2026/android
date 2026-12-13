package com.beta.expedition.android.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ContractDto {
    private Long id;
    private ContractKind kind;
    private Long orderId;
    private OrderStatus orderStatus;
    private Long counterpartyId;
    private String counterpartyNickname;
    private Long forwarderId;
    private String forwarderNickname;
    private BigDecimal price;
    private String terms;
    private LocalDate startDate;
    private LocalDate endDate;
    private ContractStatus status;
    private OffsetDateTime createdAt;

    public ContractDto() {}

    public Long id() { return id; }
    public ContractKind kind() { return kind; }
    public Long orderId() { return orderId; }
    public OrderStatus orderStatus() { return orderStatus; }
    public Long counterpartyId() { return counterpartyId; }
    public String counterpartyNickname() { return counterpartyNickname; }
    public Long forwarderId() { return forwarderId; }
    public String forwarderNickname() { return forwarderNickname; }
    public BigDecimal price() { return price; }
    public String terms() { return terms; }
    public LocalDate startDate() { return startDate; }
    public LocalDate endDate() { return endDate; }
    public ContractStatus status() { return status; }
    public OffsetDateTime createdAt() { return createdAt; }
}
