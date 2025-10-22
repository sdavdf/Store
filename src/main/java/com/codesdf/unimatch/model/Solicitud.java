package com.codesdf.unimatch.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "solicitudes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Solicitud {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "solicitante_id")
    private Usuario solicitante;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receptor_id")
    private Usuario receptor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "alojamiento_id")
    private Alojamiento alojamiento;

    private String mensaje;
    private LocalDateTime fechaSolicitud;
    private LocalDateTime fechaRespuesta;

    @Enumerated(EnumType.STRING)
    private EstadoSolicitud estado; // PENDIENTE, ACEPTADA, RECHAZADA, CANCELADA

    private String motivoRechazo;
    private Double ofertaPrecio; // Si quiere negociar el precio

    public enum EstadoSolicitud {
        PENDIENTE, ACEPTADA, RECHAZADA, CANCELADA
    }
}