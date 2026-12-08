
package com.sigau.inspeccion.service;

import com.sigau.common.Textos;
import com.sigau.common.exception.RecursoNoEncontradoException;
import com.sigau.common.exception.ReglaNegocioException;
import com.sigau.inspeccion.EvidenciaInspeccion;
import com.sigau.inspeccion.Inspeccion;
import com.sigau.inspeccion.dto.CrearEvidenciaInspeccionRequest;
import com.sigau.inspeccion.repository.EvidenciaInspeccionRepository;
import com.sigau.inspeccion.repository.InspeccionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class EvidenciaInspeccionService {

    private final EvidenciaInspeccionRepository evidenciaRepository;
    private final InspeccionRepository inspeccionRepository;

    public EvidenciaInspeccionService(
            EvidenciaInspeccionRepository evidenciaRepository,
            InspeccionRepository inspeccionRepository) {

        this.evidenciaRepository = evidenciaRepository;
        this.inspeccionRepository = inspeccionRepository;
    }

    public EvidenciaInspeccion guardar(CrearEvidenciaInspeccionRequest request) {

        Inspeccion inspeccion = inspeccionRepository.findById(request.getInspeccionId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Inspección no encontrada"));

        String url = Textos.limpiar(request.getUrl());

        if (url == null || !url.matches("(?i)^https?://\\S+$")) {
            throw new ReglaNegocioException(
                    "La evidencia tiene que ser un enlace que empiece con http:// o https://");
        }

        EvidenciaInspeccion evidencia = new EvidenciaInspeccion();

        evidencia.setInspeccion(inspeccion);
        evidencia.setUrl(url);
        evidencia.setDescripcion(Textos.limpiar(request.getDescripcion()));
        evidencia.setFecha(LocalDate.now());

        return evidenciaRepository.save(evidencia);
    }

    public List<EvidenciaInspeccion> listarPorInspeccion(Integer inspeccionId) {

        return evidenciaRepository.findByInspeccionId(inspeccionId);
    }
}
