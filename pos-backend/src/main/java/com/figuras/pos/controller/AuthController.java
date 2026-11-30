package com.figuras.pos.controller;

import com.figuras.pos.dto.request.LoginRequest;
import com.figuras.pos.dto.request.RegisterRequest;
import com.figuras.pos.dto.response.ApiResponseDTO;
import com.figuras.pos.dto.response.JwtResponse;
import com.figuras.pos.security.CustomUserDetails;
import com.figuras.pos.service.UsuarioService;
import com.figuras.pos.config.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")  // Sin /api para coincidir con SecurityConfig
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UsuarioService usuarioService;
    private final JwtUtil jwtUtil;

    @PostMapping("/login")
    public ResponseEntity<ApiResponseDTO<JwtResponse>> login(@Valid @RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getCorreo(), request.getPassword())
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        String token = jwtUtil.generateToken(userDetails);
        String refreshToken = jwtUtil.generateRefreshToken(userDetails);

        JwtResponse response = JwtResponse.builder()
                .token(token)
                .refreshToken(refreshToken)
                .id(userDetails.getId())
                .run(userDetails.getRun())
                .nombre(userDetails.getNombre())
                .correo(userDetails.getUsername())
                .rol(userDetails.getRol())
                .build();

        return ResponseEntity.ok(ApiResponseDTO.ok("Login exitoso", response));
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponseDTO<JwtResponse>> register(@Valid @RequestBody RegisterRequest request) {
        // 🔒 El servicio usa UsuarioMapper.toEntity que fuerza rol CLIENTE
        usuarioService.registrar(request);

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getCorreo(), request.getPassword())
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        String token = jwtUtil.generateToken(userDetails);
        String refreshToken = jwtUtil.generateRefreshToken(userDetails);

        JwtResponse response = JwtResponse.builder()
                .token(token)
                .refreshToken(refreshToken)
                .id(userDetails.getId())
                .run(userDetails.getRun())
                .nombre(userDetails.getNombre())
                .correo(userDetails.getUsername())
                .rol(userDetails.getRol())
                .build();

        return ResponseEntity.status(201).body(ApiResponseDTO.created("Registro exitoso", response));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponseDTO<JwtResponse>> refresh(@RequestHeader("Authorization") String authHeader) {
        String refreshToken = authHeader.substring(7);
        String username = jwtUtil.extractUsername(refreshToken);

        if (jwtUtil.validateToken(refreshToken,
                new org.springframework.security.core.userdetails.User(username, "", java.util.List.of()))) {

            var userDetails = usuarioService.obtenerEntidadPorCorreo(username);
            String newToken = jwtUtil.generateToken(new CustomUserDetails(userDetails));
            String newRefreshToken = jwtUtil.generateRefreshToken(new CustomUserDetails(userDetails));

            JwtResponse response = JwtResponse.builder()
                    .token(newToken)
                    .refreshToken(newRefreshToken)
                    .id(userDetails.getId())
                    .run(userDetails.getRun())
                    .nombre(userDetails.getNombre())
                    .correo(userDetails.getCorreo())
                    .rol(userDetails.getRol())
                    .build();

            return ResponseEntity.ok(ApiResponseDTO.ok("Token renovado", response));
        }

        return ResponseEntity.status(401).body(ApiResponseDTO.error("Refresh token inválido", 401));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponseDTO<JwtResponse>> me(Authentication authentication) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        var usuario = usuarioService.obtenerEntidadPorId(userDetails.getId());

        JwtResponse response = JwtResponse.builder()
                .id(usuario.getId())
                .run(usuario.getRun())
                .nombre(usuario.getNombre())
                .correo(usuario.getCorreo())
                .rol(usuario.getRol())
                .build();

        return ResponseEntity.ok(ApiResponseDTO.ok("Usuario actual", response));
    }
}