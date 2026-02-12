package com.fdev.spmarket.model.enums;

public enum SaleState {
    REGISTERED("Registered"),
    VOIDED("Voided");

    private final String displayName;

    SaleState(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
