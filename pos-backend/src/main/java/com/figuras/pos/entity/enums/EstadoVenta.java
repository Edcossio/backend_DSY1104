package com.figuras.pos.entity.enums;

public enum EstadoVenta {
    EMITIDA("Emitida"),
    ANULADA("Anulada");

    private final String displayName;
    EstadoVenta(String displayName) { this.displayName = displayName; }
    public String getDisplayName() { return displayName; }
}