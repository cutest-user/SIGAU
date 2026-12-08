package com.sigau.demanda;

import jakarta.persistence.*;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@Entity
@Table(name = "origen_demanda")
public class OrigenDemanda {

    public static final String RECLAMO_147 = "RECLAMO_147";
    public static final String GERENCIA = "GERENCIA";
    public static final String EMERGENCIA = "EMERGENCIA";
    public static final String OFICIO = "OFICIO";

    // Orígenes que puede cargar el personal administrativo y el administrador.
    public static final Set<String> DE_ADMINISTRACION =
            Set.of(RECLAMO_147, GERENCIA, EMERGENCIA);

    // El inspector solo ingresa demandas detectadas en recorrida.
    public static final Set<String> DE_INSPECCION = Set.of(OFICIO);

    public static final Map<String, String> TEXTOS = new LinkedHashMap<>();

    static {
        TEXTOS.put(RECLAMO_147, "Reclamo 147");
        TEXTOS.put(GERENCIA, "Gerencia");
        TEXTOS.put(EMERGENCIA, "Emergencia 103");
        TEXTOS.put(OFICIO, "Oficio");
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(length = 50)
    private String nombre;

    @Column(length = 255)
    private String descripcion;

    public OrigenDemanda() {


    }
    public Integer getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
