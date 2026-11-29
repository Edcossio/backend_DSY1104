package com.figuras.pos.entity.enums;

public enum RolNombre {
    ADMINISTRADOR("Administrador"),
    VENDEDOR("Vendedor"),
    CLIENTE("Cliente");

    private final String displayName;

    RolNombre(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static RolNombre fromString(String value) {
        for (RolNombre rol : values()) {
            if (rol.name().equalsIgnoreCase(value) || rol.displayName.equalsIgnoreCase(value)) {
                return rol;
            }
        }
        throw new IllegalArgumentException("Rol no válido: " + value);
    }
}