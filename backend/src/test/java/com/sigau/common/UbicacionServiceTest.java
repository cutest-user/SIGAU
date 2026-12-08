package com.sigau.common;

import com.sigau.common.dto.UbicacionRequest;
import com.sigau.common.exception.ReglaNegocioException;
import com.sigau.common.repository.UbicacionRepository;
import com.sigau.common.service.UbicacionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UbicacionServiceTest {

    @Mock
    private UbicacionRepository ubicacionRepository;

    @InjectMocks
    private UbicacionService ubicacionService;

    private UbicacionRequest pedido(String calle, String numero, String barrio, String comuna) {
        UbicacionRequest request = new UbicacionRequest();
        request.setCalle(calle);
        request.setNumero(numero);
        request.setBarrio(barrio);
        request.setComuna(comuna);
        return request;
    }

    @Test
    void reconoceLaMismaDireccionEscritaDeOtraFormaYLaCorrige() {
        Ubicacion existente = new Ubicacion();
        existente.setCalle("av rivadavia");
        existente.setNumero("1200");
        existente.setBarrio("balvanera");

        when(ubicacionRepository.findByNumeroIgnoreCaseOrderByIdAsc("1200"))
                .thenReturn(List.of(existente));
        when(ubicacionRepository.save(any(Ubicacion.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        Ubicacion resultado = ubicacionService.guardar(
                pedido("  AV.  Rivadavia ", "1200", "Balvanera", "3"));

        assertSame(existente, resultado);
        assertEquals("Av. Rivadavia", resultado.getCalle());
        assertEquals("Balvanera", resultado.getBarrio());
        assertEquals("3", resultado.getComuna());
    }

    @Test
    void noVuelveAGuardarUnaDireccionYaNormalizada() {
        Ubicacion existente = new Ubicacion();
        existente.setCalle("Av. Corrientes");
        existente.setNumero("500");
        existente.setBarrio("Almagro");
        existente.setComuna("5");

        when(ubicacionRepository.findByNumeroIgnoreCaseOrderByIdAsc("500"))
                .thenReturn(List.of(existente));

        Ubicacion resultado = ubicacionService.guardar(
                pedido("avenida corrientes", "500", "almagro", null));

        assertSame(existente, resultado);
        verify(ubicacionRepository, never()).save(any());
    }

    @Test
    void guardaLaDireccionNuevaNormalizadaYCompletaLaComuna() {
        when(ubicacionRepository.findByNumeroIgnoreCaseOrderByIdAsc("500"))
                .thenReturn(List.of());
        when(ubicacionRepository.save(any(Ubicacion.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        Ubicacion resultado = ubicacionService.guardar(
                pedido("  avenida   corrientes ", " 0500 ", "almagro", null));

        assertEquals("Av. Corrientes", resultado.getCalle());
        assertEquals("500", resultado.getNumero());
        assertEquals("Almagro", resultado.getBarrio());
        assertEquals("5", resultado.getComuna());
    }

    @Test
    void aceptaCallesSinNumero() {
        assertEquals("S/N", UbicacionService.normalizarAltura("s/n"));
    }

    @Test
    void rechazaAlturasConLetras() {
        assertThrows(ReglaNegocioException.class,
                () -> UbicacionService.normalizarAltura("12a"));
    }

    @Test
    void rechazaUnBarrioQueNoEsDeLaComunaIndicada() {
        assertThrows(ReglaNegocioException.class,
                () -> UbicacionService.normalizarComuna("1", "Palermo"));
    }
}
