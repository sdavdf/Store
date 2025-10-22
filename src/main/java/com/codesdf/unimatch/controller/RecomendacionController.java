package com.codesdf.unimatch.controller;

import com.codesdf.unimatch.dto.UsuarioDTO;
import com.codesdf.unimatch.dto.UsuarioPerfilDTO;
import com.codesdf.unimatch.model.Alojamiento;
import com.codesdf.unimatch.service.RecomendacionService;
import com.codesdf.unimatch.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/recomendaciones")
@RequiredArgsConstructor
public class RecomendacionController {

    private final RecomendacionService recomendacionService;
    private final UsuarioService usuarioService;

    /**
     * Obtener compañeros recomendados (retorna perfiles completos)
     */
    @GetMapping("/companeros")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<UsuarioPerfilDTO>> obtenerCompanerosRecomendados(Authentication authentication) {
        String email = authentication.getName();
        var usuario = usuarioService.obtenerPorEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        List<UsuarioPerfilDTO> recomendados = recomendacionService.recomendarCompaneros(usuario.getId());
        return ResponseEntity.ok(recomendados);
    }

    /**
     * Obtener alojamientos recomendados
     */
    @GetMapping("/alojamientos")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Alojamiento>> obtenerAlojamientosRecomendados(Authentication authentication) {
        String email = authentication.getName();
        var usuario = usuarioService.obtenerPorEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        List<Alojamiento> recomendados = recomendacionService.recomendarAlojamientos(usuario.getId());
        return ResponseEntity.ok(recomendados);
    }

    /**
     * Obtener todas las recomendaciones
     */
    @GetMapping("/dashboard")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> obtenerDashboardRecomendaciones(Authentication authentication) {
        String email = authentication.getName();
        var usuario = usuarioService.obtenerPorEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Map<String, Object> dashboard = Map.of(
                "companeros", recomendacionService.recomendarCompaneros(usuario.getId()),
                "alojamientos", recomendacionService.recomendarAlojamientos(usuario.getId()),
                "usuario", usuarioService.obtenerPerfilCompletoPorId(usuario.getId())
        );

        return ResponseEntity.ok(dashboard);
    }
}