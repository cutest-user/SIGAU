package com.sigau.derivacion.service;

import com.sigau.certificacion.Certificacion;
import com.sigau.certificacion.repository.CertificacionRepository;
import com.sigau.common.Estados;
import com.sigau.common.exception.RecursoDuplicadoException;
import com.sigau.common.exception.RecursoNoEncontradoException;
import com.sigau.common.exception.ReglaNegocioException;
import com.sigau.config.UsuarioActual;
import com.sigau.demanda.Demanda;
import com.sigau.demanda.repository.DemandaRepository;
import com.sigau.derivacion.Derivacion;
import com.sigau.derivacion.repository.DerivacionRepository;
import com.sigau.historial.service.HistorialService;
import com.sigau.usuario.Usuario;
import com.sigau.usuario.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class DerivacionService {

    private static final Map<String, String> NOMBRES_SISTEMA = Map.of(
            "147", "Sistema 147",
            "SAP", "SAP",
            "ARBOPEDIA", "Arbopedia");

    private final DerivacionRepository derivacionRepository;
    private final DemandaRepository demandaRepository;
    private final CertificacionRepository certificacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioActual usuarioActual;
    private final HistorialService historialService;

    public DerivacionService(
            DerivacionRepository derivacionRepository,
            DemandaRepository demandaRepository,
            CertificacionRepository certificacionRepository,
            UsuarioRepository usuarioRepository,
            UsuarioActual usuarioActual,
            HistorialService historialService) {
        this.derivacionRepository = derivacionRepository;
        this.demandaRepository = demandaRepository;
        this.certificacionRepository = certificacionRepository;
        this.usuarioRepository = usuarioRepository;
        this.usuarioActual = usuarioActual;
        this.historialService = historialService;
    }

    public List<Derivacion> listarTodas() {
        return derivacionRepository.findAll();
    }

    public Derivacion buscarPorId(Integer id) {
        return derivacionRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Derivación no encontrada"));
    }

    @Transactional
    public Derivacion guardar(Derivacion derivacion) {

        Demanda demanda = demandaRepository.findById(
                derivacion.getDemanda().getId()
        ).orElseThrow(() ->
                new RecursoNoEncontradoException("Demanda no encontrada"));

        Usuario usuario = usuarioRepository.findById(
                usuarioActual.id()
        ).orElseThrow(() ->
                new RecursoNoEncontradoException("Usuario no encontrado"));

        // Solo se deriva lo que ya está cerrado: certificación registrada y aprobada.
        boolean certificacionAprobada = Estados.DEMANDA_CERTIFICADA.equals(demanda.getEstado())
                && certificacionRepository.findByDemanda_IdIn(List.of(demanda.getId()))
                .stream()
                .map(Certificacion::getEstado)
                .anyMatch(Estados.CERTIFICACION_APROBADA::equals);

        if (!certificacionAprobada) {
            throw new ReglaNegocioException(
                    "Solo se puede derivar una demanda con la certificación aprobada");
        }

        String sistema = derivacion.getSistemaDestino().trim().toUpperCase();

        if (!Estados.SISTEMAS_DESTINO.contains(sistema)) {
            throw new ReglaNegocioException(
                    "El sistema de destino debe ser 147, SAP o Arbopedia");
        }

        if (derivacionRepository.existsByDemanda_IdAndSistemaDestino(demanda.getId(), sistema)) {
            throw new RecursoDuplicadoException(
                    "La demanda ya fue derivada a " + NOMBRES_SISTEMA.get(sistema));
        }

        derivacion.setId(null);
        derivacion.setFecha(LocalDate.now());
        derivacion.setEstado(Estados.DERIVACION_DERIVADA);
        derivacion.setSistemaDestino(sistema);
        derivacion.setReferenciaExterna(null);
        derivacion.setObservaciones(null);
        derivacion.setDemanda(demanda);
        derivacion.setUsuario(usuario);

        Derivacion guardada = derivacionRepository.save(derivacion);

        historialService.registrar(
                HistorialService.DEMANDA,
                demanda.getId(),
                null,
                null,
                null,
                "Derivada a " + NOMBRES_SISTEMA.get(sistema));

        return guardada;
    }
}
