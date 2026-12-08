
# Diagrama Entidad-Relación (DER) de SIGAU

## Descripción

El siguiente diagrama representa las principales entidades del sistema SIGAU, sus relaciones y cardinalidades, de acuerdo con las funcionalidades implementadas.

## Diagrama

```mermaid
erDiagram
    ROL ||--o{ USUARIO : asigna

    ORIGEN_DEMANDA ||--o{ DEMANDA : origina
    USUARIO ||--o{ DEMANDA : registra
    UBICACION o|--o{ DEMANDA : referencia

    UBICACION ||--o{ EJEMPLAR : ubica

    DEMANDA ||--o| CERTIFICACION : recibe
    USUARIO ||--o{ CERTIFICACION : registra

    DEMANDA ||--o{ DERIVACION : genera
    USUARIO ||--o{ DERIVACION : registra

    DEMANDA ||--o{ INTERVENCION : requiere
    EJEMPLAR ||--o{ INTERVENCION : recibe
    TIPO_INTERVENCION ||--o{ INTERVENCION : clasifica
    INTERVENCION o|--o{ INTERVENCION : antecede_a

    USUARIO ||--o{ INSPECCION : realiza
    EJEMPLAR ||--o{ INSPECCION : recibe
    INSPECCION ||--o{ EVIDENCIA_INSPECCION : documenta

    DEMANDA ||--o{ DEMANDA_EJEMPLAR : relaciona
    EJEMPLAR ||--o{ DEMANDA_EJEMPLAR : relaciona

    INSPECCION ||--o{ INSPECCION_DEMANDA : relaciona
    DEMANDA ||--o{ INSPECCION_DEMANDA : relaciona

    USUARIO ||--o{ VERIFICACION : realiza
    INTERVENCION ||--o{ VERIFICACION : recibe

    USUARIO ||--o{ HISTORIAL : registra
    INTERVENCION o|--o{ HISTORIAL : referencia
```
