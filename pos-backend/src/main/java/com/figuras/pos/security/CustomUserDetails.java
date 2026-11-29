package com.figuras.pos.security;

import com.figuras.pos.entity.Usuario;
import com.figuras.pos.entity.enums.RolNombre;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
public class CustomUserDetails implements UserDetails {

    private final Usuario usuario;

    public CustomUserDetails(Usuario usuario) {
        this.usuario = usuario;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name()));
    }

    @Override public String getPassword() { return usuario.getPassword(); }
    @Override public String getUsername() { return usuario.getCorreo(); }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return usuario.getActivo(); }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return usuario.getActivo(); }

    public Long getId() { return usuario.getId(); }
    public String getRun() { return usuario.getRun(); }
    public String getNombre() { return usuario.getNombre(); }
    public String getCorreo() { return usuario.getCorreo(); }
    public RolNombre getRol() { return usuario.getRol(); }
}