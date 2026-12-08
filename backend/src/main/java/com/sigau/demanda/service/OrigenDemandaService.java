package com.sigau.demanda.service;

import com.sigau.config.UsuarioActual;
import com.sigau.demanda.OrigenDemanda;
import com.sigau.demanda.repository.OrigenDemandaRepository;
import com.sigau.usuario.Roles;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

@Service
public class OrigenDemandaService {

    private final OrigenDemandaRepository origenDemandaRepository;
    private final UsuarioActual usuarioActual;

    public OrigenDemandaService(
            OrigenDemandaRepository origenDemandaRepository,
            UsuarioActual usuarioActual) {
        this.origenDemandaRepository = origenDemandaRepository;
        this.usuarioActual = usuarioActual;
    }

    // Devuelve solo los orígenes que el usuario puede elegir al cargar una demanda.
    public List<OrigenDemanda> listarTodos() {
        Integer rolId = usuarioActual.rolId();

        Set<String> permitidos = Roles.esInspector(rolId)
                ? OrigenDemanda.DE_INSPECCION
                : Roles.esPersonalAdministrativo(rolId)
                        ? OrigenDemanda.DE_ADMINISTRACION
                        : Set.of();

        List<String> orden = List.copyOf(OrigenDemanda.TEXTOS.keySet());

        return origenDemandaRepository.findAll()
                .stream()
                .filter(origen -> permitidos.contains(origen.getNombre()))
                .sorted(Comparator.comparingInt((OrigenDemanda origen) -> orden.indexOf(origen.getNombre())))
                .toList();
    }
}
