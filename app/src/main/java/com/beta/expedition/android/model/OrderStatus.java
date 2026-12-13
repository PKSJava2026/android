package com.beta.expedition.android.model;

public enum OrderStatus {
    NEW("Новая"),
    CONTRACTED("Договорённость"),
    IN_TRANSIT("В пути"),
    DELIVERED("Доставлена"),
    CANCELLED("Отменена");

    private final String label;

    OrderStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
