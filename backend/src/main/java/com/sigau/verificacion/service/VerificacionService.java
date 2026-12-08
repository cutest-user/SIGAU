package com.sigau.verificacion.service;

import com.sigau.common.Estados;
import com.sigau.common.Textos;
import com.sigau.common.exception.RecursoNoEncontradoException;
import com.sigau.common.exception.ReglaNegocioException;
import com.sigau.config.UsuarioActual;
import com.sigau.demanda.Demanda;
import com.sigau.historial.service.HistorialService;
import com.sigau.intervencion.Intervencion;
import com.sigau.intervencion.repository.IntervencionRepository;
import com.sigau.usuario.Usuario;
import com.sigau.usuario.repository.UsuarioRepository;
import com.sigau.verificacion.Verificacion;
import com.sigau.verificacion.repository.VerificacionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class VerificacionService {

    private final VerificacionRepository verificacionRepository;
    private final IntervencionRepository intervencionRepository;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioActual usuarioActual;
    private final HistorialService historialService;

    public VerificacionService(
            VerificacionRepository verificacionRepository,
            IntervencionRepository intervencionRepository,
            UsuarioRepository usuarioRepository,
            UsuarioActual usuarioActual,
            HistorialService historialService) {
        this.verificacionRepository = verificacionRepository;
        this.intervencionRepository = intervencionRepository;
        this.usuarioRepository = usuarioRepository;
        this.usuarioActual = usuarioActual;
        this.historialService = historialService;
    }

    public List<Verificacion> listarTodas() {
        return verificacionRepository.findAll();
    }

    public Verificacion buscarPorId(Integer id) {
        return verificacionRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Verificación no encontrada"));
    }

    @Transactional
    public Verificacion guardar(Verificacion verificacion) {

        Intervencion intervencion = intervencionRepository
                .findById(verificacion.getIntervencion().getId())
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Intervención no encontrada"));

        Usuario usuario = usuarioRepository
                .findById(usuarioActual.id())
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Usuario no encontrado"));

        Demanda demanda = intervencion.getDemanda();

        if (Estados.DEMANDA_CANCELADA.equals(demanda.getEstado())
                || Estados.DEMANDA_CERTIFICADA.equals(demanda.getEstado())) {
            throw new ReglaNegocioException(
                    "La demanda está " + Estados.texto(demanda.getEstado())
                            + " y no admite nuevas verificaciones");
        }

        if (!Estados.INTERVENCION_REALIZADA.equals(intervencion.getEstado())) {
            throw new ReglaNegocioException(
                    "Solo se puede verificar una intervención realizada");
        }

        if (verificacionRepository.existsByIntervencion_IdAndResultado(
                intervencion.getId(), Estados.VERIFICACION_APROBADA)) {
            throw new ReglaNegocioException(
                    "La intervención ya tiene una verificación aprobada");
        }

        String resultado = verificacion.getResultado().trim().toUpperCase();

        if (!Estados.RESULTADOS_VERIFICACION.contains(resultado)) {
            throw new ReglaNegocioException(
                    "El resultado debe ser Aprobado o No aprobado");
        }

        if (verificacion.getFecha() == null) {
            verificacion.setFecha(LocalDate.now());
        } else if (verificacion.getFecha().isAfter(LocalDate.now())) {
            throw new ReglaNegocioException(
                    "La fecha de verificación no puede ser futura");
        }

        String observaciones = Textos.limpiar(verificacion.getObservaciones());

        if (Estados.VERIFICACION_NO_APROBADA.equals(resultado) && observaciones == null) {
            throw new ReglaNegocioException(
                    "Si la intervención no se aprueba hay que indicar qué corregir");
        }

        String evidencia = Textos.limpiar(verificacion.getEvidencia());

        if (evidencia != null && !evidencia.matches("(?i)^https?://\\S+$")) {
            throw new ReglaNegocioException(
                    "La evidencia tiene que ser un enlace que empiece con http:// o https://");
        }

        verificacion.setResultado(resultado);
        verificacion.setEvidencia(evidencia);
        verificacion.setObservaciones(observaciones);
        verificacion.setIntervencion(intervencion);
        verificacion.setUsuario(usuario);

        Verificacion guardada = verificacionRepository.save(verificacion);

        historialService.registrar(
                HistorialService.INTERVENCION,
                intervencion.getId(),
                null,
                null,
                intervencion.getId(),
                "Verificación: " + (Estados.VERIFICACION_APROBADA.equals(resultado)
                        ? "aprobado"
                        : "no aprobado"));

        return guardada;
    }
}
