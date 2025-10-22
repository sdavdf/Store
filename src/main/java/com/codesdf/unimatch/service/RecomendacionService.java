package com.codesdf.unimatch.service;

import com.codesdf.unimatch.dto.UsuarioDTO;
import com.codesdf.unimatch.dto.UsuarioPerfilDTO;
import com.codesdf.unimatch.model.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecomendacionService {

    private final UsuarioService usuarioService;
    private final PreferenciaService preferenciaService;
    private final InteresService interesService;
    private final AlojamientoService alojamientoService;

    /**
     * Recomendar compañeros de cuarto basado en compatibilidad
     */
    public List<UsuarioPerfilDTO> recomendarCompaneros(Long usuarioId) {
        Usuario usuario = usuarioService.obtenerEntidadPorId(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Optional<Preferencia> preferenciasUsuario = preferenciaService.obtenerPorUsuario(usuario);
        Optional<Interes> interesesUsuario = interesService.obtenerPorUsuario(usuario);

        if (preferenciasUsuario.isEmpty() || interesesUsuario.isEmpty()) {
            return Collections.emptyList();
        }

        // Obtener todos los usuarios como entidades
        List<Usuario> todosUsuarios = usuarioService.obtenerTodosLosUsuarios().stream()
                .map(usuarioDTO -> usuarioService.obtenerEntidadPorId(usuarioDTO.getId()).orElse(null))
                .filter(Objects::nonNull)
                .filter(u -> !u.getId().equals(usuarioId))
                .collect(Collectors.toList());

        // Calcular puntuación de compatibilidad para cada usuario
        Map<Usuario, Double> compatibilidadMap = new HashMap<>();

        for (Usuario otroUsuario : todosUsuarios) {
            double puntuacion = calcularCompatibilidad(usuario, otroUsuario,
                    preferenciasUsuario.get(), interesesUsuario.get());
            compatibilidadMap.put(otroUsuario, puntuacion);
        }

        // Ordenar por compatibilidad descendente y tomar top 10
        return compatibilidadMap.entrySet().stream()
                .sorted(Map.Entry.<Usuario, Double>comparingByValue().reversed())
                .limit(10)
                .map(entry -> usuarioService.obtenerPerfilCompletoPorId(entry.getKey().getId()))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * Calcular compatibilidad entre dos usuarios
     */
    private double calcularCompatibilidad(Usuario usuario1, Usuario usuario2,
                                          Preferencia pref1, Interes interes1) {
        double puntuacion = 0.0;

        Optional<Preferencia> pref2 = preferenciaService.obtenerPorUsuario(usuario2);
        Optional<Interes> interes2 = interesService.obtenerPorUsuario(usuario2);

        if (pref2.isEmpty() || interes2.isEmpty()) {
            return puntuacion;
        }

        // Compatibilidad de preferencias (50%)
        puntuacion += calcularCompatibilidadPreferencias(pref1, pref2.get()) * 0.5;

        // Compatibilidad de intereses (30%)
        puntuacion += calcularCompatibilidadIntereses(interes1, interes2.get()) * 0.3;

        // Compatibilidad demográfica (20%)
        puntuacion += calcularCompatibilidadDemografica(usuario1, usuario2) * 0.2;

        return puntuacion;
    }

    private double calcularCompatibilidadPreferencias(Preferencia pref1, Preferencia pref2) {
        double compatibilidad = 0.0;
        int factores = 0;

        // Presupuesto similar
        if (pref1.getPresupuestoMax() != null && pref2.getPresupuestoMax() != null) {
            double diferencia = Math.abs(pref1.getPresupuestoMax() - pref2.getPresupuestoMax());
            double maxPresupuesto = Math.max(pref1.getPresupuestoMax(), pref2.getPresupuestoMax());
            compatibilidad += (1 - (diferencia / maxPresupuesto));
            factores++;
        }

        // Compartir habitación
        if (pref1.getCompartirHabitacion() != null && pref2.getCompartirHabitacion() != null &&
                pref1.getCompartirHabitacion().equals(pref2.getCompartirHabitacion())) {
            compatibilidad += 1.0;
            factores++;
        }

        // Fumador
        if (pref1.getFumador() != null && pref2.getFumador() != null &&
                pref1.getFumador().equals(pref2.getFumador())) {
            compatibilidad += 1.0;
            factores++;
        }

        // Mascotas
        if (pref1.getMascotasPermitidas() != null && pref2.getMascotasPermitidas() != null &&
                pref1.getMascotasPermitidas().equals(pref2.getMascotasPermitidas())) {
            compatibilidad += 1.0;
            factores++;
        }

        return factores > 0 ? compatibilidad / factores : 0.0;
    }

    private double calcularCompatibilidadIntereses(Interes interes1, Interes interes2) {
        double compatibilidad = 0.0;
        int factores = 0;

        // Hobbies en común
        if (interes1.getHobbies() != null && interes2.getHobbies() != null) {
            Set<String> hobbiesComunes = new HashSet<>(interes1.getHobbies());
            hobbiesComunes.retainAll(interes2.getHobbies());
            double ratioHobbies = hobbiesComunes.size() / (double) Math.max(interes1.getHobbies().size(), 1);
            compatibilidad += ratioHobbies;
            factores++;
        }

        // Nivel de limpieza
        if (interes1.getNivelLimpieza() != null && interes2.getNivelLimpieza() != null &&
                interes1.getNivelLimpieza().equals(interes2.getNivelLimpieza())) {
            compatibilidad += 1.0;
            factores++;
        }

        // Personalidad
        if (interes1.getPersonalidad() != null && interes2.getPersonalidad() != null &&
                interes1.getPersonalidad().equals(interes2.getPersonalidad())) {
            compatibilidad += 1.0;
            factores++;
        }

        // Horario de estudio
        if (interes1.getHorarioEstudio() != null && interes2.getHorarioEstudio() != null &&
                interes1.getHorarioEstudio().equals(interes2.getHorarioEstudio())) {
            compatibilidad += 1.0;
            factores++;
        }

        return factores > 0 ? compatibilidad / factores : 0.0;
    }

    private double calcularCompatibilidadDemografica(Usuario usuario1, Usuario usuario2) {
        double compatibilidad = 0.0;
        int factores = 0;

        // Edad similar
        if (usuario1.getEdad() != null && usuario2.getEdad() != null) {
            double diferenciaEdad = Math.abs(usuario1.getEdad() - usuario2.getEdad());
            if (diferenciaEdad <= 5) {
                compatibilidad += 1.0;
            } else if (diferenciaEdad <= 10) {
                compatibilidad += 0.5;
            }
            factores++;
        }

        // Misma carrera
        if (usuario1.getCarrera() != null && usuario2.getCarrera() != null &&
                usuario1.getCarrera().equalsIgnoreCase(usuario2.getCarrera())) {
            compatibilidad += 1.0;
            factores++;
        }

        // Mismo semestre
        if (usuario1.getSemestre() != null && usuario2.getSemestre() != null &&
                usuario1.getSemestre().equals(usuario2.getSemestre())) {
            compatibilidad += 1.0;
            factores++;
        }

        return factores > 0 ? compatibilidad / factores : 0.0;
    }

    /**
     * Recomendar alojamientos basado en preferencias del usuario
     */
    public List<Alojamiento> recomendarAlojamientos(Long usuarioId) {
        // ✅ CORREGIDO: Usar obtenerEntidadPorId
        Usuario usuario = usuarioService.obtenerEntidadPorId(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Optional<Preferencia> preferencias = preferenciaService.obtenerPorUsuario(usuario);

        if (preferencias.isEmpty()) {
            return alojamientoService.obtenerTodos().stream()
                    .map(dto -> alojamientoService.obtenerEntityPorId(dto.getId()))
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .limit(10)
                    .collect(Collectors.toList());
        }

        Preferencia pref = preferencias.get();

        // Filtrar alojamientos basado en preferencias
        return alojamientoService.obtenerTodos().stream()
                .map(dto -> alojamientoService.obtenerEntityPorId(dto.getId()))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .filter(alojamiento -> coincideConPreferencias(alojamiento, pref))
                .sorted((a1, a2) -> Double.compare(calcularRelevancia(a2, pref), calcularRelevancia(a1, pref)))
                .limit(10)
                .collect(Collectors.toList());
    }

    private boolean coincideConPreferencias(Alojamiento alojamiento, Preferencia preferencia) {
        // Precio dentro del presupuesto
        if (preferencia.getPresupuestoMax() != null &&
                alojamiento.getPrecio() > preferencia.getPresupuestoMax()) {
            return false;
        }

        // Distancia máxima
        if (preferencia.getDistanciaMaxima() != null &&
                alojamiento.getDistancia() > preferencia.getDistanciaMaxima()) {
            return false;
        }

        return true;
    }

    private double calcularRelevancia(Alojamiento alojamiento, Preferencia preferencia) {
        double relevancia = 0.0;

        // Precio más bajo es mejor
        if (preferencia.getPresupuestoMax() != null) {
            double ratioPrecio = 1 - (alojamiento.getPrecio() / preferencia.getPresupuestoMax());
            relevancia += Math.max(ratioPrecio, 0) * 0.4;
        }

        // Distancia más cercana es mejor
        if (preferencia.getDistanciaMaxima() != null) {
            double ratioDistancia = 1 - (alojamiento.getDistancia() / preferencia.getDistanciaMaxima());
            relevancia += Math.max(ratioDistancia, 0) * 0.3;
        }

        // Calificación más alta es mejor
        if (alojamiento.getCalificacion() != null) {
            relevancia += (alojamiento.getCalificacion() / 5.0) * 0.3;
        }

        return relevancia;
    }
}