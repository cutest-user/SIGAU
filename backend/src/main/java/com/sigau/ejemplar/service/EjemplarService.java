
package com.sigau.ejemplar.service;

import com.sigau.common.Estados;
import com.sigau.common.Textos;
import com.sigau.common.Ubicacion;
import com.sigau.common.exception.RecursoNoEncontradoException;
import com.sigau.common.repository.UbicacionRepository;
import com.sigau.ejemplar.Ejemplar;
import com.sigau.ejemplar.repository.EjemplarRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class EjemplarService {

    private final EjemplarRepository ejemplarRepository;
    private final UbicacionRepository ubicacionRepository;

    public EjemplarService(
            EjemplarRepository ejemplarRepository,
            UbicacionRepository ubicacionRepository) {
        this.ejemplarRepository = ejemplarRepository;
        this.ubicacionRepository = ubicacionRepository;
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

    public Ejemplar guardar(Ejemplar ejemplar) {

        Integer ubicacionId = ejemplar.getUbicacion().getId();

        Ubicacion ubicacion = ubicacionRepository.findById(ubicacionId)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Ubicación no encontrada"));

        ejemplar.setUbicacion(ubicacion);
        ejemplar.setEspecie(Textos.limpiar(ejemplar.getEspecie()));
        ejemplar.setEstado(Estados.EJEMPLAR_ACTIVO);
        ejemplar.setFechaAlta(LocalDateTime.now());

        return ejemplarRepository.save(ejemplar);
    }

    @Transactional
    public Ejemplar actualizar(Integer id, Ejemplar datosActualizados) {

        // Buscar el ejemplar existente
        Ejemplar ejemplar = ejemplarRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Ejemplar no encontrado"));

        // Recuperar las ubicaciones
        Ubicacion ubicacionActual = ejemplar.getUbicacion();
        Ubicacion datosUbicacion = datosActualizados.getUbicacion();

        if (datosUbicacion == null) {
            throw new RecursoNoEncontradoException("La ubicación es obligatoria");
        }

        // Comprobar si cambió algún dato de la dirección
        boolean cambioUbicacion =
                !Objects.equals(normalizar(ubicacionActual.getCalle()), normalizar(datosUbicacion.getCalle()))
                        || !Objects.equals(normalizar(ubicacionActual.getNumero()), normalizar(datosUbicacion.getNumero()))
                        || !Objects.equals(normalizar(ubicacionActual.getBarrio()), normalizar(datosUbicacion.getBarrio()))
                        || !Objects.equals(normalizar(ubicacionActual.getComuna()), normalizar(datosUbicacion.getComuna()))
                        || !Objects.equals(normalizar(ubicacionActual.getReferencia()), normalizar(datosUbicacion.getReferencia()));

        // Si cambió la dirección, crear una ubicación independiente
        if (cambioUbicacion) {
            Ubicacion nuevaUbicacion = new Ubicacion();

            nuevaUbicacion.setCalle(normalizar(datosUbicacion.getCalle()));
            nuevaUbicacion.setNumero(normalizar(datosUbicacion.getNumero()));
            nuevaUbicacion.setBarrio(normalizar(datosUbicacion.getBarrio()));
            nuevaUbicacion.setComuna(normalizar(datosUbicacion.getComuna()));
            nuevaUbicacion.setReferencia(normalizar(datosUbicacion.getReferencia()));

            nuevaUbicacion = ubicacionRepository.save(nuevaUbicacion);

            ejemplar.setUbicacion(nuevaUbicacion);
        }

        // Actualizar los datos del ejemplar
        ejemplar.setEspecie(Textos.limpiar(datosActualizados.getEspecie()));
        ejemplar.setAltura(datosActualizados.getAltura());
        ejemplar.setDap(datosActualizados.getDap());
        ejemplar.setObservaciones(datosActualizados.getObservaciones());

        // Estado y fecha de alta se conservan
        return ejemplarRepository.save(ejemplar);
    }

    private String normalizar(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }

        return valor.trim();
    }
}
