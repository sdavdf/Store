package com.codesdf.unimatch.controller;

import com.codesdf.unimatch.dto.RecomendacionDTO;
import com.codesdf.unimatch.service.EmparejamientoService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/emparejamiento")
@RequiredArgsConstructor
public class EmparejamientoController {

    @Autowired
    private EmparejamientoService emparejamientoService;

    @GetMapping("/test-emparejamiento/{id}")
    public ResponseEntity<List<RecomendacionDTO>> testEmparejamiento(@PathVariable Long id) {
        try {
            List<RecomendacionDTO> resultado = emparejamientoService.encontrarCompanerosCompatibles(id);
            return ResponseEntity.ok(resultado);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Collections.emptyList());
        }
    }



}