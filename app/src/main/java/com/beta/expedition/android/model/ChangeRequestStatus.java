package com.beta.expedition.android.model;

public enum ChangeRequestStatus {
    PENDING("Ожидает"),
    ACCEPTED("Принят"),
    REJECTED("Отклонён"),
    CANCELLED("Отменён");

    private final String label;

    ChangeRequestStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
