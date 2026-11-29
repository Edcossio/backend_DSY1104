package com.figuras.pos.repository;

import com.figuras.pos.entity.Usuario;
import com.figuras.pos.entity.enums.RolNombre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByCorreoIgnoreCase(String correo);

    Optional<Usuario> findByRun(String run);

    boolean existsByCorreoIgnoreCase(String correo);

    boolean existsByRun(String run);

    @Query("SELECT u FROM Usuario u WHERE u.rol = :rol AND u.activo = true")
    List<Usuario> findByRolAndActivoTrue(@Param("rol") RolNombre rol);

    List<Usuario> findByActivoTrueOrderByFechaCreacionDesc();
}