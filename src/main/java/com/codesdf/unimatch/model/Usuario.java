package com.codesdf.unimatch.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "usuarios")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String email;
    private String password;
    private String telefono;

    // Perfil social
    private String fotoPerfil;
    private String genero;
    private Integer edad;
    private String carrera;
    private Integer semestre;
    private String bio;
    private LocalDateTime fechaRegistro;
    private LocalDateTime ultimaConexion;
    private Boolean perfilCompletado = false;

    // Roles del usuario
    @ElementCollection(targetClass = RolUsuario.class, fetch = FetchType.EAGER)
    @CollectionTable(name = "roles_usuarios", joinColumns = @JoinColumn(name = "usuario_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "rol")
    private Set<RolUsuario> roles = new HashSet<>();

    // Relaciones sociales
    @ManyToMany
    @JoinTable(
            name = "seguidores",
            joinColumns = @JoinColumn(name = "seguidor_id"),
            inverseJoinColumns = @JoinColumn(name = "seguido_id")
    )
    private Set<Usuario> siguiendo = new HashSet<>();

    // Relaciones con otras entidades
    @OneToOne(mappedBy = "usuario", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference(value = "usuario-preferencias")
    private Preferencia preferencias;

    @OneToOne(mappedBy = "usuario", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference(value = "usuario-intereses")
    private Interes intereses;

    @OneToMany(mappedBy = "publicador", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference(value = "usuario-alojamientos")
    private Set<Alojamiento> alojamientos = new HashSet<>();

    @OneToMany(mappedBy = "solicitante", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference(value = "usuario-solicitudes-enviadas")
    private Set<Solicitud> solicitudesEnviadas = new HashSet<>();

    @OneToMany(mappedBy = "receptor", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference(value = "usuario-solicitudes-recibidas")
    private Set<Solicitud> solicitudesRecibidas = new HashSet<>();

}
