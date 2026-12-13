package com.beta.expedition.android.model;

public enum Role {
    CUSTOMER("Заказчик"),
    FORWARDER("Экспедитор"),
    CARRIER("Перевозчик"),
    ADMIN("Администратор");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public boolean isStaff() {
        return this == FORWARDER || this == ADMIN;
    }
}
