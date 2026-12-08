package com.sigau.intervencion.repository;

import com.sigau.intervencion.TipoIntervencion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TipoIntervencionRepository
        extends JpaRepository<TipoIntervencion, Integer> {

    Optional<TipoIntervencion> findByNombre(String nombre);
}
