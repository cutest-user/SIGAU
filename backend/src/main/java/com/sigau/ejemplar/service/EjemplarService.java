package com.sigau.ejemplar.service;

import com.sigau.common.Estados;
import com.sigau.common.Textos;
import com.sigau.common.Ubicacion;
import com.sigau.common.exception.RecursoNoEncontradoException;
import com.sigau.common.exception.ReglaNegocioException;
import com.sigau.common.repository.UbicacionRepository;
import com.sigau.common.service.UbicacionService;
import com.sigau.ejemplar.Ejemplar;
import com.sigau.ejemplar.repository.EjemplarRepository;
import com.sigau.historial.service.HistorialService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class EjemplarService {

    private final EjemplarRepository ejemplarRepository;
    private final UbicacionRepository ubicacionRepository;
    private final UbicacionService ubicacionService;
    private final HistorialService historialService;

    public EjemplarService(
            EjemplarRepository ejemplarRepository,
            UbicacionRepository ubicacionRepository,
            UbicacionService ubicacionService,
            HistorialService historialService) {
        this.ejemplarRepository = ejemplarRepository;
        this.ubicacionRepository = ubicacionRepository;
        this.ubicacionService = ubicacionService;
        this.historialService = historialService;
    }

    public List<Ejemplar> listarTodos() {
        return ejemplarRepository.findAll();
    }

    public List<Ejemplar> listarPorUbicacion(Integer ubicacionId) {
        return ejemplarRepository.findByUbicacion_Id(ubicacionId);
    }

    public Optional<Ejemplar> buscarPorId(Integer id) {
        return ejemplarRepository.findById(id);
    }

    @Transactional
    public Ejemplar guardar(Ejemplar ejemplar) {

        if (ejemplar.getUbicacion() == null || ejemplar.getUbicacion().getId() == null) {
            throw new ReglaNegocioException("La ubicación del ejemplar es obligatoria.");
        }

        Ubicacion ubicacion = ubicacionRepository.findById(ejemplar.getUbicacion().getId())
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Ubicación no encontrada"));

        if (Textos.limpiar(ubicacion.getNumero()) == null
                || Textos.limpiar(ubicacion.getBarrio()) == null
                || Textos.limpiar(ubicacion.getComuna()) == null) {
            throw new ReglaNegocioException(
                    "La ubicación debe tener calle, altura, comuna y barrio.");
        }

        String especie = especieNormalizada(ejemplar.getEspecie());

        if (especie == null) {
            throw new ReglaNegocioException("La especie es obligatoria.");
        }

        ejemplar.setId(null);
        ejemplar.setUbicacion(ubicacion);
        ejemplar.setEspecie(especie);
        ejemplar.setObservaciones(Textos.limpiar(ejemplar.getObservaciones()));
        ejemplar.setEstado(Estados.EJEMPLAR_ACTIVO);
        ejemplar.setFechaAlta(LocalDateTime.now());

        Ejemplar guardado = ejemplarRepository.save(ejemplar);

        historialService.registrar(
                HistorialService.EJEMPLAR,
                guardado.getId(),
                null,
                Estados.EJEMPLAR_ACTIVO,
                null,
                "Ejemplar registrado. Especie: " + especie);

        return guardado;
    }

    @Transactional
    public Ejemplar actualizar(Integer id, Ejemplar datosActualizados) {

        Ejemplar ejemplar = ejemplarRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Ejemplar no encontrado"));

        Ubicacion datosUbicacion = datosActualizados.getUbicacion();

        if (datosUbicacion == null) {
            throw new ReglaNegocioException("La ubicación es obligatoria.");
        }

        String especie = especieNormalizada(datosActualizados.getEspecie());

        if (especie == null) {
            throw new ReglaNegocioException("La especie es obligatoria.");
        }

        // Si la dirección cambió se reutiliza la ubicación equivalente o se
        // crea una nueva, sin modificar la que comparten otros registros.
        Ubicacion ubicacion = ubicacionService.guardar(
                datosUbicacion.getCalle(),
                datosUbicacion.getNumero(),
                datosUbicacion.getBarrio(),
                datosUbicacion.getComuna(),
                datosUbicacion.getReferencia());

        List<String> cambios = new ArrayList<>();

        if (!Objects.equals(ejemplar.getUbicacion().getId(), ubicacion.getId())) {
            cambios.add("Ubicación: " + textoUbicacion(ejemplar.getUbicacion())
                    + " → " + textoUbicacion(ubicacion));
            ejemplar.setUbicacion(ubicacion);
        }

        String observaciones = Textos.limpiar(datosActualizados.getObservaciones());

        if (!Objects.equals(ejemplar.getObservaciones(), observaciones)) {
            cambios.add("Observaciones actualizadas");
            ejemplar.setObservaciones(observaciones);
        }

        return aplicarMedidas(
                ejemplar,
                especie,
                datosActualizados.getAltura(),
                datosActualizados.getDap(),
                cambios,
                "Datos del ejemplar actualizados");
    }

    // Lo usa la inspección: si el inspector midió o identificó algo distinto
    // a lo registrado, el ejemplar se actualiza y el cambio queda en su historial.
    @Transactional
    public Ejemplar actualizarDesdeInspeccion(
            Ejemplar ejemplar,
            String especie,
            BigDecimal altura,
            BigDecimal dap,
            Integer inspeccionId) {

        String especieFinal = especie != null ? especieNormalizada(especie) : ejemplar.getEspecie();
        BigDecimal alturaFinal = altura != null ? altura : ejemplar.getAltura();
        BigDecimal dapFinal = dap != null ? dap : ejemplar.getDap();

        return aplicarMedidas(
                ejemplar,
                especieFinal,
                alturaFinal,
                dapFinal,
                new ArrayList<>(),
                "Actualizado por la inspección #" + inspeccionId);
    }

    private Ejemplar aplicarMedidas(
            Ejemplar ejemplar,
            String especie,
            BigDecimal altura,
            BigDecimal dap,
            List<String> cambios,
            String encabezado) {

        String especieAnterior = ejemplar.getEspecie();
        boolean cambiaEspecie = !Objects.equals(
                Textos.clave(especieAnterior), Textos.clave(especie));

        if (cambiaEspecie) {
            cambios.add(0, "Especie: " + (especieAnterior == null ? "sin identificar" : especieAnterior)
                    + " → " + especie);
        }

        if (distinto(ejemplar.getAltura(), altura)) {
            cambios.add("Altura: " + texto(ejemplar.getAltura(), "m")
                    + " → " + texto(altura, "m"));
        }

        if (distinto(ejemplar.getDap(), dap)) {
            cambios.add("DAP: " + texto(ejemplar.getDap(), "cm")
                    + " → " + texto(dap, "cm"));
        }

        if (cambios.isEmpty()) {
            return ejemplar;
        }

        ejemplar.setEspecie(especie);
        ejemplar.setAltura(altura);
        ejemplar.setDap(dap);

        String estadoAnterior = null;
        String estadoNuevo = null;
        String titulo = encabezado;

        // Un ejemplar extraído al que se le carga otra especie es una reposición:
        // se plantó un árbol nuevo en el mismo lugar y el registro sigue el
        // mismo historial.
        if (Estados.EJEMPLAR_EXTRAIDO.equals(ejemplar.getEstado()) && cambiaEspecie) {
            estadoAnterior = Estados.EJEMPLAR_EXTRAIDO;
            estadoNuevo = Estados.EJEMPLAR_ACTIVO;
            titulo = "Reposición en el mismo lugar";
            ejemplar.setEstado(Estados.EJEMPLAR_ACTIVO);
        }

        Ejemplar guardado = ejemplarRepository.save(ejemplar);

        historialService.registrar(
                HistorialService.EJEMPLAR,
                guardado.getId(),
                estadoAnterior,
                estadoNuevo,
                null,
                titulo + ". " + String.join(" · ", cambios));

        return guardado;
    }

    // Reutiliza la forma en que la especie ya está escrita en otros ejemplares
    // para que "fresno", "FRESNO" y "Fresno" sean la misma.
    public String especieNormalizada(String especie) {
        String limpia = Textos.limpiar(especie);

        if (limpia == null) {
            return null;
        }

        String clave = Textos.clave(limpia);

        return ejemplarRepository.listarEspecies()
                .stream()
                .filter(existente -> Textos.clave(existente).equals(clave))
                .findFirst()
                .map(Textos::oracion)
                .orElse(Textos.oracion(limpia));
    }

    private static boolean distinto(BigDecimal antes, BigDecimal despues) {
        if (antes == null || despues == null) {
            return antes != despues;
        }

        return antes.compareTo(despues) != 0;
    }

    private static String texto(BigDecimal valor, String unidad) {
        return valor == null ? "sin dato" : valor.stripTrailingZeros().toPlainString() + " " + unidad;
    }

    private static String textoUbicacion(Ubicacion ubicacion) {
        if (ubicacion == null) {
            return "sin ubicación";
        }

        return ubicacion.getCalle() + " " + Objects.toString(ubicacion.getNumero(), "")
                + (ubicacion.getBarrio() != null ? ", " + ubicacion.getBarrio() : "");
    }
}
