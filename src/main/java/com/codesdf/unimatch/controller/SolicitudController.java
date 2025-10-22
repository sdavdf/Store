package com.codesdf.unimatch.controller;

import com.codesdf.unimatch.model.Solicitud;
import com.codesdf.unimatch.model.Usuario;
import com.codesdf.unimatch.service.SolicitudService;
import com.codesdf.unimatch.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/solicitudes")
@RequiredArgsConstructor
public class SolicitudController {

    private final SolicitudService solicitudService;
    private final UsuarioService usuarioService;

    /**
     * Crear solicitud para un alojamiento
     */
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Solicitud> crearSolicitud(
            @RequestBody CrearSolicitudRequest request,
            Authentication authentication) {

        String email = authentication.getName();
        Usuario solicitante = usuarioService.obtenerPorEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Solicitud solicitud = solicitudService.crearSolicitud(
                solicitante.getId(),
                request.getAlojamientoId(),
                request.getMensaje(),
                request.getOfertaPrecio()
        );

        return ResponseEntity.ok(solicitud);
    }

    /**
     * Obtener mis solicitudes enviadas
     */
    @GetMapping("/enviadas")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Solicitud>> obtenerMisSolicitudesEnviadas(Authentication authentication) {
        String email = authentication.getName();
        Usuario usuario = usuarioService.obtenerPorEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        List<Solicitud> solicitudes = solicitudService.obtenerSolicitudesEnviadas(usuario.getId());
        return ResponseEntity.ok(solicitudes);
    }

    /**
     * Obtener solicitudes recibidas (para mis alojamientos)
     */
    @GetMapping("/recibidas")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Solicitud>> obtenerSolicitudesRecibidas(Authentication authentication) {
        String email = authentication.getName();
        Usuario usuario = usuarioService.obtenerPorEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        List<Solicitud> solicitudes = solicitudService.obtenerSolicitudesRecibidas(usuario.getId());
        return ResponseEntity.ok(solicitudes);
    }

    /**
     * Responder a una solicitud (aceptar/rechazar)
     */
    @PutMapping("/{solicitudId}/responder")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Solicitud> responderSolicitud(
            @PathVariable Long solicitudId,
            @RequestBody ResponderSolicitudRequest request,
            Authentication authentication) {

        // Verificar que el usuario es el receptor de la solicitud
        String email = authentication.getName();
        Usuario usuario = usuarioService.obtenerPorEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Solicitud solicitud = solicitudService.responderSolicitud(
                solicitudId,
                request.getEstado(),
                request.getMotivo()
        );

        return ResponseEntity.ok(solicitud);
    }

    /**
     * Cancelar mi solicitud
     */
    @PutMapping("/{solicitudId}/cancelar")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Solicitud> cancelarSolicitud(
            @PathVariable Long solicitudId,
            Authentication authentication) {

        String email = authentication.getName();
        Usuario usuario = usuarioService.obtenerPorEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Solicitud solicitud = solicitudService.responderSolicitud(
                solicitudId,
                Solicitud.EstadoSolicitud.CANCELADA,
                "Cancelada por el solicitante"
        );

        return ResponseEntity.ok(solicitud);
    }

    /**
     * Obtener estadísticas de solicitudes
     */
    @GetMapping("/estadisticas")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> obtenerEstadisticas(Authentication authentication) {
        String email = authentication.getName();
        Usuario usuario = usuarioService.obtenerPorEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Map<String, Object> estadisticas = Map.of(
                "pendientesRecibidas", solicitudService.contarSolicitudesPendientes(usuario.getId()),
                "aceptadasEnviadas", solicitudService.contarSolicitudesAceptadas(usuario.getId())
        );

        return ResponseEntity.ok(estadisticas);
    }

    // Clases internas para requests
    public static class CrearSolicitudRequest {
        private Long alojamientoId;
        private String mensaje;
        private Double ofertaPrecio;

        public Long getAlojamientoId() { return alojamientoId; }
        public void setAlojamientoId(Long alojamientoId) { this.alojamientoId = alojamientoId; }
        public String getMensaje() { return mensaje; }
        public void setMensaje(String mensaje) { this.mensaje = mensaje; }
        public Double getOfertaPrecio() { return ofertaPrecio; }
        public void setOfertaPrecio(Double ofertaPrecio) { this.ofertaPrecio = ofertaPrecio; }
    }

    public static class ResponderSolicitudRequest {
        private Solicitud.EstadoSolicitud estado;
        private String motivo;

        public Solicitud.EstadoSolicitud getEstado() { return estado; }
        public void setEstado(Solicitud.EstadoSolicitud estado) { this.estado = estado; }
        public String getMotivo() { return motivo; }
        public void setMotivo(String motivo) { this.motivo = motivo; }
    }
}