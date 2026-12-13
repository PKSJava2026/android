package com.beta.expedition.android.model;

public enum OrderSort {
    DATE("По дате"),
    STATUS("По статусу"),
    WEIGHT("По весу");

    private final String label;

    OrderSort(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
