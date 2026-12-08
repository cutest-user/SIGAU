package com.sigau.relacion.demandaejemplar.service;

import com.sigau.common.Estados;
import com.sigau.common.Textos;
import com.sigau.common.exception.RecursoDuplicadoException;
import com.sigau.common.exception.RecursoNoEncontradoException;
import com.sigau.common.exception.ReglaNegocioException;
import com.sigau.demanda.Demanda;
import com.sigau.demanda.repository.DemandaRepository;
import com.sigau.ejemplar.Ejemplar;
import com.sigau.ejemplar.repository.EjemplarRepository;
import com.sigau.historial.service.HistorialService;
import com.sigau.relacion.demandaejemplar.DemandaEjemplar;
import com.sigau.relacion.demandaejemplar.DemandaEjemplarId;
import com.sigau.relacion.demandaejemplar.repository.DemandaEjemplarRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class DemandaEjemplarService {

    private final DemandaEjemplarRepository demandaEjemplarRepository;
    private final DemandaRepository demandaRepository;
    private final EjemplarRepository ejemplarRepository;
    private final HistorialService historialService;

    public DemandaEjemplarService(
            DemandaEjemplarRepository demandaEjemplarRepository,
            DemandaRepository demandaRepository,
            EjemplarRepository ejemplarRepository,
            HistorialService historialService) {
        this.demandaEjemplarRepository = demandaEjemplarRepository;
        this.demandaRepository = demandaRepository;
        this.ejemplarRepository = ejemplarRepository;
        this.historialService = historialService;
    }

    @Transactional
    public DemandaEjemplar asociar(
            Integer demandaId,
            Integer ejemplarId,
            String observacion) {

        Demanda demanda = demandaRepository.findById(demandaId)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Demanda no encontrada"));

        Ejemplar ejemplar = ejemplarRepository.findById(ejemplarId)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Ejemplar no encontrado"));

        if (Estados.DEMANDA_CANCELADA.equals(demanda.getEstado())
                || Estados.DEMANDA_CERTIFICADA.equals(demanda.getEstado())) {
            throw new ReglaNegocioException(
                    "La demanda está cerrada y no admite nuevos ejemplares");
        }

        if (!Estados.EJEMPLAR_ACTIVO.equals(ejemplar.getEstado())) {
            throw new ReglaNegocioException(
                    "El ejemplar fue extraído y no puede asociarse a una demanda nueva");
        }

        DemandaEjemplarId id = new DemandaEjemplarId();
        id.setDemandaId(demandaId);
        id.setEjemplarId(ejemplarId);

        if (demandaEjemplarRepository.existsById(id)) {
            throw new RecursoDuplicadoException(
                    "El ejemplar ya está asociado a la demanda");
        }

        DemandaEjemplar asociacion = new DemandaEjemplar();
        asociacion.setId(id);
        asociacion.setDemanda(demanda);
        asociacion.setEjemplar(ejemplar);
        asociacion.setFechaAsociacion(LocalDateTime.now());
        asociacion.setObservacion(Textos.limpiar(observacion));

        DemandaEjemplar guardada = demandaEjemplarRepository.save(asociacion);

        historialService.registrar(
                HistorialService.DEMANDA,
                demandaId,
                null,
                null,
                null,
                "Ejemplar #" + ejemplarId + " asociado ("
                        + (ejemplar.getEspecie() != null ? ejemplar.getEspecie() : "sin identificar")
                        + ")");

        return guardada;
    }
}

