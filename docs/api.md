# API REST — SIGAU

Los endpoints están organizados según los módulos definidos en `docs/modulos.md`. Todas las rutas, salvo el login, requieren el encabezado `Authorization: Bearer <token>`.

Cuando una operación falla, la API responde con un cuerpo `{ "error": "...", "mensaje": "..." }`. Los errores de validación agregan una lista `detalles` con un mensaje por campo.

| Código | Cuándo se devuelve                                                        |
| ------ | ------------------------------------------------------------------------- |
| 400    | Datos inválidos o regla de negocio incumplida.                            |
| 401    | Falta el token, venció o las credenciales son incorrectas.                |
| 403    | El rol del usuario no tiene permiso para la operación.                    |
| 404    | El recurso no existe.                                                     |
| 409    | Conflicto con un dato existente (duplicado o restricción de integridad).  |

## Permisos por rol

| Rol                     | Puede                                                                                                                                       |
| ----------------------- | ------------------------------------------------------------------------------------------------------------------------------------------- |
| INSPECTOR               | Ingresar demandas de oficio, registrar y editar ejemplares, asociarlos a demandas, registrar inspecciones, evidencias, intervenciones y verificaciones. |
| ADMINISTRATIVO          | Ingresar demandas (Reclamo 147, Gerencia, Emergencia 103), certificar con el número de orden de SAP y derivar demandas certificadas.          |
| ADMINISTRADOR           | Lo mismo que ADMINISTRATIVO y además gestionar usuarios.                                                                                    |
| Todos                   | Consultar demandas, ejemplares, historiales y reportes. Corregir los datos de una demanda propia mientras esté abierta.                      |

El usuario que figura en cada registro (inspector, responsable de una verificación, certificación o derivación, quien ingresa una demanda) se toma del token y no del cuerpo de la petición.

## Autenticación

| Método | Endpoint          | Descripción                                   |
| ------ | ----------------- | --------------------------------------------- |
| POST   | `/api/auth/login` | Autenticar un usuario y obtener un token JWT. |

## Usuarios (ADMINISTRADOR)

| Método | Endpoint             | Descripción                                                              |
| ------ | -------------------- | ------------------------------------------------------------------------ |
| GET    | `/api/usuarios`      | Consultar usuarios.                                                      |
| GET    | `/api/usuarios/{id}` | Consultar un usuario específico.                                         |
| POST   | `/api/usuarios`      | Registrar un usuario (contraseña de 8 a 72 caracteres, rol 1, 2 o 3).     |
| PUT    | `/api/usuarios/{id}` | Modificar un usuario. Con `activo` en `false` queda dado de baja.        |

## Ubicaciones

| Método | Endpoint               | Descripción                                                                                              |
| ------ | ---------------------- | -------------------------------------------------------------------------------------------------------- |
| GET    | `/api/ubicaciones`     | Consultar ubicaciones.                                                                                   |
| GET    | `/api/ubicaciones/{id}`| Consultar una ubicación.                                                                                 |
| POST   | `/api/ubicaciones`     | Registrar una ubicación. Se limpian los espacios y, si ya existe la misma calle, altura y barrio, se devuelve la existente. |

## Ejemplares

| Método | Endpoint                             | Descripción                                                    |
| ------ | ------------------------------------ | -------------------------------------------------------------- |
| GET    | `/api/ejemplares`                    | Consultar ejemplares.                                          |
| GET    | `/api/ejemplares?ubicacionId={id}`   | Consultar los ejemplares de una ubicación (control de duplicados). |
| GET    | `/api/ejemplares/{id}`               | Consultar el detalle de un ejemplar.                           |
| POST   | `/api/ejemplares`                    | Registrar un ejemplar (INSPECTOR). Se crea en estado `ACTIVO`. |

## Demandas

| Método | Endpoint                                      | Descripción                                                                                      |
| ------ | --------------------------------------------- | ------------------------------------------------------------------------------------------------ |
| GET    | `/api/demandas`                               | Consultar demandas.                                                                              |
| GET    | `/api/demandas/{id}`                          | Consultar el detalle de una demanda.                                                             |
| GET    | `/api/demandas/posibles-duplicadas?ubicacionId={id}` | Demandas abiertas (ingresadas o en gestión) en la misma ubicación.                        |
| POST   | `/api/demandas`                               | Registrar una demanda. Queda `INGRESADA`. Origen, motivo y ubicación completa son obligatorios.  |
| PUT    | `/api/demandas/{id}`                          | Corregir una demanda abierta. Solo quien la ingresó; el cambio queda en el historial.            |
| PATCH  | `/api/demandas/{id}/cancelacion`              | Cancelar una demanda (quien la ingresó o un inspector). Exige `observacion` y que no tenga intervenciones activas. |
| GET    | `/api/origenes-demanda`                       | Orígenes que puede elegir el usuario según su rol.                                               |
| POST   | `/api/demandas-ejemplares`                    | Asociar un ejemplar activo a una demanda abierta (INSPECTOR).                                    |

Estados de una demanda: `INGRESADA`, `EN_GESTION` (al registrarse la primera intervención), `CERTIFICADA` y `CANCELADA`.

## Inspecciones

| Método | Endpoint                                      | Descripción                                   |
| ------ | --------------------------------------------- | --------------------------------------------- |
| GET    | `/api/inspecciones`                           | Consultar inspecciones.                       |
| GET    | `/api/inspecciones/{id}`                      | Consultar una inspección.                     |
| POST   | `/api/inspecciones`                           | Registrar una inspección (INSPECTOR).         |
| GET    | `/api/evidencias-inspeccion/inspeccion/{id}`  | Consultar las evidencias de una inspección.   |
| POST   | `/api/evidencias-inspeccion`                  | Registrar una evidencia (INSPECTOR).          |

## Intervenciones

| Método | Endpoint                             | Descripción                                                                          |
| ------ | ------------------------------------ | ------------------------------------------------------------------------------------ |
| GET    | `/api/intervenciones`                | Consultar intervenciones. Admite `?demandaId={id}`.                                  |
| GET    | `/api/intervenciones/{id}`           | Consultar una intervención.                                                          |
| POST   | `/api/intervenciones`                | Registrar una intervención (INSPECTOR). Queda `PENDIENTE`.                           |
| PATCH  | `/api/intervenciones/{id}/estado`    | Cambiar el estado (INSPECTOR).                                                       |
| GET    | `/api/tipos-intervencion`            | Consultar los tipos de intervención.                                                 |

Transiciones permitidas: `PENDIENTE` → `PLANIFICADA`, `EN_EJECUCION` o `CANCELADA`; `PLANIFICADA` → `EN_EJECUCION` o `CANCELADA`; `EN_EJECUCION` → `REALIZADA` o `CANCELADA`. Una intervención solo se marca realizada después de iniciarla, y para iniciarla o realizarla tiene que tener fecha prevista.

Reglas:

* El ejemplar debe estar asociado a la demanda.
* Una intervención previa debe ser de la misma demanda y del mismo ejemplar. No se puede iniciar ni realizar una intervención hasta que su previa esté realizada.
* Al pasar a `REALIZADA` una `EXTRACCION`, el ejemplar pasa a `EXTRAIDO`.
* Cada cambio queda registrado en el historial.

## Verificaciones, certificaciones y derivaciones

| Método | Endpoint                          | Descripción                                                                                      |
| ------ | --------------------------------- | ------------------------------------------------------------------------------------------------ |
| GET    | `/api/verificaciones`             | Consultar verificaciones.                                                                        |
| GET    | `/api/verificaciones/{id}`        | Consultar una verificación.                                                                      |
| POST   | `/api/verificaciones`             | Registrar una verificación (INSPECTOR) sobre una intervención realizada. Resultado `APROBADA` o `NO_APROBADA`. |
| GET    | `/api/certificaciones`            | Consultar certificaciones.                                                                       |
| GET    | `/api/certificaciones/{id}`       | Consultar una certificación por número de orden.                                                 |
| POST   | `/api/certificaciones`            | Certificar una demanda con el número de orden de SAP (ADMINISTRATIVO o ADMINISTRADOR).           |
| PUT    | `/api/certificaciones/{id}`       | Corregir el número de orden. Cuerpo: `{ "numeroOrden": "..." }`.                                |
| GET    | `/api/derivaciones`               | Consultar derivaciones.                                                                          |
| GET    | `/api/derivaciones/{id}`          | Consultar una derivación.                                                                        |
| POST   | `/api/derivaciones`               | Derivar una demanda certificada (ADMINISTRATIVO o ADMINISTRADOR) a `147`, `SAP` o `ARBOPEDIA`.   |

Para certificar, la demanda debe estar `EN_GESTION`, todas sus intervenciones no canceladas deben estar realizadas y cada una debe tener una verificación aprobada. Al certificar, la demanda pasa a `CERTIFICADA`, la certificación queda `APROBADA` y se completa la fecha de cierre. Solo se deriva una demanda con la certificación aprobada y una vez por sistema.

## Seguimiento, historial y reportes

| Método | Endpoint                                      | Descripción                                                                         |
| ------ | --------------------------------------------- | ----------------------------------------------------------------------------------- |
| GET    | `/api/seguimiento/demanda/{id}`               | Demanda con sus ejemplares, intervenciones, verificaciones, certificación y cambios. |
| GET    | `/api/seguimiento/ejemplar/{id}/demandas`     | Demandas asociadas a un ejemplar.                                                   |
| GET    | `/api/seguimiento/ejemplar/{id}/historial`    | Historial completo de un ejemplar, con los cambios registrados.                     |
| GET    | `/api/historial?entidad={tipo}&id={id}`       | Cambios de estado de una `DEMANDA`, `EJEMPLAR` o `INTERVENCION`.                    |
| GET    | `/api/reportes`                               | Totales y distribución de demandas, intervenciones, inspecciones y ejemplares.      |
