package com.codesdf.unimatch.controller;

import com.codesdf.unimatch.dto.InteresDTO;
import com.codesdf.unimatch.service.InteresService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/intereses")
@RequiredArgsConstructor
public class InteresController {

    private final InteresService interesService;

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<InteresDTO> obtenerPorUsuarioId(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(interesService.obtenerInteresPorUsuarioId(usuarioId));
    }

    @PostMapping("/usuario/{usuarioId}")
    public ResponseEntity<InteresDTO> guardar(@PathVariable Long usuarioId, @RequestBody InteresDTO interesDTO) {
        return ResponseEntity.ok(interesService.guardarInteres(usuarioId, interesDTO));
    }
}
