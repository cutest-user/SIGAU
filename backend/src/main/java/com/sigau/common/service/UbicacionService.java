package com.sigau.common.service;

import com.sigau.common.Textos;
import com.sigau.common.Ubicacion;
import com.sigau.common.dto.UbicacionRequest;
import com.sigau.common.exception.RecursoNoEncontradoException;
import com.sigau.common.exception.ReglaNegocioException;
import com.sigau.common.repository.UbicacionRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class UbicacionService {

    public static final String SIN_NUMERO = "S/N";

    // Barrios oficiales de la Ciudad agrupados por comuna.
    private static final Map<Integer, List<String>> BARRIOS_POR_COMUNA = new LinkedHashMap<>();

    // Clave sin tildes ni mayúsculas -> nombre oficial y comuna.
    private static final Map<String, String> BARRIOS = new HashMap<>();
    private static final Map<String, Integer> COMUNA_DEL_BARRIO = new HashMap<>();

    static {
        BARRIOS_POR_COMUNA.put(1, List.of("Retiro", "San Nicolás", "Puerto Madero",
                "San Telmo", "Monserrat", "Constitución"));
        BARRIOS_POR_COMUNA.put(2, List.of("Recoleta"));
        BARRIOS_POR_COMUNA.put(3, List.of("Balvanera", "San Cristóbal"));
        BARRIOS_POR_COMUNA.put(4, List.of("La Boca", "Barracas", "Parque Patricios",
                "Nueva Pompeya"));
        BARRIOS_POR_COMUNA.put(5, List.of("Almagro", "Boedo"));
        BARRIOS_POR_COMUNA.put(6, List.of("Caballito"));
        BARRIOS_POR_COMUNA.put(7, List.of("Flores", "Parque Chacabuco"));
        BARRIOS_POR_COMUNA.put(8, List.of("Villa Soldati", "Villa Riachuelo",
                "Villa Lugano"));
        BARRIOS_POR_COMUNA.put(9, List.of("Liniers", "Mataderos", "Parque Avellaneda"));
        BARRIOS_POR_COMUNA.put(10, List.of("Villa Real", "Monte Castro", "Versalles",
                "Floresta", "Vélez Sarsfield", "Villa Luro"));
        BARRIOS_POR_COMUNA.put(11, List.of("Villa General Mitre", "Villa Devoto",
                "Villa del Parque", "Villa Santa Rita"));
        BARRIOS_POR_COMUNA.put(12, List.of("Coghlan", "Saavedra", "Villa Urquiza",
                "Villa Pueyrredón"));
        BARRIOS_POR_COMUNA.put(13, List.of("Núñez", "Belgrano", "Colegiales"));
        BARRIOS_POR_COMUNA.put(14, List.of("Palermo"));
        BARRIOS_POR_COMUNA.put(15, List.of("Chacarita", "Villa Crespo", "La Paternal",
                "Villa Ortúzar", "Agronomía", "Parque Chas"));

        BARRIOS_POR_COMUNA.forEach((comuna, barrios) -> barrios.forEach(barrio -> {
            BARRIOS.put(Textos.clave(barrio), barrio);
            COMUNA_DEL_BARRIO.put(Textos.clave(barrio), comuna);
        }));

        // Formas en que suelen escribirse algunos barrios.
        BARRIOS.put("montserrat", "Monserrat");
        COMUNA_DEL_BARRIO.put("montserrat", 1);
        BARRIOS.put("paternal", "La Paternal");
        COMUNA_DEL_BARRIO.put("paternal", 15);
        BARRIOS.put("boca", "La Boca");
        COMUNA_DEL_BARRIO.put("boca", 4);
        BARRIOS.put("pompeya", "Nueva Pompeya");
        COMUNA_DEL_BARRIO.put("pompeya", 4);
        BARRIOS.put("velez sarfield", "Vélez Sarsfield");
        COMUNA_DEL_BARRIO.put("velez sarfield", 10);
        BARRIOS.put("villa gral mitre", "Villa General Mitre");
        COMUNA_DEL_BARRIO.put("villa gral mitre", 11);
    }

    private final UbicacionRepository ubicacionRepository;

    public UbicacionService(UbicacionRepository ubicacionRepository) {
        this.ubicacionRepository = ubicacionRepository;
    }

    public List<Ubicacion> listarTodas() {
        return ubicacionRepository.findAll();
    }

    public Ubicacion buscarPorId(Integer id) {
        return ubicacionRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Ubicación no encontrada"));
    }

    public Ubicacion guardar(UbicacionRequest request) {
        return guardar(
                request.getCalle(),
                request.getNumero(),
                request.getBarrio(),
                request.getComuna(),
                request.getReferencia());
    }

    // Devuelve la ubicación ya registrada con la misma dirección o crea una
    // nueva. Los datos se normalizan antes de comparar.
    public Ubicacion guardar(
            String calleIngresada,
            String numeroIngresado,
            String barrioIngresado,
            String comunaIngresada,
            String referenciaIngresada) {

        String calle = Textos.nombreDeCalle(calleIngresada);
        String numero = normalizarAltura(numeroIngresado);
        String barrio = normalizarBarrio(barrioIngresado);
        String comuna = normalizarComuna(comunaIngresada, barrio);
        String referencia = Textos.oracion(referenciaIngresada);

        if (calle == null) {
            throw new ReglaNegocioException("La calle es obligatoria.");
        }

        String claveCalle = Textos.clave(calle);
        String claveBarrio = Textos.clave(barrio);

        // Se compara con la forma normalizada para reconocer también las
        // direcciones cargadas antes con otras mayúsculas o abreviaturas.
        return ubicacionRepository
                .findByNumeroIgnoreCaseOrderByIdAsc(numero)
                .stream()
                .filter(u -> claveCalle.equals(Textos.clave(Textos.nombreDeCalle(u.getCalle())))
                        && claveBarrio.equals(Textos.clave(u.getBarrio())))
                .findFirst()
                .map(existente -> corregirFormato(existente, calle, barrio, comuna))
                .orElseGet(() -> {
                    Ubicacion ubicacion = new Ubicacion();
                    ubicacion.setCalle(calle);
                    ubicacion.setNumero(numero);
                    ubicacion.setBarrio(barrio);
                    ubicacion.setComuna(comuna);
                    ubicacion.setReferencia(referencia);
                    return ubicacionRepository.save(ubicacion);
                });
    }

    // Si la dirección ya existía escrita de otra forma, queda guardada con
    // el formato normalizado.
    private Ubicacion corregirFormato(
            Ubicacion existente, String calle, String barrio, String comuna) {

        boolean cambia = !calle.equals(existente.getCalle())
                || !barrio.equals(existente.getBarrio())
                || !comuna.equals(existente.getComuna());

        if (!cambia) {
            return existente;
        }

        existente.setCalle(calle);
        existente.setBarrio(barrio);
        existente.setComuna(comuna);

        return ubicacionRepository.save(existente);
    }

    public static String normalizarAltura(String valor) {
        String limpio = Textos.limpiar(valor);

        if (limpio == null) {
            throw new ReglaNegocioException(
                    "La altura es obligatoria. Si la calle no tiene número, elegí S/N.");
        }

        String compacto = limpio.replace(" ", "").toUpperCase();

        if (compacto.equals("S/N") || compacto.equals("SN") || compacto.equals("S/Nº")) {
            return SIN_NUMERO;
        }

        if (!compacto.matches("\\d{1,6}")) {
            throw new ReglaNegocioException(
                    "La altura solo admite números o S/N.");
        }

        String sinCeros = compacto.replaceFirst("^0+(?=\\d)", "");

        if (sinCeros.equals("0")) {
            throw new ReglaNegocioException("La altura no puede ser 0.");
        }

        return sinCeros;
    }

    public static String normalizarBarrio(String valor) {
        String clave = Textos.clave(valor);

        if (clave.isEmpty()) {
            throw new ReglaNegocioException("El barrio es obligatorio.");
        }

        String barrio = BARRIOS.get(clave);

        if (barrio == null) {
            throw new ReglaNegocioException(
                    "El barrio indicado no pertenece a la Ciudad de Buenos Aires.");
        }

        return barrio;
    }

    public static String normalizarComuna(String valor, String barrio) {
        Integer comunaDelBarrio = COMUNA_DEL_BARRIO.get(Textos.clave(barrio));
        String limpio = Textos.limpiar(valor);

        if (limpio == null) {
            return String.valueOf(comunaDelBarrio);
        }

        String numero = limpio.replaceAll("(?i)^comuna\\s*", "");
        int comuna;

        try {
            comuna = Integer.parseInt(numero);
        } catch (NumberFormatException e) {
            throw new ReglaNegocioException("La comuna debe ser un número del 1 al 15.");
        }

        if (comuna < 1 || comuna > 15) {
            throw new ReglaNegocioException("La comuna debe ser un número del 1 al 15.");
        }

        if (comunaDelBarrio != null && comunaDelBarrio != comuna) {
            throw new ReglaNegocioException(
                    barrio + " pertenece a la comuna " + comunaDelBarrio + ", no a la "
                            + comuna + ".");
        }

        return String.valueOf(comuna);
    }
}
