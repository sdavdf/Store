package com.codesdf.unimatch.controller;

import com.codesdf.unimatch.dto.AlojamientoResumenDTO;
import com.codesdf.unimatch.model.Usuario;
import com.codesdf.unimatch.service.FavoritoService;
import com.codesdf.unimatch.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/favoritos")
@RequiredArgsConstructor
public class FavoritoController {

    private final FavoritoService favoritoService;
    private final UsuarioService usuarioService;

    private Long currentUserId(Authentication authentication) {
        String email = authentication.getName();
        Usuario u = usuarioService.obtenerPorEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return u.getId();
    }

    /** GET /api/favoritos/{alojamientoId}/es-favorito  -> { esFavorito: true|false } */
    @GetMapping("/{alojamientoId}/es-favorito")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Boolean>> esFavorito(
            @PathVariable Long alojamientoId,
            Authentication authentication
    ) {
        Long userId = currentUserId(authentication);
        boolean esFav = favoritoService.esFavorito(userId, alojamientoId);
        return ResponseEntity.ok(Map.of("esFavorito", esFav));
    }

    /** POST /api/favoritos/{alojamientoId}  */
    @PostMapping("/{alojamientoId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, String>> add(
            @PathVariable Long alojamientoId,
            Authentication authentication
    ) {
        Long userId = currentUserId(authentication);
        favoritoService.agregarFavorito(userId, alojamientoId);
        return ResponseEntity.ok(Map.of("mensaje", "Alojamiento guardado en favoritos"));
    }

    /** DELETE /api/favoritos/{alojamientoId} */
    @DeleteMapping("/{alojamientoId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, String>> remove(
            @PathVariable Long alojamientoId,
            Authentication authentication
    ) {
        Long userId = currentUserId(authentication);
        favoritoService.quitarFavorito(userId, alojamientoId);
        return ResponseEntity.ok(Map.of("mensaje", "Alojamiento eliminado de favoritos"));
    }

    /** GET /api/favoritos/mis -> List<AlojamientoResumenDTO> */
    @GetMapping("/mis")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<AlojamientoResumenDTO>> misFavoritos(Authentication authentication) {
        Long userId = currentUserId(authentication);
        return ResponseEntity.ok(favoritoService.listarMisFavoritos(userId));
    }
}
