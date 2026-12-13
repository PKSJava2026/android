package com.beta.expedition.android.model;

public enum ContractKind {
    CUSTOMER("С заказчиком"),
    CARRIER("С перевозчиком");

    private final String label;

    ContractKind(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public String pathSegment() {
        return this == CUSTOMER ? "customer-contracts" : "carrier-contracts";
    }
}
