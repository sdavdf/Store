// com.codesdf.unimatch.service.InteresService
package com.codesdf.unimatch.service;

import com.codesdf.unimatch.dto.InteresDTO;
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

    // ====== CRUD básico / consultas ======

    public Optional<Interes> obtenerPorUsuario(Usuario usuario) {
        return interesRepository.findByUsuario(usuario);
    }

    public Optional<Interes> obtenerPorUsuarioId(Long usuarioId) {
        return interesRepository.findByUsuarioId(usuarioId);
    }

    public List<Interes> buscarInteresesSimilares(String personalidad, String nivelLimpieza, String horarioEstudio) {
        return interesRepository.findWithSimilarInterests(personalidad, nivelLimpieza, horarioEstudio);
    }

    public List<Interes> buscarPorHobbies(Collection<String> hobbies) {
        return interesRepository.findByHobbiesIn(hobbies);
    }

    public void eliminarIntereses(Long interesId) {
        interesRepository.deleteById(interesId);
    }

    public void eliminarInteresesPorUsuario(Usuario usuario) {
        interesRepository.findByUsuario(usuario)
                .ifPresent(i -> interesRepository.deleteById(i.getId()));
    }

    // ====== LÓGICA NUEVA: guardar/actualizar intereses de un usuario ======

    /**
     * Crea o actualiza los intereses del usuario en base a lo que venga en el DTO.
     * NO hay valores por defecto, solo se guarda lo que llega.
     */
    public Interes guardarOActualizarIntereses(Usuario usuario, InteresDTO dto) {
        Interes interes = interesRepository.findByUsuario(usuario)
                .orElseGet(() -> {
                    Interes nuevo = new Interes();
                    nuevo.setUsuario(usuario);
                    return nuevo;
                });

        // Copia EXACTA de lo que viene del DTO
        interes.setMusica(
                dto.getMusica() != null ? new ArrayList<>(dto.getMusica()) : new ArrayList<>()
        );
        interes.setDeportes(
                dto.getDeportes() != null ? new ArrayList<>(dto.getDeportes()) : new ArrayList<>()
        );
        interes.setHobbies(
                dto.getHobbies() != null ? new ArrayList<>(dto.getHobbies()) : new ArrayList<>()
        );

        interes.setFiestas(dto.getFiestas());
        interes.setNivelLimpieza(dto.getNivelLimpieza());
        interes.setPersonalidad(dto.getPersonalidad());
        interes.setHorarioEstudio(dto.getHorarioEstudio());

        return interesRepository.save(interes);
    }

    /**
     * Convierte entidad → DTO (útil para controller o otros servicios).
     */
    public InteresDTO mapToDTO(Interes interes) {
        if (interes == null) return null;

        InteresDTO dto = new InteresDTO();
        dto.setId(interes.getId());
        dto.setMusica(
                interes.getMusica() != null ? new ArrayList<>(interes.getMusica()) : null
        );
        dto.setDeportes(
                interes.getDeportes() != null ? new ArrayList<>(interes.getDeportes()) : null
        );
        dto.setHobbies(
                interes.getHobbies() != null ? new ArrayList<>(interes.getHobbies()) : null
        );
        dto.setFiestas(interes.getFiestas());
        dto.setNivelLimpieza(interes.getNivelLimpieza());
        dto.setPersonalidad(interes.getPersonalidad());
        dto.setHorarioEstudio(interes.getHorarioEstudio());

        return dto;
    }
}
