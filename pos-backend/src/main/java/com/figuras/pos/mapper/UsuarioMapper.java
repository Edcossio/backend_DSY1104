package com.figuras.pos.mapper;

import com.figuras.pos.dto.request.RegisterRequest;
import com.figuras.pos.dto.request.UsuarioRequest;
import com.figuras.pos.dto.response.UsuarioResponse;
import com.figuras.pos.entity.Usuario;
import com.figuras.pos.entity.enums.RolNombre;
import org.springframework.stereotype.Component;

@Component
public class UsuarioMapper {

    /**
     * Para registro público (/auth/register): SIEMPRE fuerza rol CLIENTE por seguridad.
     * No se permite que el cliente envíe rol en el JSON.
     */
    public Usuario toEntity(RegisterRequest request, String encodedPassword) {
        return Usuario.builder()
                .run(request.getRun().toUpperCase().trim())
                .nombre(request.getNombre().trim())
                .correo(request.getCorreo().toLowerCase().trim())
                .password(encodedPassword)
                .rol(RolNombre.CLIENTE) // 🔒 SEGURIDAD: Forzar siempre CLIENTE en registro público
                .direccion(request.getDireccion())
                .region(request.getRegion())
                .comuna(request.getComuna())
                .telefono(request.getTelefono())
                .activo(true)
                .build();
    }

    /**
     * Para creación por ADMIN (/api/usuarios): respeta el rol enviado en el request.
     * Este endpoint ya está protegido con @PreAuthorize("hasRole('ADMINISTRADOR')")
     */
    public Usuario toEntityForAdmin(RegisterRequest request, String encodedPassword) {
        return Usuario.builder()
                .run(request.getRun().toUpperCase().trim())
                .nombre(request.getNombre().trim())
                .correo(request.getCorreo().toLowerCase().trim())
                .password(encodedPassword)
                .rol(request.getRol() != null ? request.getRol() : RolNombre.CLIENTE)
                .direccion(request.getDireccion())
                .region(request.getRegion())
                .comuna(request.getComuna())
                .telefono(request.getTelefono())
                .activo(true)
                .build();
    }

    public UsuarioResponse toResponse(Usuario entity) {
        return UsuarioResponse.builder()
                .id(entity.getId())
                .run(entity.getRun())
                .nombre(entity.getNombre())
                .correo(entity.getCorreo())
                .rol(entity.getRol())
                .direccion(entity.getDireccion())
                .region(entity.getRegion())
                .comuna(entity.getComuna())
                .telefono(entity.getTelefono())
                .activo(entity.getActivo())
                .fechaCreacion(entity.getFechaCreacion())
                .fechaActualizacion(entity.getFechaActualizacion())
                .build();
    }

    public void updateEntity(Usuario entity, UsuarioRequest request) {
        if (request.getRun() != null) entity.setRun(request.getRun().toUpperCase().trim());
        if (request.getNombre() != null) entity.setNombre(request.getNombre().trim());
        if (request.getCorreo() != null) entity.setCorreo(request.getCorreo().toLowerCase().trim());
        if (request.getDireccion() != null) entity.setDireccion(request.getDireccion());
        if (request.getRegion() != null) entity.setRegion(request.getRegion());
        if (request.getComuna() != null) entity.setComuna(request.getComuna());
        if (request.getTelefono() != null) entity.setTelefono(request.getTelefono());
        if (request.getRol() != null) entity.setRol(request.getRol());
        if (request.getActivo() != null) entity.setActivo(request.getActivo());
    }
}