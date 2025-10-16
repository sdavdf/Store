package com.codesdf.unimatch.service;

import com.codesdf.unimatch.dto.AlojamientoDTO;
import com.codesdf.unimatch.dto.AlojamientoRequest;
import com.codesdf.unimatch.model.Alojamiento;
import com.codesdf.unimatch.repository.AlojamientoRepository;
import com.codesdf.unimatch.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AlojamientoService {

    private final AlojamientoRepository alojamientoRepository;
    private final UsuarioRepository usuarioRepository;


    public List<AlojamientoDTO> obtenerTodos() {
        return alojamientoRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public AlojamientoDTO obtenerPorId(Long id) {
        Alojamiento alojamiento = alojamientoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Alojamiento no encontrado con id: " + id));
        return convertToDTO(alojamiento);
    }

    public AlojamientoDTO crearAlojamiento(AlojamientoRequest request) {
        Alojamiento alojamiento = new Alojamiento();
        return guardarAlojamientoDesdeRequest(alojamiento, request);
    }

    public AlojamientoDTO actualizarAlojamiento(Long id, AlojamientoRequest request) {
        Alojamiento alojamiento = alojamientoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Alojamiento no encontrado con id: " + id));
        return guardarAlojamientoDesdeRequest(alojamiento, request);
    }

    public void eliminarAlojamiento(Long id) {
        if (!alojamientoRepository.existsById(id)) {
            throw new RuntimeException("Alojamiento no encontrado con id: " + id);
        }
        alojamientoRepository.deleteById(id);
    }

    // Métodos de búsqueda
    public List<AlojamientoDTO> buscarPorNombre(String nombre) {
        return alojamientoRepository.findByNombreContainingIgnoreCase(nombre)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<AlojamientoDTO> buscarPorRangoPrecio(Double precioMin, Double precioMax) {
        return alojamientoRepository.findByPrecioBetween(precioMin, precioMax)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<AlojamientoDTO> buscarPorDistanciaMaxima(Double distanciaMax) {
        return alojamientoRepository.findByDistanciaLessThanEqual(distanciaMax)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<AlojamientoDTO> buscarPorMinHabitaciones(Integer minHabitaciones) {
        return alojamientoRepository.findByHabitacionesGreaterThanEqual(minHabitaciones)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<AlojamientoDTO> buscarPorCalificacionMinima(Double minCalificacion) {
        return alojamientoRepository.findByCalificacionGreaterThanEqual(minCalificacion)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<AlojamientoDTO> buscarConFiltros(String nombre, Double precioMin, Double precioMax,
                                                 Double distanciaMax, Integer minHabitaciones, Double minCalificacion) {
        return alojamientoRepository.buscarAlojamientosConFiltros(nombre, precioMin, precioMax,
                        distanciaMax, minHabitaciones, minCalificacion)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<AlojamientoDTO> ordenarPorPrecioAsc() {
        return alojamientoRepository.findAllByOrderByPrecioAsc()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<AlojamientoDTO> ordenarPorPrecioDesc() {
        return alojamientoRepository.findAllByOrderByPrecioDesc()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<AlojamientoDTO> ordenarPorCalificacion() {
        return alojamientoRepository.findAllByOrderByCalificacionDesc()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Métodos privados de utilidad
    private AlojamientoDTO guardarAlojamientoDesdeRequest(Alojamiento alojamiento, AlojamientoRequest request) {
        alojamiento.setNombre(request.getNombre());
        alojamiento.setDescripcion(request.getDescripcion());
        alojamiento.setPrecio(request.getPrecio());
        alojamiento.setDistancia(request.getDistancia());
        alojamiento.setHabitaciones(request.getHabitaciones());
        alojamiento.setDisponibilidad(request.getDisponibilidad());
        alojamiento.setCalificacion(request.getCalificacion());
        alojamiento.setDireccion(request.getDireccion());
        alojamiento.setLongitud(request.getLongitud());

        if (request.getFotos() != null) {
            alojamiento.setFotos(request.getFotos());
        }

        if (request.getCaracteristicas() != null) {
            alojamiento.setCaracteristicas(request.getCaracteristicas());
        }

        Alojamiento saved = alojamientoRepository.save(alojamiento);
        return convertToDTO(saved);
    }

    private AlojamientoDTO convertToDTO(Alojamiento alojamiento) {
        AlojamientoDTO dto = new AlojamientoDTO();
        dto.setId(alojamiento.getId());
        dto.setNombre(alojamiento.getNombre());
        dto.setDescripcion(alojamiento.getDescripcion());
        dto.setPrecio(alojamiento.getPrecio());
        dto.setDistancia(alojamiento.getDistancia());
        dto.setHabitaciones(alojamiento.getHabitaciones());
        dto.setDisponibilidad(alojamiento.getDisponibilidad());
        dto.setCalificacion(alojamiento.getCalificacion());
        dto.setDireccion(alojamiento.getDireccion());
        dto.setFotos(alojamiento.getFotos());
        dto.setCaracteristicas(alojamiento.getCaracteristicas());
        return dto;
    }
}