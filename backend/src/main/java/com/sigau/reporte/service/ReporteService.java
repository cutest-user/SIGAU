package com.sigau.reporte.service;

import com.sigau.common.Estados;
import com.sigau.reporte.dto.ReporteResponseDTO;
import com.sigau.reporte.dto.SeguimientoDemandasDTO;
import com.sigau.reporte.repository.ReporteRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReporteService {

    private final ReporteRepository reporteRepository;

    public ReporteService(ReporteRepository reporteRepository) {
        this.reporteRepository = reporteRepository;
    }

    public ReporteResponseDTO generarReporte() {

        ReporteResponseDTO reporte = new ReporteResponseDTO();

        // Demandas
        reporte.setTotalDemandas(reporteRepository.count());
        reporte.setDemandasPorEstado(
                convertirResultados(reporteRepository.contarDemandasPorEstado())
        );
        reporte.setDemandasPorOrigen(
                convertirResultados(reporteRepository.contarDemandasPorOrigen())
        );

        // Intervenciones
        reporte.setTotalIntervenciones(reporteRepository.contarIntervenciones());
        reporte.setIntervencionesPorTipo(
                convertirResultados(reporteRepository.contarIntervencionesPorTipo())
        );
        reporte.setIntervencionesPorEstado(
                convertirResultados(reporteRepository.contarIntervencionesPorEstado())
        );

        // Inspecciones
        reporte.setTotalInspecciones(reporteRepository.contarInspecciones());

        // Ejemplares
        reporte.setTotalEjemplares(reporteRepository.contarEjemplares());
        reporte.setEjemplaresPorEstado(
                convertirResultados(reporteRepository.contarEjemplaresPorEstado())
        );

        reporte.setSeguimientoDemandas(calcularSeguimientoDemandas());

        return reporte;
    }


    private SeguimientoDemandasDTO calcularSeguimientoDemandas() {

        SeguimientoDemandasDTO seguimiento = new SeguimientoDemandasDTO();

        LocalDateTime ahora = LocalDateTime.now();

        // Estados que se consideran abiertos
        List<String> estadosAbiertos = List.of(
                Estados.DEMANDA_INGRESADA,
                Estados.DEMANDA_EN_GESTION
        );

        // Antigüedad de las demandas abiertas
        List<LocalDateTime> fechasAbiertas =
                reporteRepository.obtenerFechasDemandasAbiertas(estadosAbiertos);

        long sumaAntiguedad = 0;
        long antiguedadMaxima = 0;
        long demandasVencidas = 0;

        for (LocalDateTime fecha : fechasAbiertas) {

            long dias = ChronoUnit.DAYS.between(fecha, ahora);

            sumaAntiguedad += dias;

            if (dias > antiguedadMaxima) {
                antiguedadMaxima = dias;
            }

            if (dias > 30) {
                demandasVencidas++;
            }
        }

        seguimiento.setDemandasAbiertas((long) fechasAbiertas.size());

        seguimiento.setAntiguedadPromedioDias(
                fechasAbiertas.isEmpty()
                        ? null
                        : (double) sumaAntiguedad / fechasAbiertas.size()
        );

        seguimiento.setAntiguedadMaximaDias(antiguedadMaxima);
        seguimiento.setDemandasVencidas(demandasVencidas);

        // Tiempo promedio de resolución de demandas certificadas
        List<Object[]> fechasCertificadas =
                reporteRepository.obtenerFechasDemandasCertificadas(
                        Estados.DEMANDA_CERTIFICADA
                );

        long sumaResolucion = 0;

        for (Object[] fila : fechasCertificadas) {

            LocalDateTime fechaIngreso = (LocalDateTime) fila[0];
            LocalDateTime fechaCierre = (LocalDateTime) fila[1];

            sumaResolucion += ChronoUnit.DAYS.between(
                    fechaIngreso,
                    fechaCierre
            );
        }

        seguimiento.setTiempoPromedioResolucionDias(
                fechasCertificadas.isEmpty()
                        ? null
                        : (double) sumaResolucion / fechasCertificadas.size()
        );

        return seguimiento;
    }


    private Map<String, Long> convertirResultados(List<Object[]> resultados) {

        Map<String, Long> mapa = new LinkedHashMap<>();

        for (Object[] fila : resultados) {

            String clave = fila[0] != null ? fila[0].toString() : "SIN DATO";
            Long cantidad = ((Number) fila[1]).longValue();

            mapa.put(clave, cantidad);
        }

        return mapa;
    }
}

