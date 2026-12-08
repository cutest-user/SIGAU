package com.sigau.demanda.service;

import com.sigau.common.Estados;
import com.sigau.common.Textos;
import com.sigau.common.Ubicacion;
import com.sigau.common.exception.RecursoNoEncontradoException;
import com.sigau.common.exception.ReglaNegocioException;
import com.sigau.common.repository.UbicacionRepository;
import com.sigau.config.UsuarioActual;
import com.sigau.demanda.Demanda;
import com.sigau.demanda.OrigenDemanda;
import com.sigau.demanda.dto.ActualizarDemandaRequest;
import com.sigau.demanda.dto.CrearDemandaRequest;
import com.sigau.demanda.repository.DemandaRepository;
import com.sigau.demanda.repository.OrigenDemandaRepository;
import com.sigau.historial.service.HistorialService;
import com.sigau.intervencion.TipoIntervencion;
import com.sigau.intervencion.repository.IntervencionRepository;
import com.sigau.intervencion.repository.TipoIntervencionRepository;
import com.sigau.usuario.Roles;
import com.sigau.usuario.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class DemandaService {

    private static final String PRIORIDAD_MEDIA = "MEDIA";

    private final DemandaRepository demandaRepository;
    private final OrigenDemandaRepository origenDemandaRepository;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioActual usuarioActual;
    private final UbicacionRepository ubicacionRepository;
    private final IntervencionRepository intervencionRepository;
    private final TipoIntervencionRepository tipoIntervencionRepository;
    private final HistorialService historialService;

    public DemandaService(
            DemandaRepository demandaRepository,
            OrigenDemandaRepository origenDemandaRepository,
            UsuarioRepository usuarioRepository,
            UbicacionRepository ubicacionRepository,
            IntervencionRepository intervencionRepository,
            TipoIntervencionRepository tipoIntervencionRepository,
            HistorialService historialService,
            UsuarioActual usuarioActual) {

        this.demandaRepository = demandaRepository;
        this.origenDemandaRepository = origenDemandaRepository;
        this.usuarioRepository = usuarioRepository;
        this.ubicacionRepository = ubicacionRepository;
        this.intervencionRepository = intervencionRepository;
        this.tipoIntervencionRepository = tipoIntervencionRepository;
        this.historialService = historialService;
        this.usuarioActual = usuarioActual;
    }

    public List<Demanda> listarTodas() {
        return demandaRepository.findAll();
    }

    public Optional<Demanda> buscarPorId(Integer id) {
        return demandaRepository.findById(id);
    }

    @Transactional
    public Demanda guardar(CrearDemandaRequest request) {

        Demanda demanda = new Demanda();

        demanda.setOrigen(origenPermitido(request.getOrigenId()));

        demanda.setUsuario(
                usuarioRepository.findById(usuarioActual.id())
                        .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"))
        );

        demanda.setUbicacion(ubicacionCompleta(request.getUbicacionId()));
        demanda.setFecha(LocalDateTime.now());
        demanda.setEstado(Estados.DEMANDA_INGRESADA);
        demanda.setMotivo(motivoValido(request.getMotivo()).getNombre());
        demanda.setDescripcion(Textos.limpiar(request.getDescripcion()));
        demanda.setPrioridad(
                request.getPrioridad() != null ? request.getPrioridad() : PRIORIDAD_MEDIA
        );
        demanda.setObservaciones(Textos.limpiar(request.getObservaciones()));

        Demanda guardada = demandaRepository.save(demanda);

        historialService.registrar(
                HistorialService.DEMANDA,
                guardada.getId(),
                null,
                Estados.DEMANDA_INGRESADA,
                null,
                "Demanda ingresada");

        return guardada;
    }

    // Solo quien ingresó la demanda puede corregir los datos cargados,
    // y cada corrección queda en el historial con el detalle de lo cambiado.
    @Transactional
    public Optional<Demanda> actualizar(Integer id, ActualizarDemandaRequest request) {

        Optional<Demanda> resultado = demandaRepository.findById(id);

        if (resultado.isEmpty()) {
            return Optional.empty();
        }

        Demanda demanda = resultado.get();

        verificarAbierta(demanda);

        if (demanda.getUsuario() == null
                || !demanda.getUsuario().getId().equals(usuarioActual.id())) {
            throw new ReglaNegocioException(
                    "Solo quien ingresó la demanda puede corregir sus datos.");
        }

        OrigenDemanda origen = origenPermitido(request.getOrigenId());
        Ubicacion ubicacion = ubicacionCompleta(request.getUbicacionId());
        TipoIntervencion motivo = motivoValido(request.getMotivo());
        String descripcion = Textos.limpiar(request.getDescripcion());
        String observaciones = Textos.limpiar(request.getObservaciones());
        String prioridad = request.getPrioridad() != null
                ? request.getPrioridad()
                : demanda.getPrioridad();

        List<String> cambios = new ArrayList<>();

        anotar(cambios, "Origen",
                textoOrigen(demanda.getOrigen()), textoOrigen(origen));
        anotar(cambios, "Motivo",
                textoMotivo(demanda.getMotivo()), textoTipo(motivo));
        anotar(cambios, "Ubicación",
                textoUbicacion(demanda.getUbicacion()), textoUbicacion(ubicacion));
        anotar(cambios, "Prioridad",
                textoPrioridad(demanda.getPrioridad()), textoPrioridad(prioridad));
        anotar(cambios, "Descripción", demanda.getDescripcion(), descripcion);
        anotar(cambios, "Observaciones", demanda.getObservaciones(), observaciones);

        if (cambios.isEmpty()) {
            return Optional.of(demanda);
        }

        demanda.setOrigen(origen);
        demanda.setUbicacion(ubicacion);
        demanda.setMotivo(motivo.getNombre());
        demanda.setDescripcion(descripcion);
        demanda.setPrioridad(prioridad);
        demanda.setObservaciones(observaciones);

        Demanda guardada = demandaRepository.save(demanda);

        historialService.registrar(
                HistorialService.DEMANDA,
                id,
                null,
                null,
                null,
                "Datos corregidos. " + String.join(" · ", cambios));

        return Optional.of(guardada);
    }

    public List<Demanda> buscarPosiblesDuplicadas(Integer ubicacionId) {
        return demandaRepository.findByUbicacion_IdAndEstadoIn(
                ubicacionId,
                List.of(Estados.DEMANDA_INGRESADA, Estados.DEMANDA_EN_GESTION));
    }

    @Transactional
    public Demanda cancelar(Integer id, String observacion) {

        Demanda demanda = demandaRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Demanda no encontrada"));

        boolean esAutor = demanda.getUsuario() != null
                && demanda.getUsuario().getId().equals(usuarioActual.id());

        if (!esAutor && !Roles.esInspector(usuarioActual.rolId())) {
            throw new ReglaNegocioException(
                    "Solo quien ingresó la demanda o un inspector pueden cancelarla.");
        }

        String anterior = demanda.getEstado();

        if (!Estados.DEMANDA_INGRESADA.equals(anterior)
                && !Estados.DEMANDA_EN_GESTION.equals(anterior)) {
            throw new ReglaNegocioException(
                    "Solo se puede cancelar una demanda ingresada o en gestión");
        }

        boolean conIntervencionesActivas = intervencionRepository
                .findByDemanda_Id(id)
                .stream()
                .anyMatch(i -> !Estados.INTERVENCION_CANCELADA.equals(i.getEstado()));

        if (conIntervencionesActivas) {
            throw new ReglaNegocioException(
                    "Hay que cancelar primero las intervenciones de la demanda");
        }

        demanda.setEstado(Estados.DEMANDA_CANCELADA);
        demanda.setFechaCierre(LocalDateTime.now());

        Demanda guardada = demandaRepository.save(demanda);

        historialService.registrar(
                HistorialService.DEMANDA,
                id,
                anterior,
                Estados.DEMANDA_CANCELADA,
                null,
                observacion);

        return guardada;
    }

    private OrigenDemanda origenPermitido(Integer origenId) {

        OrigenDemanda origen = origenDemandaRepository.findById(origenId)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Origen de demanda no encontrado"));

        Integer rolId = usuarioActual.rolId();

        boolean permitido = Roles.esInspector(rolId)
                ? OrigenDemanda.DE_INSPECCION.contains(origen.getNombre())
                : Roles.esPersonalAdministrativo(rolId)
                && OrigenDemanda.DE_ADMINISTRACION.contains(origen.getNombre());

        if (!permitido) {
            throw new ReglaNegocioException(
                    "El origen elegido no corresponde a tu rol.");
        }

        return origen;
    }

    private Ubicacion ubicacionCompleta(Integer ubicacionId) {

        Ubicacion ubicacion = ubicacionRepository.findById(ubicacionId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Ubicación no encontrada"));

        if (Textos.limpiar(ubicacion.getCalle()) == null
                || Textos.limpiar(ubicacion.getNumero()) == null
                || Textos.limpiar(ubicacion.getComuna()) == null
                || Textos.limpiar(ubicacion.getBarrio()) == null) {
            throw new ReglaNegocioException(
                    "La ubicación debe tener calle, altura, comuna y barrio.");
        }

        return ubicacion;
    }

    private TipoIntervencion motivoValido(String motivo) {
        String nombre = Textos.limpiar(motivo);

        return tipoIntervencionRepository.findByNombre(nombre == null ? "" : nombre)
                .orElseThrow(() -> new ReglaNegocioException(
                        "El motivo elegido no es válido."));
    }

    private void verificarAbierta(Demanda demanda) {
        if (Estados.DEMANDA_CANCELADA.equals(demanda.getEstado())
                || Estados.DEMANDA_CERTIFICADA.equals(demanda.getEstado())) {
            throw new ReglaNegocioException(
                    "La demanda está " + Estados.texto(demanda.getEstado())
                            + " y no puede modificarse");
        }
    }

    private static void anotar(
            List<String> cambios, String campo, String antes, String despues) {

        if (!Objects.equals(antes, despues)) {
            cambios.add(campo + ": " + (antes == null ? "—" : antes)
                    + " → " + (despues == null ? "—" : despues));
        }
    }

    private static String textoOrigen(OrigenDemanda origen) {
        if (origen == null) {
            return null;
        }

        return OrigenDemanda.TEXTOS.getOrDefault(origen.getNombre(),
                origen.getDescripcion() != null ? origen.getDescripcion() : origen.getNombre());
    }

    private String textoMotivo(String nombre) {
        if (nombre == null) {
            return null;
        }

        return tipoIntervencionRepository.findByNombre(nombre)
                .map(DemandaService::textoTipo)
                .orElse(nombre);
    }

    private static String textoTipo(TipoIntervencion tipo) {
        return tipo.getDescripcion() != null ? tipo.getDescripcion() : tipo.getNombre();
    }

    private static String textoPrioridad(String prioridad) {
        return prioridad == null ? null : Textos.oracion(prioridad);
    }

    private static String textoUbicacion(Ubicacion ubicacion) {
        if (ubicacion == null) {
            return null;
        }

        return ubicacion.getCalle() + " " + ubicacion.getNumero()
                + ", " + ubicacion.getBarrio()
                + " (comuna " + ubicacion.getComuna() + ")";
    }
}
