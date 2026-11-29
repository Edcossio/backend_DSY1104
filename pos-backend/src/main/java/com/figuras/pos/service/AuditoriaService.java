package com.figuras.pos.service;

import com.figuras.pos.entity.LogAuditoria;
import com.figuras.pos.entity.enums.AccionAuditoria;

import java.util.List;

public interface AuditoriaService {
    void registrar(AccionAuditoria accion, String detalle, String usuarioCorreo, String ipAddress, String userAgent);
    List<LogAuditoria> listarPorUsuario(String correo);
    List<LogAuditoria> listarPorAccion(AccionAuditoria accion);
    List<LogAuditoria> listarPorFecha(java.time.LocalDateTime inicio, java.time.LocalDateTime fin);
}