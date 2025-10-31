package com.codesdf.unimatch.service;

import com.codesdf.unimatch.model.Interes;
import com.codesdf.unimatch.model.Usuario;
import com.codesdf.unimatch.repository.InteresRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class InteresService {
    private final InteresRepository interesRepository;

    public Interes guardarIntereses(Interes interes) {
        return interesRepository.save(interes);
    }

    public Optional<Interes> obtenerPorUsuario(Usuario usuario) {
        return interesRepository.findByUsuario(usuario);
    }

    public Optional<Interes> obtenerPorUsuarioId(Long usuarioId) {
        return interesRepository.findByUsuarioId(usuarioId);
    }

    public List<Interes> buscarInteresesSimilares(String personalidad, String nivelLimpieza, String horarioEstudio) {
        return interesRepository.findWithSimilarInterests(personalidad, nivelLimpieza, horarioEstudio);
    }

    public List<Interes> buscarPorHobbies(List<String> hobbies) {
        return interesRepository.findByHobbiesIn(hobbies);
    }

    public Interes crearInteresesPorDefecto(Usuario usuario) {
        Interes interes = new Interes();
        interes.setUsuario(usuario);
        interes.setFiestas(false);
        interes.setNivelLimpieza("Alto");
        interes.setPersonalidad("Equilibrado");
        interes.setHorarioEstudio("Noche");

        return interesRepository.save(interes);
    }

    // Eliminar intereses
    public void eliminarIntereses(Long interesId) {
        interesRepository.deleteById(interesId);
    }

    // Eliminar intereses por usuario
    public void eliminarInteresesPorUsuario(Usuario usuario) {
        Optional<Interes> interes = interesRepository.findByUsuario(usuario);
        interes.ifPresent(i -> interesRepository.deleteById(i.getId()));
    }
}