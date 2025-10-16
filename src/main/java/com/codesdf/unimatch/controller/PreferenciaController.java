package com.codesdf.unimatch.controller;

import com.codesdf.unimatch.dto.PreferenciaDTO;
import com.codesdf.unimatch.service.PreferenciaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/preferencias")
@RequiredArgsConstructor
public class PreferenciaController {

    private final PreferenciaService preferenciaService;

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<PreferenciaDTO> obtenerPorUsuarioId(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(preferenciaService.obtenerPreferenciaPorUsuarioId(usuarioId));
    }

    @PostMapping("/usuario/{usuarioId}")
    public ResponseEntity<PreferenciaDTO> guardar(@PathVariable Long usuarioId, @RequestBody PreferenciaDTO preferenciaDTO) {
        return ResponseEntity.ok(preferenciaService.guardarPreferencia(usuarioId, preferenciaDTO));
    }
}

