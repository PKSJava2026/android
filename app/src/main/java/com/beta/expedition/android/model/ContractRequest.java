package com.beta.expedition.android.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ContractRequest {
    private Long orderId;
    private Long counterpartyId;
    private BigDecimal price;
    private String terms;
    private LocalDate startDate;
    private LocalDate endDate;

    public ContractRequest() {}

    public ContractRequest(Long orderId, Long counterpartyId, BigDecimal price,
                           String terms, LocalDate startDate, LocalDate endDate) {
        this.orderId = orderId;
        this.counterpartyId = counterpartyId;
        this.price = price;
        this.terms = terms;
        this.startDate = startDate;
        this.endDate = endDate;
    }
}
