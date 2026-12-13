package com.beta.expedition.android.model;

public enum ContractSort {
    DATE("По дате"),
    STATUS("По статусу"),
    PRICE("По цене");

    private final String label;

    ContractSort(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
