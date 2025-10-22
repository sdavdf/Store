package com.codesdf.unimatch.controller;

import com.codesdf.unimatch.model.Interes;
import com.codesdf.unimatch.model.Usuario;
import com.codesdf.unimatch.service.InteresService;
import com.codesdf.unimatch.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/intereses")
@RequiredArgsConstructor
public class InteresController {

    private final InteresService interesService;
    private final UsuarioService usuarioService;

    /**
     * Obtener mis intereses
     */
    @GetMapping("/mi-perfil")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Interes> obtenerMisIntereses(Authentication authentication) {
        String email = authentication.getName();
        Usuario usuario = usuarioService.obtenerPorEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Interes interes = interesService.obtenerPorUsuario(usuario)
                .orElseThrow(() -> new RuntimeException("Intereses no encontrados"));

        return ResponseEntity.ok(interes);
    }

    /**
     * Actualizar mis intereses
     */
    @PutMapping("/mi-perfil")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Interes> actualizarMisIntereses(
            @RequestBody Interes interesRequest,
            Authentication authentication) {

        String email = authentication.getName();
        Usuario usuario = usuarioService.obtenerPorEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Interes interes = interesService.obtenerPorUsuario(usuario)
                .orElse(interesService.crearInteresesPorDefecto(usuario));

        // Actualizar campos
        if (interesRequest.getMusica() != null)
            interes.setMusica(interesRequest.getMusica());
        if (interesRequest.getDeportes() != null)
            interes.setDeportes(interesRequest.getDeportes());
        if (interesRequest.getHobbies() != null)
            interes.setHobbies(interesRequest.getHobbies());
        if (interesRequest.getFiestas() != null)
            interes.setFiestas(interesRequest.getFiestas());
        if (interesRequest.getNivelLimpieza() != null)
            interes.setNivelLimpieza(interesRequest.getNivelLimpieza());
        if (interesRequest.getPersonalidad() != null)
            interes.setPersonalidad(interesRequest.getPersonalidad());
        if (interesRequest.getHorarioEstudio() != null)
            interes.setHorarioEstudio(interesRequest.getHorarioEstudio());

        Interes actualizado = interesService.guardarIntereses(interes);
        return ResponseEntity.ok(actualizado);
    }

    /**
     * Agregar hobby a mis intereses
     */
    @PostMapping("/mi-perfil/hobbies")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Interes> agregarHobby(
            @RequestBody Map<String, String> request,
            Authentication authentication) {

        String email = authentication.getName();
        Usuario usuario = usuarioService.obtenerPorEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Interes interes = interesService.obtenerPorUsuario(usuario)
                .orElse(interesService.crearInteresesPorDefecto(usuario));

        String nuevoHobby = request.get("hobby");
        if (nuevoHobby != null && !nuevoHobby.trim().isEmpty()) {
            interes.getHobbies().add(nuevoHobby);
        }

        Interes actualizado = interesService.guardarIntereses(interes);
        return ResponseEntity.ok(actualizado);
    }

    /**
     * Obtener intereses de un usuario (público)
     */
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<Interes> obtenerInteresesUsuario(@PathVariable Long usuarioId) {
        Interes interes = interesService.obtenerPorUsuarioId(usuarioId)
                .orElseThrow(() -> new RuntimeException("Intereses no encontrados"));
        return ResponseEntity.ok(interes);
    }
}