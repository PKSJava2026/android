package com.beta.expedition.android.model;

public enum ChangeRequestType {
    AMEND("Изменение"),
    TERMINATE("Расторжение");

    private final String label;

    ChangeRequestType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
