package com.figuras.pos.service;

import com.figuras.pos.dto.request.RegisterRequest;
import com.figuras.pos.dto.request.UsuarioRequest;
import com.figuras.pos.dto.response.UsuarioResponse;
import com.figuras.pos.entity.Usuario;
import com.figuras.pos.entity.enums.RolNombre;

import java.util.List;

public interface UsuarioService {
    UsuarioResponse registrar(RegisterRequest request);
    UsuarioResponse registrarAdmin(RegisterRequest request); // Para uso por ADMIN en /usuarios
    UsuarioResponse actualizar(Long id, UsuarioRequest request);
    void eliminar(Long id);
    UsuarioResponse obtenerPorId(Long id);
    List<UsuarioResponse> listarTodos();
    List<UsuarioResponse> listarPorRol(RolNombre rol);
    Usuario obtenerEntidadPorCorreo(String correo);
    Usuario obtenerEntidadPorId(Long id);
    boolean validarClaveSupervisor(String correo, String passwordPlano);

    // 🔒 Nuevos métodos para anulación con supervisor (busca por password)
    boolean validarClaveSupervisor(String passwordPlano);
    String obtenerCorreoSupervisor(String passwordPlano);
}