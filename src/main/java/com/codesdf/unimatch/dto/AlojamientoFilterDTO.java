package com.codesdf.unimatch.dto;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Set;

@Data
public class AlojamientoFilterDTO {

    private Long id;
    private String nombre;
    private Double precio;
    private Double distancia;
    private Integer habitaciones;
    private String direccion;

    private Long publicadorId;
    private String publicadorNombre;

    private LocalDateTime fechaPublicacion;
}
