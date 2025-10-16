package com.codesdf.unimatch.service;

import com.codesdf.unimatch.dto.FastApiResponse;
import com.codesdf.unimatch.dto.RecomendacionDTO;
import com.codesdf.unimatch.dto.UsuarioEmparejamientoDTO;
import com.codesdf.unimatch.model.Usuario;
import com.codesdf.unimatch.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmparejamientoService {

    private final UsuarioRepository usuarioRepository;
    private final InteresService interesService;
    private final PreferenciaService preferenciaService;

    private final WebClient webClient = WebClient.create("http://localhost:8000"); // FastAPI en puerto 8000

    public List<RecomendacionDTO> encontrarCompanerosCompatibles(Long usuarioId) {
        UsuarioEmparejamientoDTO perfil = construirPerfilParaIA(usuarioId);

        System.out.println(">>> Enviando solicitud al microservicio Python...");
        System.out.println(">>> Datos del usuario enviados: " + perfil);

        try {
            FastApiResponse response = webClient.post()
                    .uri("/recomendar")
                    .bodyValue(perfil)
                    .retrieve()
                    .bodyToMono(FastApiResponse.class)
                    .block();

            System.out.println(">>> Respuesta recibida desde FastAPI: " + response);

            if (response != null && response.getRecomendaciones() != null) {
                return response.getRecomendaciones();
            }

        } catch (WebClientResponseException e) {
            System.err.println(">>> Error de conexión con FastAPI: " + e.getStatusCode());
            System.err.println(e.getResponseBodyAsString());
        } catch (Exception e) {
            System.err.println(">>> Error general al comunicarse con FastAPI: " + e.getMessage());
        }

        return Collections.emptyList();
    }


    private UsuarioEmparejamientoDTO construirPerfilParaIA(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        var interes = interesService.obtenerInteresPorUsuarioId(usuarioId);
        var preferencia = preferenciaService.obtenerPreferenciaPorUsuarioId(usuarioId);

        return new UsuarioEmparejamientoDTO(
                usuario.getNombre(),
                usuario.getCarrera(),
                usuario.getGenero(),
                preferencia.getPresupuestoMax(),
                preferencia.getFumador(),
                preferencia.getMascotasPermitidas(),
                preferencia.getHorasDormirPreferidas(),
                preferencia.getCompartirHabitacion(),
                interes.getMusica(),
                interes.getDeportes(),
                interes.getHobbies(),
                interes.getFiestas(),
                interes.getPersonalidad(),
                interes.getHorarioEstudio()

        );
    }
}
