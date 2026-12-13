package com.beta.expedition.android.model;

public enum ContractStatus {
    PENDING("Ожидает"),
    ACTIVE("Активен"),
    TERMINATED("Расторгнут"),
    COMPLETED("Завершён"),
    REJECTED("Отклонён");

    private final String label;

    ContractStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
