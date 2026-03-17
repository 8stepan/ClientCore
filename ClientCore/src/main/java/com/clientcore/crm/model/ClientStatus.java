package com.clientcore.crm.model;

public enum ClientStatus {
    ACTIVE("Активный"),
    INACTIVE("Неактивный"),
    PENDING("В ожидании");

    private final String displayName;

    ClientStatus(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
