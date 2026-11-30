package com.figuras.pos.controller;

import com.figuras.pos.dto.request.RegisterRequest;
import com.figuras.pos.dto.request.UsuarioRequest;
import com.figuras.pos.dto.response.ApiResponseDTO;
import com.figuras.pos.dto.response.UsuarioResponse;
import com.figuras.pos.entity.enums.RolNombre;
import com.figuras.pos.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/usuarios")  // ← Sin /api
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "Gestión de usuarios y roles (solo ADMINISTRADOR)")
@SecurityRequirement(name = "bearerAuth")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Crear usuario", description = "Registra nuevo usuario con rol asignado (ADMIN/VENDEDOR/CLIENTE)")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Usuario creado"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos (RUN, email, password)"),
        @ApiResponse(responseCode = "409", description = "RUN o email ya registrado"),
        @ApiResponse(responseCode = "403", description = "Solo ADMINISTRADOR")
    })
    public ResponseEntity<ApiResponseDTO<UsuarioResponse>> crear(
            @Valid @RequestBody RegisterRequest request
    ) {
        // 🔒 Usa toEntityForAdmin que respeta el rol enviado (endpoint protegido)
        return ResponseEntity.status(201).body(ApiResponseDTO.created("Usuario creado", usuarioService.registrarAdmin(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Actualizar usuario", description = "Modifica datos de usuario (email, rol, dirección, etc.)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Usuario actualizado"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
        @ApiResponse(responseCode = "403", description = "Solo ADMINISTRADOR")
    })
    public ResponseEntity<ApiResponseDTO<UsuarioResponse>> actualizar(
            @Parameter(description = "ID del usuario", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody UsuarioRequest request
    ) {
        return ResponseEntity.ok(ApiResponseDTO.<UsuarioResponse>ok("Usuario actualizado", usuarioService.actualizar(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Eliminar usuario", description = "Elimina usuario del sistema (no permite auto-eliminación)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Usuario eliminado"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
        @ApiResponse(responseCode = "403", description = "Solo ADMINISTRADOR"),
        @ApiResponse(responseCode = "400", description = "No puedes eliminar tu propia cuenta activa")
    })
    public ResponseEntity<ApiResponseDTO<Void>> eliminar(
            @Parameter(description = "ID del usuario", example = "1")
            @PathVariable Long id
    ) {
        usuarioService.eliminar(id);
        return ResponseEntity.ok(ApiResponseDTO.<Void>ok("Usuario eliminado", null));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Listar todos los usuarios", description = "Lista completa ordenada por fecha de creación descendente")
    public ResponseEntity<ApiResponseDTO<List<UsuarioResponse>>> listarTodos() {
        return ResponseEntity.ok(ApiResponseDTO.<List<UsuarioResponse>>ok("Usuarios", usuarioService.listarTodos()));
    }

    @GetMapping("/rol/{rol}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Listar usuarios por rol", description = "Filtra usuarios por rol específico")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Usuarios filtrados"),
        @ApiResponse(responseCode = "400", description = "Rol inválido")
    })
    public ResponseEntity<ApiResponseDTO<List<UsuarioResponse>>> listarPorRol(
            @Parameter(description = "Rol a filtrar", example = "VENDEDOR", schema = @Schema(allowableValues = {"ADMINISTRADOR", "VENDEDOR", "CLIENTE"}))
            @PathVariable String rol
    ) {
        return ResponseEntity.ok(ApiResponseDTO.<List<UsuarioResponse>>ok("Usuarios", usuarioService.listarPorRol(RolNombre.valueOf(rol.toUpperCase()))));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Obtener usuario por ID", description = "Detalle completo de un usuario")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ResponseEntity<ApiResponseDTO<UsuarioResponse>> obtener(
            @Parameter(description = "ID del usuario", example = "1")
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(ApiResponseDTO.<UsuarioResponse>ok("Usuario", usuarioService.obtenerPorId(id)));
    }
}