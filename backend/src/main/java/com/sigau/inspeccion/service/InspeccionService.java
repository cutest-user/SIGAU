package com.sigau.inspeccion.service;

import com.sigau.common.Estados;
import com.sigau.common.Textos;
import com.sigau.common.exception.RecursoNoEncontradoException;
import com.sigau.common.exception.ReglaNegocioException;
import com.sigau.config.UsuarioActual;
import com.sigau.ejemplar.Ejemplar;
import com.sigau.ejemplar.repository.EjemplarRepository;
import com.sigau.ejemplar.service.EjemplarService;
import com.sigau.inspeccion.Inspeccion;
import com.sigau.inspeccion.repository.InspeccionRepository;
import com.sigau.usuario.Usuario;
import com.sigau.usuario.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class InspeccionService {

    private final InspeccionRepository inspeccionRepository;
    private final EjemplarRepository ejemplarRepository;
    private final EjemplarService ejemplarService;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioActual usuarioActual;

    public InspeccionService(
            InspeccionRepository inspeccionRepository,
            EjemplarRepository ejemplarRepository,
            EjemplarService ejemplarService,
            UsuarioRepository usuarioRepository,
            UsuarioActual usuarioActual) {
        this.inspeccionRepository = inspeccionRepository;
        this.ejemplarRepository = ejemplarRepository;
        this.ejemplarService = ejemplarService;
        this.usuarioRepository = usuarioRepository;
        this.usuarioActual = usuarioActual;
    }

    public List<Inspeccion> listarTodas() {
        return inspeccionRepository.findAll();
    }

    public Optional<Inspeccion> buscarPorId(Integer id) {
        return inspeccionRepository.findById(id);
    }

    @Transactional
    public Inspeccion guardar(Inspeccion inspeccion) {
        Integer ejemplarId = inspeccion.getEjemplar().getId();
        Integer inspectorId = usuarioActual.id();

        Ejemplar ejemplar = ejemplarRepository.findById(ejemplarId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Ejemplar no encontrado"));

        if (!Estados.EJEMPLAR_ACTIVO.equals(ejemplar.getEstado())) {
            throw new ReglaNegocioException(
                    "El ejemplar fue extraído. Si se plantó otro árbol en el lugar, "
                            + "primero hay que registrar la reposición desde Ejemplares.");
        }

        Usuario inspector = usuarioRepository.findById(inspectorId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Inspector no encontrado"));

        String diagnostico = Textos.limpiar(inspeccion.getDiagnostico());

        if (diagnostico == null) {
            throw new ReglaNegocioException("El diagnóstico es obligatorio.");
        }

        if (inspeccion.getFecha() != null && inspeccion.getFecha().isAfter(LocalDate.now())) {
            throw new ReglaNegocioException("La fecha de la inspección no puede ser futura.");
        }

        inspeccion.setEjemplar(ejemplar);
        inspeccion.setInspector(inspector);

        if (inspeccion.getFecha() == null) {
            inspeccion.setFecha(LocalDate.now());
        }

        inspeccion.setEstado(Estados.INSPECCION_REALIZADA);
        inspeccion.setDiagnostico(diagnostico);
        inspeccion.setObservaciones(Textos.limpiar(inspeccion.getObservaciones()));
        inspeccion.setEspecieIdentificada(
                ejemplarService.especieNormalizada(inspeccion.getEspecieIdentificada()));

        Inspeccion guardada = inspeccionRepository.save(inspeccion);

        ejemplarService.actualizarDesdeInspeccion(
                ejemplar,
                guardada.getEspecieIdentificada(),
                guardada.getAltura(),
                guardada.getDap(),
                guardada.getId());

        return guardada;
    }

    @Transactional
    public Inspeccion actualizar(Integer id, Inspeccion datosActualizados) {

        Integer inspectorId = usuarioActual.id();

        Inspeccion inspeccion = inspeccionRepository
                .findByIdAndInspector_Id(id, inspectorId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Inspección no encontrada o no tiene permisos para modificarla"
                ));

        String diagnostico = Textos.limpiar(datosActualizados.getDiagnostico());

        if (diagnostico == null) {
            throw new ReglaNegocioException("El diagnóstico es obligatorio.");
        }

        if (datosActualizados.getFecha() != null) {
            if (datosActualizados.getFecha().isAfter(LocalDate.now())) {
                throw new ReglaNegocioException(
                        "La fecha de la inspección no puede ser futura.");
            }

            inspeccion.setFecha(datosActualizados.getFecha());
        }

        inspeccion.setEspecieIdentificada(
                ejemplarService.especieNormalizada(datosActualizados.getEspecieIdentificada()));
        inspeccion.setAltura(datosActualizados.getAltura());
        inspeccion.setDap(datosActualizados.getDap());
        inspeccion.setDiagnostico(diagnostico);
        inspeccion.setObservaciones(Textos.limpiar(datosActualizados.getObservaciones()));

        Inspeccion guardada = inspeccionRepository.save(inspeccion);

        if (Estados.EJEMPLAR_ACTIVO.equals(guardada.getEjemplar().getEstado())) {
            ejemplarService.actualizarDesdeInspeccion(
                    guardada.getEjemplar(),
                    guardada.getEspecieIdentificada(),
                    guardada.getAltura(),
                    guardada.getDap(),
                    guardada.getId());
        }

        return guardada;
    }
}
