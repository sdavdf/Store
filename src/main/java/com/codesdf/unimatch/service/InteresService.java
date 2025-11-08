// com.codesdf.unimatch.service.InteresService
package com.codesdf.unimatch.service;

import com.codesdf.unimatch.model.Interes;
import com.codesdf.unimatch.model.Usuario;
import com.codesdf.unimatch.repository.InteresRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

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

    // Firma flexible: acepta Collection en vez de List
    public List<Interes> buscarPorHobbies(Collection<String> hobbies) {
        return interesRepository.findByHobbiesIn(hobbies);
    }

    public Interes crearInteresesPorDefecto(Usuario usuario) {
        // Si ya existe, retorna
        Optional<Interes> existentes = interesRepository.findByUsuario(usuario);
        if (existentes.isPresent()) return existentes.get();

        Interes interes = new Interes();
        interes.setUsuario(usuario);

        // 👇 Listas MUTABLES (no Set.of ni List.of)
        interes.setMusica(new ArrayList<>(Arrays.asList("Pop", "Rock")));
        interes.setDeportes(new ArrayList<>(Arrays.asList("Fútbol", "Baloncesto")));
        interes.setHobbies(new ArrayList<>(Arrays.asList("Leer", "Cine")));

        interes.setFiestas(false);
        interes.setNivelLimpieza("MEDIO");
        interes.setPersonalidad("EXTROVERTIDO");
        interes.setHorarioEstudio("TARDE");

        return interesRepository.save(interes);
    }

    public void eliminarIntereses(Long interesId) {
        interesRepository.deleteById(interesId);
    }

    public void eliminarInteresesPorUsuario(Usuario usuario) {
        interesRepository.findByUsuario(usuario)
                .ifPresent(i -> interesRepository.deleteById(i.getId()));
    }
}
