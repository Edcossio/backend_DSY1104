package com.figuras.pos.entity;

import com.figuras.pos.entity.enums.RolNombre;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "usuarios", uniqueConstraints = {
    @UniqueConstraint(columnNames = "correo"),
    @UniqueConstraint(columnNames = "run")
})
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class Usuario implements UserDetails {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank @Size(min = 7, max = 9) @Column(nullable = false, unique = true, length = 12)
    private String run;

    @NotBlank @Size(max = 100) @Column(nullable = false, length = 100)
    private String nombre;

    @NotBlank @Email @Size(max = 100) @Column(nullable = false, unique = true, length = 100)
    private String correo;

    @NotBlank @Size(min = 8, max = 100) @Column(nullable = false, length = 100)
    private String password;

    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    @Builder.Default private RolNombre rol = RolNombre.CLIENTE;

    @Size(max = 200) @Column(length = 200) private String direccion;
    @Size(max = 50) @Column(length = 50) private String region;
    @Size(max = 50) @Column(length = 50) private String comuna;
    @Size(max = 20) @Column(length = 20) private String telefono;

    @Column(name = "activo", nullable = false) @Builder.Default private Boolean activo = true;

    @CreationTimestamp @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;
    @UpdateTimestamp @Column(name = "fecha_actualizacion") private LocalDateTime fechaActualizacion;

    @Override public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol.name()));
    }
    @Override public String getUsername() { return correo; }
    @Override public String getPassword() { return password; } // ← IMPORTANTE
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return activo; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return activo; }
}