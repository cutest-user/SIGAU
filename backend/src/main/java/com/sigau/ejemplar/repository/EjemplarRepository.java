package com.sigau.ejemplar.repository;

import com.sigau.ejemplar.Ejemplar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface EjemplarRepository extends JpaRepository<Ejemplar, Integer> {

    List<Ejemplar> findByUbicacion_Id(Integer ubicacionId);

    @Query("select distinct e.especie from Ejemplar e where e.especie is not null order by e.especie")
    List<String> listarEspecies();
}
