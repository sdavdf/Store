package com.codesdf.unimatch.controller;

import com.codesdf.unimatch.model.Preferencia;
import com.codesdf.unimatch.model.Usuario;
import com.codesdf.unimatch.service.PreferenciaService;
import com.codesdf.unimatch.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/preferencias")
@RequiredArgsConstructor
public class PreferenciaController {

    private final PreferenciaService preferenciaService;
    private final UsuarioService usuarioService;

    /**
     * Obtener mis preferencias
     */
    @GetMapping("/mi-perfil")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Preferencia> obtenerMisPreferencias(Authentication authentication) {
        String email = authentication.getName();
        Usuario usuario = usuarioService.obtenerPorEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Preferencia preferencia = preferenciaService.obtenerPorUsuario(usuario)
                .orElseThrow(() -> new RuntimeException("Preferencias no encontradas"));

        return ResponseEntity.ok(preferencia);
    }

    /**
     * Actualizar mis preferencias
     */
    @PutMapping("/mi-perfil")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Preferencia> actualizarMisPreferencias(
            @RequestBody Preferencia preferenciaRequest,
            Authentication authentication) {

        String email = authentication.getName();
        Usuario usuario = usuarioService.obtenerPorEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Preferencia preferencia = preferenciaService.obtenerPorUsuario(usuario)
                .orElse(preferenciaService.crearPreferenciasPorDefecto(usuario));

        // Actualizar campos
        if (preferenciaRequest.getPreferenciaUbicacion() != null)
            preferencia.setPreferenciaUbicacion(preferenciaRequest.getPreferenciaUbicacion());
        if (preferenciaRequest.getPresupuestoMax() != null)
            preferencia.setPresupuestoMax(preferenciaRequest.getPresupuestoMax());
        if (preferenciaRequest.getCompartirHabitacion() != null)
            preferencia.setCompartirHabitacion(preferenciaRequest.getCompartirHabitacion());
        if (preferenciaRequest.getFumador() != null)
            preferencia.setFumador(preferenciaRequest.getFumador());
        if (preferenciaRequest.getMascotasPermitidas() != null)
            preferencia.setMascotasPermitidas(preferenciaRequest.getMascotasPermitidas());
        if (preferenciaRequest.getHorasDormirPreferidas() != null)
            preferencia.setHorasDormirPreferidas(preferenciaRequest.getHorasDormirPreferidas());
        if (preferenciaRequest.getDistanciaMaxima() != null)
            preferencia.setDistanciaMaxima(preferenciaRequest.getDistanciaMaxima());
        if (preferenciaRequest.getTipoAlojamientoPreferido() != null)
            preferencia.setTipoAlojamientoPreferido(preferenciaRequest.getTipoAlojamientoPreferido());

        Preferencia actualizada = preferenciaService.guardarPreferencias(preferencia);
        return ResponseEntity.ok(actualizada);
    }

    /**
     * Obtener preferencias de un usuario (público)
     */
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<Preferencia> obtenerPreferenciasUsuario(@PathVariable Long usuarioId) {
        Preferencia preferencia = preferenciaService.obtenerPorUsuarioId(usuarioId)
                .orElseThrow(() -> new RuntimeException("Preferencias no encontradas"));
        return ResponseEntity.ok(preferencia);
    }
}