erDiagram
ROL {
INT id PK
VARCHAR_50 nombre UK
VARCHAR_255 descripcion
}

    USUARIO {
        INT id PK
        VARCHAR_100 nombre
        VARCHAR_150 apellido
        VARCHAR_150 email UK
        VARCHAR_255 password_hash
        INT rol_id FK
        BOOLEAN activo
    }

    UBICACION {
        INT id PK
        VARCHAR_150 calle
        VARCHAR_20 numero
        VARCHAR_100 barrio
        VARCHAR_50 comuna
        VARCHAR_255 referencia
    }

    EJEMPLAR {
        INT id PK
        VARCHAR_100 especie
        DECIMAL_5_2 altura
        DECIMAL_6_2 dap
        INT ubicacion_id FK
        VARCHAR_50 estado
        DATETIME fecha_alta
        TEXT observaciones
    }

    ORIGEN_DEMANDA {
        INT id PK
        VARCHAR_50 nombre UK
        VARCHAR_255 descripcion
    }

    DEMANDA {
        INT id PK
        INT origen_id FK
        INT usuario_id FK
        INT ubicacion_id FK
        DATETIME fecha
        VARCHAR_255 motivo
        TEXT descripcion
        VARCHAR_50 estado
        VARCHAR_20 prioridad
        DATETIME fecha_cierre
        TEXT observaciones
    }

    DEMANDA_EJEMPLAR {
        INT demanda_id PK, FK
        INT ejemplar_id PK, FK
        DATETIME fecha_asociacion
        VARCHAR_255 observacion
    }

    INSPECCION {
        INT id PK
        INT ejemplar_id FK
        INT inspector_id FK
        DATE fecha
        VARCHAR_100 especie_identificada
        DECIMAL_5_2 altura
        DECIMAL_6_2 dap
        TEXT diagnostico
        TEXT observaciones
        VARCHAR_50 estado
    }

    INSPECCION_DEMANDA {
        INT inspeccion_id PK, FK
        INT demanda_id PK, FK
    }

    EVIDENCIA_INSPECCION {
        INT id PK
        INT inspeccion_id FK
        VARCHAR_500 url
        VARCHAR_255 descripcion
        DATE fecha
    }

    TIPO_INTERVENCION {
        INT id PK
        VARCHAR_100 nombre UK
        VARCHAR_255 descripcion
    }

    INTERVENCION {
        INT id PK
        INT demanda_id FK
        INT ejemplar_id FK
        INT tipo_intervencion_id FK
        VARCHAR_50 estado
        DATE fecha_planificada
        DATE fecha_ejecucion
        INT intervencion_previa_id FK
        TEXT observaciones
    }

    EVIDENCIA_INTERVENCION {
        INT id PK
        INT intervencion_id FK
        VARCHAR_500 url
        VARCHAR_255 descripcion
        DATETIME fecha
    }

    VERIFICACION {
        INT id PK
        INT intervencion_id FK
        INT usuario_id FK
        DATE fecha
        VARCHAR_50 resultado
        VARCHAR_500 evidencia
        TEXT observaciones
    }

    CERTIFICACION {
        VARCHAR_100 id PK
        INT demanda_id FK, UK
        INT usuario_id FK
        DATE fecha
        VARCHAR_50 estado
        TEXT observaciones
    }

    DERIVACION {
        INT id PK
        INT demanda_id FK
        INT usuario_id FK
        VARCHAR_50 sistema_destino
        DATE fecha
        VARCHAR_50 estado
        VARCHAR_100 referencia_externa
        TEXT observaciones
    }

    HISTORIAL {
        INT id PK
        VARCHAR_50 entidad
        INT entidad_id
        INT intervencion_id FK
        VARCHAR_50 estado_anterior
        VARCHAR_50 estado_nuevo
        INT usuario_id FK
        DATE fecha
        TEXT observacion
    }

    ROL ||--o{ USUARIO : tiene
    UBICACION o|--o{ EJEMPLAR : ubica
    ORIGEN_DEMANDA ||--o{ DEMANDA : origina
    USUARIO ||--o{ DEMANDA : registra
    UBICACION o|--o{ DEMANDA : referencia

    DEMANDA ||--o{ DEMANDA_EJEMPLAR : contiene
    EJEMPLAR ||--o{ DEMANDA_EJEMPLAR : vincula

    EJEMPLAR ||--o{ INSPECCION : recibe
    USUARIO ||--o{ INSPECCION : realiza
    INSPECCION ||--o{ INSPECCION_DEMANDA : vincula
    DEMANDA ||--o{ INSPECCION_DEMANDA : vincula
    INSPECCION ||--o{ EVIDENCIA_INSPECCION : contiene

    DEMANDA ||--o{ INTERVENCION : requiere
    EJEMPLAR ||--o{ INTERVENCION : recibe
    TIPO_INTERVENCION ||--o{ INTERVENCION : clasifica
    INTERVENCION o|--o{ INTERVENCION : anterior_a
    INTERVENCION ||--o{ EVIDENCIA_INTERVENCION : contiene

    INTERVENCION ||--o{ VERIFICACION : recibe
    USUARIO ||--o{ VERIFICACION : realiza

    DEMANDA ||--o| CERTIFICACION : genera
    USUARIO ||--o{ CERTIFICACION : registra

    DEMANDA ||--o{ DERIVACION : genera
    USUARIO ||--o{ DERIVACION : registra

    INTERVENCION o|--o{ HISTORIAL : referencia
    USUARIO ||--o{ HISTORIAL : registra


## Consideraciones sobre el esquema

El esquema relacional refleja la estructura definida en el archivo `schema.sql` del proyecto. Por este motivo, incluye la tabla `EVIDENCIA_INTERVENCION`, que actualmente no cuenta con una funcionalidad de gestión implementada en la aplicación. Su inclusión permite contemplar una posible ampliación futura del sistema para registrar evidencias fotográficas o documentales asociadas a las intervenciones.