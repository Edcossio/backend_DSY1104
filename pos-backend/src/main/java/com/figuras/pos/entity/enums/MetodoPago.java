package com.figuras.pos.entity.enums;

public enum MetodoPago {
    EFECTIVO("Efectivo"),
    DEBITO("Débito / Redcompra"),
    CREDITO("Tarjeta de Crédito"),
    TRANSFERENCIA("Transferencia Bancaria");

    private final String displayName;
    MetodoPago(String displayName) { this.displayName = displayName; }
    public String getDisplayName() { return displayName; }
}
