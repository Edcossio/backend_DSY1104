package com.figuras.pos.service.impl;

import com.figuras.pos.dto.request.RegisterRequest;
import com.figuras.pos.dto.request.UsuarioRequest;
import com.figuras.pos.dto.response.UsuarioResponse;
import com.figuras.pos.entity.Usuario;
import com.figuras.pos.entity.enums.RolNombre;
import com.figuras.pos.exception.BusinessException;
import com.figuras.pos.exception.ResourceNotFoundException;
import com.figuras.pos.mapper.UsuarioMapper;
import com.figuras.pos.repository.UsuarioRepository;
import com.figuras.pos.service.UsuarioService;
import com.figuras.pos.util.RunValidator;
import com.figuras.pos.util.EmailValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UsuarioResponse registrar(RegisterRequest request) {
        // Validar RUN chileno
        if (!RunValidator.esValido(request.getRun())) {
            throw new BusinessException("RUN inválido: debe tener entre 7-9 caracteres sin puntos ni guion (ej: 19011022K)");
        }

        // Validar correo dominios permitidos
        if (!EmailValidator.esDominioPermitido(request.getCorreo())) {
            throw new BusinessException("Solo se permiten dominios @duoc.cl, @gmail.com, @shinobi7.cl o @7shinobi.cl");
        }

        // Validar password
        if (request.getPassword().length() < 8 || request.getPassword().length() > 32) {
            throw new BusinessException("La contraseña debe tener entre 8 y 32 caracteres");
        }

        // Verificar duplicados
        if (usuarioRepository.existsByRun(request.getRun().toUpperCase().trim())) {
            throw new BusinessException("El RUN ya está registrado");
        }
        if (usuarioRepository.existsByCorreoIgnoreCase(request.getCorreo())) {
            throw new BusinessException("El correo ya está registrado");
        }

        String encodedPassword = passwordEncoder.encode(request.getPassword());
        // 🔒 Para registro público: SIEMPRE fuerza CLIENTE (via UsuarioMapper.toEntity)
        Usuario usuario = usuarioMapper.toEntity(request, encodedPassword);
        Usuario guardado = usuarioRepository.save(usuario);

        log.info("Usuario registrado (público): {} ({})", guardado.getCorreo(), guardado.getRol());
        return usuarioMapper.toResponse(guardado);
    }

    /**
     * Para uso por ADMIN en POST /usuarios - respeta el rol enviado
     * Endpoint protegido con @PreAuthorize("hasRole('ADMINISTRADOR')")
     */
    @Override
    public UsuarioResponse registrarAdmin(RegisterRequest request) {
        // Validar RUN chileno
        if (!RunValidator.esValido(request.getRun())) {
            throw new BusinessException("RUN inválido: debe tener entre 7-9 caracteres sin puntos ni guion (ej: 19011022K)");
        }

        // Validar correo dominios permitidos
        if (!EmailValidator.esDominioPermitido(request.getCorreo())) {
            throw new BusinessException("Solo se permiten dominios @duoc.cl, @gmail.com, @shinobi7.cl o @7shinobi.cl");
        }

        // Validar password
        if (request.getPassword().length() < 8 || request.getPassword().length() > 32) {
            throw new BusinessException("La contraseña debe tener entre 8 y 32 caracteres");
        }

        // Verificar duplicados
        if (usuarioRepository.existsByRun(request.getRun().toUpperCase().trim())) {
            throw new BusinessException("El RUN ya está registrado");
        }
        if (usuarioRepository.existsByCorreoIgnoreCase(request.getCorreo())) {
            throw new BusinessException("El correo ya está registrado");
        }

        String encodedPassword = passwordEncoder.encode(request.getPassword());
        // 🔓 Para admin: usa toEntityForAdmin que respeta el rol
        Usuario usuario = usuarioMapper.toEntityForAdmin(request, encodedPassword);
        Usuario guardado = usuarioRepository.save(usuario);

        log.info("Usuario creado por ADMIN: {} ({})", guardado.getCorreo(), guardado.getRol());
        return usuarioMapper.toResponse(guardado);
    }

    @Override
    public UsuarioResponse actualizar(Long id, UsuarioRequest request) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + id));

        if (request.getCorreo() != null && !request.getCorreo().equalsIgnoreCase(usuario.getCorreo())) {
            if (!EmailValidator.esDominioPermitido(request.getCorreo())) {
                throw new BusinessException("Solo se permiten dominios @duoc.cl, @gmail.com, @shinobi7.cl o @7shinobi.cl");
            }
            if (usuarioRepository.existsByCorreoIgnoreCase(request.getCorreo())) {
                throw new BusinessException("El correo ya está en uso");
            }
        }

        if (request.getRun() != null && !request.getRun().equalsIgnoreCase(usuario.getRun())) {
            if (!RunValidator.esValido(request.getRun())) {
                throw new BusinessException("RUN inválido");
            }
            if (usuarioRepository.existsByRun(request.getRun().toUpperCase().trim())) {
                throw new BusinessException("El RUN ya está en uso");
            }
        }

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            if (request.getPassword().length() < 8 || request.getPassword().length() > 32) {
                throw new BusinessException("La contraseña debe tener entre 8 y 32 caracteres");
            }
            usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        usuarioMapper.updateEntity(usuario, request);
        Usuario guardado = usuarioRepository.save(usuario);

        log.info("Usuario actualizado: {}", guardado.getCorreo());
        return usuarioMapper.toResponse(guardado);
    }

    @Override
    public void eliminar(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + id));

        usuarioRepository.delete(usuario);
        log.info("Usuario eliminado: {}", usuario.getCorreo());
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse obtenerPorId(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + id));
        return usuarioMapper.toResponse(usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarTodos() {
        return usuarioRepository.findByActivoTrueOrderByFechaCreacionDesc().stream()
                .map(usuarioMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarPorRol(RolNombre rol) {
        return usuarioRepository.findByRolAndActivoTrue(rol).stream()
                .map(usuarioMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Usuario obtenerEntidadPorCorreo(String correo) {
        return usuarioRepository.findByCorreoIgnoreCase(correo)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + correo));
    }

    @Override
    @Transactional(readOnly = true)
    public Usuario obtenerEntidadPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + id));
    }

    // Método original: valida correo + password
    @Override
    @Transactional(readOnly = true)
    public boolean validarClaveSupervisor(String correo, String passwordPlano) {
        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(correo).orElse(null);
        if (usuario == null || !usuario.getRol().equals(RolNombre.ADMINISTRADOR)) {
            return false;
        }
        return passwordEncoder.matches(passwordPlano, usuario.getPassword());
    }

    // 🔒 Nuevo: busca cualquier ADMINISTRADOR que coincida con la password
    @Override
    @Transactional(readOnly = true)
    public boolean validarClaveSupervisor(String passwordPlano) {
        List<Usuario> admins = usuarioRepository.findByRolAndActivoTrue(RolNombre.ADMINISTRADOR);
        return admins.stream()
                .anyMatch(admin -> passwordEncoder.matches(passwordPlano, admin.getPassword()));
    }

    // 🔒 Nuevo: retorna el correo del ADMINISTRADOR que coincide con la password
    @Override
    @Transactional(readOnly = true)
    public String obtenerCorreoSupervisor(String passwordPlano) {
        List<Usuario> admins = usuarioRepository.findByRolAndActivoTrue(RolNombre.ADMINISTRADOR);
        Optional<Usuario> supervisor = admins.stream()
                .filter(admin -> passwordEncoder.matches(passwordPlano, admin.getPassword()))
                .findFirst();
        return supervisor.map(Usuario::getCorreo).orElse("admin@sistema.cl");
    }
}