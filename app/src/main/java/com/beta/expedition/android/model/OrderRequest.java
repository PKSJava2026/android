package com.beta.expedition.android.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class OrderRequest {
    private String cargoDescription;
    private BigDecimal weightKg;
    private BigDecimal volumeM3;
    private String origin;
    private String destination;
    private LocalDate desiredDate;

    public OrderRequest() {}

    public OrderRequest(String cargoDescription, BigDecimal weightKg, BigDecimal volumeM3,
                        String origin, String destination, LocalDate desiredDate) {
        this.cargoDescription = cargoDescription;
        this.weightKg = weightKg;
        this.volumeM3 = volumeM3;
        this.origin = origin;
        this.destination = destination;
        this.desiredDate = desiredDate;
    }
}
