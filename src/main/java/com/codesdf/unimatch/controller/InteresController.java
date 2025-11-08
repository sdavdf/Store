// com.codesdf.unimatch.controller.InteresController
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

import java.util.*;

@RestController
@RequestMapping("/intereses")
@RequiredArgsConstructor
public class InteresController {

    private final InteresService interesService;
    private final UsuarioService usuarioService;

    private static List<String> toList(Collection<String> src) {
        return (src == null) ? null : new ArrayList<>(src);
    }

    @PostMapping("/mi-perfil")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> crearMisIntereses(
            @RequestBody CrearInteresRequest request,
            Authentication authentication) {

        String email = authentication.getName();
        Usuario usuario = usuarioService.obtenerPorEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Interes interes = interesService.obtenerPorUsuario(usuario)
                .orElse(new Interes());

        if (interes.getId() == null) interes.setUsuario(usuario);

        if (request.getMusica() != null)   interes.setMusica(toList(request.getMusica()));
        if (request.getDeportes() != null) interes.setDeportes(toList(request.getDeportes()));
        if (request.getHobbies() != null)  interes.setHobbies(toList(request.getHobbies()));
        if (request.getFiestas() != null)  interes.setFiestas(request.getFiestas());
        if (request.getNivelLimpieza() != null) interes.setNivelLimpieza(request.getNivelLimpieza());
        if (request.getPersonalidad() != null)  interes.setPersonalidad(request.getPersonalidad());
        if (request.getHorarioEstudio() != null) interes.setHorarioEstudio(request.getHorarioEstudio());

        Interes guardado = interesService.guardarIntereses(interes);
        return ResponseEntity.ok(guardado);
    }

    @GetMapping("/mi-perfil")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Interes> obtenerMisIntereses(Authentication authentication) {
        String email = authentication.getName();
        Usuario usuario = usuarioService.obtenerPorEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Interes interes = interesService.obtenerPorUsuario(usuario)
                .orElse(interesService.crearInteresesPorDefecto(usuario));

        return ResponseEntity.ok(interes);
    }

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

        if (interesRequest.getMusica() != null)   interes.setMusica(new ArrayList<>(interesRequest.getMusica()));
        if (interesRequest.getDeportes() != null) interes.setDeportes(new ArrayList<>(interesRequest.getDeportes()));
        if (interesRequest.getHobbies() != null)  interes.setHobbies(new ArrayList<>(interesRequest.getHobbies()));
        if (interesRequest.getFiestas() != null)  interes.setFiestas(interesRequest.getFiestas());
        if (interesRequest.getNivelLimpieza() != null) interes.setNivelLimpieza(interesRequest.getNivelLimpieza());
        if (interesRequest.getPersonalidad() != null)  interes.setPersonalidad(interesRequest.getPersonalidad());
        if (interesRequest.getHorarioEstudio() != null) interes.setHorarioEstudio(interesRequest.getHorarioEstudio());

        Interes actualizado = interesService.guardarIntereses(interes);
        return ResponseEntity.ok(actualizado);
    }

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
            if (interes.getHobbies() == null) interes.setHobbies(new ArrayList<>());
            interes.getHobbies().add(nuevoHobby.trim());
        }

        Interes actualizado = interesService.guardarIntereses(interes);
        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/mi-perfil")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, String>> eliminarMisIntereses(Authentication authentication) {
        String email = authentication.getName();
        Usuario usuario = usuarioService.obtenerPorEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        interesService.eliminarInteresesPorUsuario(usuario);
        return ResponseEntity.ok(Map.of("mensaje", "Intereses eliminados correctamente"));
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<Interes> obtenerInteresesUsuario(@PathVariable Long usuarioId) {
        Usuario usuario = usuarioService.obtenerEntidadPorId(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Interes interes = interesService.obtenerPorUsuario(usuario).orElse(null);
        return ResponseEntity.ok(interes);
    }

    public static class CrearInteresRequest {
        private Set<String> musica;
        private Set<String> deportes;
        private Set<String> hobbies;
        private Boolean fiestas;
        private String nivelLimpieza;
        private String personalidad;
        private String horarioEstudio;

        public Set<String> getMusica() { return musica; }
        public void setMusica(Set<String> musica) { this.musica = musica; }
        public Set<String> getDeportes() { return deportes; }
        public void setDeportes(Set<String> deportes) { this.deportes = deportes; }
        public Set<String> getHobbies() { return hobbies; }
        public void setHobbies(Set<String> hobbies) { this.hobbies = hobbies; }
        public Boolean getFiestas() { return fiestas; }
        public void setFiestas(Boolean fiestas) { this.fiestas = fiestas; }
        public String getNivelLimpieza() { return nivelLimpieza; }
        public void setNivelLimpieza(String nivelLimpieza) { this.nivelLimpieza = nivelLimpieza; }
        public String getPersonalidad() { return personalidad; }
        public void setPersonalidad(String personalidad) { this.personalidad = personalidad; }
        public String getHorarioEstudio() { return horarioEstudio; }
        public void setHorarioEstudio(String horarioEstudio) { this.horarioEstudio = horarioEstudio; }
    }
}
