package com.sigau.certificacion.controller;

import com.sigau.certificacion.Certificacion;
import com.sigau.certificacion.service.CertificacionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/certificaciones")
public class CertificacionController {

    private final CertificacionService certificacionService;

    public CertificacionController(CertificacionService certificacionService) {
        this.certificacionService = certificacionService;
    }

    @GetMapping
    public List<Certificacion> listarTodas() {
        return certificacionService.listarTodas();
    }

    @GetMapping("/{id}")
    public Certificacion buscarPorId(@PathVariable String id) {
        return certificacionService.buscarPorId(id);
    }

    @PostMapping
    public Certificacion guardar(@Valid @RequestBody Certificacion certificacion) {
        return certificacionService.guardar(certificacion);
    }

    @PutMapping("/{id}")
    public Certificacion corregirNumero(
            @PathVariable String id,
            @RequestBody Map<String, String> cuerpo) {

        return certificacionService.corregirNumero(id, cuerpo.get("numeroOrden"));
    }
}
