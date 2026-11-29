package com.figuras.pos.entity.enums;

public enum EstadoTurno {
    ABIERTO("Abierto"),
    CERRADO("Cerrado");

    private final String displayName;

    EstadoTurno(String displayName) {
        this.displayName = displayName;
    }
    public String getDisplayName() { return displayName; }
}