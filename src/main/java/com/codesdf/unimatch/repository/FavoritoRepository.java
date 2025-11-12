package com.codesdf.unimatch.repository;

import com.codesdf.unimatch.model.Favorito;
import com.codesdf.unimatch.model.Usuario;
import com.codesdf.unimatch.model.Alojamiento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FavoritoRepository extends JpaRepository<Favorito, Long> {

    boolean existsByUsuarioIdAndAlojamientoId(Long usuarioId, Long alojamientoId);

    Optional<Favorito> findByUsuarioIdAndAlojamientoId(Long usuarioId, Long alojamientoId);

    List<Favorito> findByUsuarioOrderByCreatedAtDesc(Usuario usuario);

    List<Favorito> findByUsuarioIdOrderByCreatedAtDesc(Long usuarioId);
}
