
# Módulos — SIGAU

## Módulos Backend

| Módulo | Responsabilidad | Requerimientos | Prioridad |
|---|---|---|---|
| CONFIG | Seguridad, JWT, CORS y configuración general. | RNF02, RNF05 | Alta |
| USUARIO | Gestión de usuarios, roles y permisos. | RF11 | Alta |
| EJEMPLAR | Registro, consulta y actualización de ejemplares arbóreos. | RF03, RF09 | Alta |
| DEMANDA | Registro, clasificación, actualización y relación con ejemplares. | RF01, RF02 | Alta |
| INSPECCION | Registro de inspecciones, observaciones, evidencias y diagnóstico. | RF04, RF05 | Alta |
| INTERVENCION | Gestión de intervenciones, estados y secuencia de tareas. | RF06, RF07 | Alta |
| VERIFICACION | Registro y consulta de verificaciones de intervenciones. | RF08 | Media |
| CERTIFICACION | Gestión de certificaciones asociadas a demandas y órdenes de trabajo SAP. | RF08 | Media |
| SEGUIMIENTO | Consulta de historiales, trazabilidad y estados de demandas, ejemplares e intervenciones. | RF09, RF10 | Media |
| HISTORIAL | Registro de cambios de demandas, ejemplares e intervenciones. | RF09, RNF04 | Alta |
| DERIVACION | Registro y consulta de derivaciones hacia 147, SAP y Arbopedia. | — | Media |
| REPORTE | Generación de indicadores y reportes. | RF12 | Media |
| COMMON | Manejo de excepciones, ubicaciones, utilidades y respuestas comunes de la API. | RNF03, RNF06 | Alta |

## Módulos Frontend

| Módulo | Responsabilidad | Prioridad |
|---|---|---|
| AUTH | Login, manejo de sesión y protección de rutas según rol. | Alta |
| INICIO | Panel general con totales de demandas, ejemplares e intervenciones. | Media |
| DEMANDAS | Alta, listado, detalle, actualización y relación con ejemplares. | Alta |
| EJEMPLARES | Alta, consulta e historial de ejemplares. | Alta |
| INSPECCIONES | Registro de inspecciones, evidencias, observaciones y diagnóstico. | Alta |
| INTERVENCIONES | Planificación, secuencias y gestión de estados. | Alta |
| VERIFICACIONES | Registro y consulta de verificaciones dentro del detalle de cada demanda. | Media |
| CERTIFICACIONES | Consulta y gestión de certificaciones y órdenes de trabajo asociadas. | Media |
| REPORTES | Visualización de indicadores y reportes. | Media |
| ADMIN | Gestión de usuarios y roles. | Alta |

## Relación entre requerimientos funcionales y módulos

| Requerimiento | Módulo responsable |
|---|---|
| RF01 – Registrar y actualizar demandas | DEMANDA |
| RF02 – Asociar demandas con ejemplares | DEMANDA |
| RF03 – Consultar demandas por ejemplar | SEGUIMIENTO |
| RF04 – Registrar inspecciones | INSPECCION |
| RF05 – Registrar fotografías y observaciones | INSPECCION |
| RF06 – Registrar intervenciones | INTERVENCION |
| RF07 – Establecer secuencia de intervenciones | INTERVENCION |
| RF08 – Registrar verificaciones y certificaciones | VERIFICACION / CERTIFICACION |
| RF09 – Consultar historial de un ejemplar | SEGUIMIENTO / HISTORIAL |
| RF10 – Consultar estados y tareas pendientes | SEGUIMIENTO / REPORTE |
| RF11 – Gestionar usuarios y permisos | USUARIO |
| RF12 – Generar información e indicadores | REPORTE |

## Consideraciones

Los módulos de backend representan la organización funcional y técnica de los componentes del servidor, mientras que los módulos de frontend corresponden a las funcionalidades y secciones de la interfaz de usuario.

El módulo SEGUIMIENTO del backend permite consultar información de trazabilidad e historiales. En el frontend, estas consultas se encuentran integradas en las funcionalidades de demandas y ejemplares, por lo que no existe una sección independiente de seguimiento.

El módulo de administración de usuarios corresponde al rol ADMINISTRADOR, responsable de la gestión de cuentas, asignación de roles y administración de la plataforma. El rol ADMINISTRATIVO, en cambio, corresponde al personal de oficina que gestiona demandas, certificaciones y derivaciones según sus permisos.
