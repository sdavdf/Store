package com.codesdf.unimatch.service;

import com.codesdf.unimatch.model.Preferencia;
import com.codesdf.unimatch.model.Usuario;
import com.codesdf.unimatch.repository.PreferenciaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PreferenciaService {
    private final PreferenciaRepository preferenciaRepository;

    public Preferencia guardarPreferencias(Preferencia preferencia) {
        return preferenciaRepository.save(preferencia);
    }

    public Optional<Preferencia> obtenerPorUsuario(Usuario usuario) {
        return preferenciaRepository.findByUsuario(usuario);
    }

    public Optional<Preferencia> obtenerPorUsuarioId(Long usuarioId) {
        return preferenciaRepository.findByUsuarioId(usuarioId);
    }

    public List<Preferencia> buscarPreferenciasSimilares(Double presupuestoMin, Double presupuestoMax,
                                                         Boolean compartirHabitacion, Double distanciaMin) {
        return preferenciaRepository.findWithSimilarPreferences(presupuestoMin, presupuestoMax,
                compartirHabitacion, distanciaMin);
    }

    public Preferencia crearPreferenciasPorDefecto(Usuario usuario) {
        Preferencia preferencia = new Preferencia();
        preferencia.setUsuario(usuario);
        preferencia.setPresupuestoMax(1000.0);
        preferencia.setCompartirHabitacion(false);
        preferencia.setFumador(false);
        preferencia.setMascotasPermitidas(false);
        preferencia.setDistanciaMaxima(5.0);
        preferencia.setTipoAlojamientoPreferido("Habitación");

        return preferenciaRepository.save(preferencia);
    }
}