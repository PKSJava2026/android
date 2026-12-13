package com.beta.expedition.android.model;

public enum CooperationStatus {
    NEW("Новая"),
    PROCESSED("Обработана"),
    CANCELLED("Отменена");

    private final String label;

    CooperationStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
