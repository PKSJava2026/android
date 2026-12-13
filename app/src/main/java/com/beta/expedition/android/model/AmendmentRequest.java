package com.beta.expedition.android.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class AmendmentRequest {
    private BigDecimal price;
    private String terms;
    private LocalDate startDate;
    private LocalDate endDate;

    public AmendmentRequest() {}

    public AmendmentRequest(BigDecimal price, String terms, LocalDate startDate, LocalDate endDate) {
        this.price = price;
        this.terms = terms;
        this.startDate = startDate;
        this.endDate = endDate;
    }
}
