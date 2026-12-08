package com.sigau.common.repository;

import com.sigau.common.Ubicacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UbicacionRepository extends JpaRepository<Ubicacion, Integer> {

    List<Ubicacion> findByNumeroIgnoreCaseOrderByIdAsc(String numero);
}
