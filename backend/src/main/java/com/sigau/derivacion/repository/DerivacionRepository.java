package com.sigau.derivacion.repository;

import com.sigau.derivacion.Derivacion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DerivacionRepository
        extends JpaRepository<Derivacion, Integer> {

    boolean existsByDemanda_IdAndSistemaDestino(Integer demandaId, String sistemaDestino);
}
