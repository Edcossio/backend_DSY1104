package com.figuras.pos.entity.enums;

public enum AccionAuditoria {
    LOGIN("Login"),
    LOGOUT("Logout"),
    APERTURA_TURNO("Apertura Turno"),
    CIERRE_TURNO("Cierre Turno"),
    ARQUEO_CAJA("Arqueo Caja"),
    VENTA_REGISTRADA("Venta Registrada"),
    BOLETA_ANULADA("Boleta Anulada"),
    BOLETA_REIMPRESA("Boleta Reimpresa"),
    PRODUCTO_CREADO("Producto Creado"),
    PRODUCTO_ACTUALIZADO("Producto Actualizado"),
    PRODUCTO_ELIMINADO("Producto Eliminado"),
    USUARIO_CREADO("Usuario Creado"),
    USUARIO_ACTUALIZADO("Usuario Actualizado"),
    USUARIO_ELIMINADO("Usuario Eliminado");

    private final String displayName;
    AccionAuditoria(String displayName) { this.displayName = displayName; }
    public String getDisplayName() { return displayName; }
}