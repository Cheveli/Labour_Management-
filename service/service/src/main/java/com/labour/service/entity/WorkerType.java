package com.labour.service.entity;

public enum WorkerType {
    MAISTRY("Maistry (Men)"),
    LABOUR("Labour (Women)"),
    PARADAKU("Paradaku (Helpers)");

    private final String displayName;

    WorkerType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getCode() {
        return name();
    }
}
