package com.codesdf.unimatch.repository;

import com.codesdf.unimatch.model.RolUsuario;
import com.codesdf.unimatch.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {


    Optional<Usuario> findByEmail(String email);

    // Buscar usuarios que tengan un rol específico
    @Query("SELECT u FROM Usuario u JOIN u.roles r WHERE r = :rol")
    List<Usuario> findByRol(@Param("rol") RolUsuario rol);
}