# TP Grupal OO2 - Hito 3 - Grupo 03

## Sistema de Gestión de Festivales Gastronómicos – API REST con Swagger

Aplicación web para la gestión de festivales gastronómicos, sus unidades de venta y el personal asociado. En este hito se incorpora una **API REST** documentada y probada con **Swagger UI**, en la que cada integrante desarrolló un controlador REST con al menos un endpoint `POST` y uno `GET` (este último con filtros por al menos tres parámetros).

> [!NOTE]
> El desarrollo del Hito 3 se realiza en la rama **`api-rest`**. Cada integrante integró su controlador REST mediante un Pull Request a esa rama. Ver la sección [ApiRest](#apirest).

## Integrantes

| Integrante | Usuario de GitHub |
| --- | --- |
| Roberto Andrés Ruiz Pereira | [@rpruiz33](https://github.com/rpruiz33) |
| Federico Matías Salvatierra | [@Fsalvatierra](https://github.com/Fsalvatierra) |
| Leonel Alejandro Soloaga | [@Le0oneL](https://github.com/Le0oneL) |
| Ana Belén Vázquez | [@anavazquez141](https://github.com/anavazquez141) |

## Tecnologías utilizadas

- Java 17 (configurado en Maven con `java.version` 17).
- Spring Boot.
- Spring Web (`@RestController`) para la API REST.
- springdoc-openapi 3.0.3 (Swagger UI / OpenAPI 3) para documentar y probar los endpoints.
- Spring Security.
- Spring Data JPA e Hibernate para la persistencia.
- Bean Validation (`jakarta.validation`) para validar los datos de entrada.
- MySQL como base de datos.
- Maven para la gestión del proyecto y sus dependencias.

## Documentación

- 📑 [Consigna del Trabajo Práctico - Hito 3 (PDF)](./Trabajo_Practico_OO2_Hito_3V2.pdf)
- 📄 [Diagrama de Clases UML (SVG)](./UML.svg)
- 📐 [Diagrama editable en Draw.io (XML)](./UML.drawio)

## Hito 3: API REST con Swagger

- **Branch:** `api-rest`
- **Paquete:** `com.example.hito2grupo3.controllers.api`
- **Base path:** `/api/v1`
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **Especificación OpenAPI (JSON):** `http://localhost:8080/v3/api-docs`

## ApiRest
| `FestivalRestController` | `/api/v1/festivales` | `POST /`, `GET /` | `POST` y `GET` delegan en `IFestivalService`, reutilizando la capa de servicios existente. `POST`: crea festival validando fechas, nombre y temporada (`Invierno`, `Primavera`, `Verano`, `Otoño`). `GET`: filtra por 7 parámetros con validaciones (`nombre`, `temporada`, `activo`, `estado`, `fechaDesde`, `fechaHasta`, `unidadVentaId`). | [#105](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/105), [#109](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/109), [#110](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/110), [#111](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/111), [#115](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/115), [#119](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/119) |
| `LiquidacionRestController` | `/api/v1/liquidaciones` | `POST /`, `GET /` | `POST` y `GET` delegan en `ILiquidacionService`, reutilizando el cálculo y la persistencia existentes. `POST`: registra liquidaciones por `festivalId` (y `unidadVentaId` opcional) usando `SueldoProperties`. `GET`: filtra historial por 8 parámetros con validaciones (`festivalId`, `unidadVentaId`, `email`, `rol`, `fechaDesde`, `fechaHasta`, `montoMinimo`, `montoMaximo`). | [#105](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/105), [#109](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/109), [#110](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/110), [#111](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/111), [#115](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/115), [#119](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/119) |
=======
| `FestivalRestController` | `/api/v1/festivales` | `POST /`, `GET /` | `POST` y `GET` delegan en `IFestivalService`, reutilizando la capa de servicios existente. `POST`: crea festival validando fechas y calculando temporada automáticamente. `GET`: filtra por 7 parámetros (`nombre`, `temporada`, `activo`, `estado`, `fechaDesde`, `fechaHasta`, `unidadVentaId`). | [#105](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/105), [#109](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/109), [#110](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/110) |
| `LiquidacionRestController` | `/api/v1/liquidaciones` | `POST /`, `GET /` | `POST` y `GET` delegan en `ILiquidacionService`, reutilizando el cálculo y la persistencia existentes. `POST`: registra liquidaciones usando `SueldoProperties`. `GET`: filtra historial por 8 parámetros (`festivalId`, `unidadVentaId`, `email`, `rol`, `fechaDesde`, `fechaHasta`, `montoMinimo`, `montoMaximo`). | [#105](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/105), [#109](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/109), [#110](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/110) |
| `PedidoRestController` | `/api/v1/pedidos` | `POST /`, `GET /` | `POST`: registra un nuevo pedido validando que la fecha sea la del día, el festival y la unidad de venta estén vigentes, y los platos pertenezcan a la unidad. `GET`: filtra historial de pedidos por múltiples parámetros como `festivalId`, `unidadVentaId`, `fechaDesde`, `fechaHasta`, etc. | [PR a `api-rest` (rama `API-Roberto`)](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pulls) |
>>>>>>> 7e74217c6ab5b26ccca096b839726740408754ab
>>>>>>> Api-rest

Detalle de cada endpoint con su responsable y el Pull Request a la rama `api-rest`:

| Controlador | Método | Endpoint | Responsable | Pull Request |
| --- | --- | --- | --- | --- |
| `PedidoRestController` | POST | `/api/v1/pedidos` | Leonel Alejandro Soloaga | [#104](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/104) |
| `PedidoRestController` | GET | `/api/v1/pedidos` | Leonel Alejandro Soloaga | [#104](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/104) |
| `PedidoRestController` | GET | `/api/v1/pedidos/historial` | Leonel Alejandro Soloaga | [#104](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/104), [#113](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/113) |
| `FestivalRestController` | POST | `/api/v1/festivales` | Roberto Andrés Ruiz Pereira | [#105](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/105), [#109](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/109), [#110](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/110), [#115](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/115), [#119](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/119) |
| `FestivalRestController` | GET | `/api/v1/festivales` | Roberto Andrés Ruiz Pereira | [#105](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/105), [#109](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/109), [#110](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/110), [#115](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/115), [#119](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/119) |
| `LiquidacionRestController` | POST | `/api/v1/liquidaciones` | Roberto Andrés Ruiz Pereira | [#105](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/105), [#109](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/109), [#110](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/110), [#115](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/115), [#119](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/119) |
| `LiquidacionRestController` | GET | `/api/v1/liquidaciones` | Roberto Andrés Ruiz Pereira | [#105](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/105), [#109](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/109), [#110](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/110), [#115](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/115), [#119](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/119) |
| `UnidadVentaRestController` | POST | `/api/v1/unidades-venta` | Ana Belén Vázquez | [#118](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/118) |
| `UnidadVentaRestController` | GET | `/api/v1/unidades-venta` | Ana Belén Vázquez | [#118](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/118) |
| `EmpleadoRestController` | POST | `/api/v1/empleados` | Federico Matías Salvatierra | [#114](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/114) |
| `EmpleadoRestController` | GET | `/api/v1/empleados` | Federico Matías Salvatierra | [#112](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/112), [#114](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/114) |
| `CanonRestController` | GET | `/api/v1/canon/unidad/{unidadId}` | Federico Matías Salvatierra | [#114](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/114) |

Ver todas las pull requests en el [repositorio de GitHub](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pulls?q=is%3Apr+state%3Aclosed).

## Configuración de Swagger, seguridad y manejo de errores

**Responsable:** Leonel Alejandro Soloaga ([@Le0oneL](https://github.com/Le0oneL)) – integración de Swagger, seguridad de la API y manejo de errores ([#104](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/104)).

| Archivo | Cambio |
| --- | --- |
| `pom.xml` | Dependencia `org.springdoc:springdoc-openapi-starter-webmvc-ui:3.0.3`. |
| `configuration/OpenApiConfig.java` | Bean `OpenAPI` con título, descripción y versión de la API ("Epicentro Gourmet - API REST", v1). |
| `application.yml` | `springdoc.packages-to-scan: com.example.hito2grupo3.controllers.api` y `springdoc.paths-to-match: /api/**`, para que Swagger documente solo la API REST y no los controladores MVC. |
| `configuration/SecurityConfiguration.java` | Cadena de seguridad propia para `/api/**` con CSRF deshabilitado; `/api/v1/**`, `/swagger-ui/**` y `/v3/api-docs/**` con acceso público. |
| `controllers/api/ApiExceptionHandler.java` | `@RestControllerAdvice` limitado al paquete `api` que devuelve los errores en JSON con un formato uniforme (`ApiErrorDTO`). |

### Manejo de errores de la API

Todos los endpoints devuelven los errores con esta estructura:

```json
{
  "timestamp": "20-11-2026 12:30",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "La fecha desde no puede ser posterior a la fecha hasta.",
  "detalles": null
}
```

| Excepción | HTTP |
| --- | --- |
| `MethodArgumentNotValidException` (Bean Validation) | 400 (con la lista de campos en `detalles`) |
| `MissingServletRequestParameterException` (falta un parámetro obligatorio) | 400 |
| `IllegalArgumentException`, `HttpMessageNotReadableException`, `MethodArgumentTypeMismatchException` | 400 |
| `NoSuchElementException` | 404 |
| `ResponseStatusException` | El status de la excepción |

## Controladores y endpoints por integrante

### Controladores y Endpoints desarrollados por Roberto Andrés Ruiz Pereira ([@rpruiz33](https://github.com/rpruiz33))

| Controlador | Ruta Base | Endpoints | Filtros / Descripción | Pull Request |
| --- | --- | --- | --- | --- |
| `FestivalRestController` | `/api/v1/festivales` | `POST /`, `GET /` | `POST` y `GET` delegan en `IFestivalService`, reutilizando la capa de servicios existente. `POST`: crea festival validando fechas y calculando temporada automáticamente. `GET`: filtra por 7 parámetros (`nombre`, `temporada`, `activo`, `estado`, `fechaDesde`, `fechaHasta`, `unidadVentaId`). | [#105](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/105), [#109](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/109), [#110](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/110), [#115](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/115), [#119](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/119) |
| `LiquidacionRestController` | `/api/v1/liquidaciones` | `POST /`, `GET /` | `POST` y `GET` delegan en `ILiquidacionService`, reutilizando el cálculo y la persistencia existentes. `POST`: registra liquidaciones usando `SueldoProperties`. `GET`: filtra historial por 8 parámetros (`festivalId`, `unidadVentaId`, `email`, `rol`, `fechaDesde`, `fechaHasta`, `montoMinimo`, `montoMaximo`). | [#105](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/105), [#109](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/109), [#110](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/110), [#115](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/115), [#119](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/119) |
| `PedidoRestController` | `/api/v1/pedidos` | `POST /`, `GET /` | `POST`: registra un nuevo pedido validando que la fecha sea la del día, el festival y la unidad de venta estén vigentes, y los platos pertenezcan a la unidad. `GET`: filtra historial de pedidos por múltiples parámetros como `festivalId`, `unidadVentaId`, `fechaDesde`, `fechaHasta`, etc. | [PR a `api-rest` (rama `API-Roberto`)](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pulls) |

### Personalización de Swagger UI (Identidad Visual UNLa)

- **Hoja de estilos institucional** (`static/css/swagger-unla.css`) con paleta bordó UNLa (`#59081b` / `#820d28`), isotipo UNLa y encabezado **`Lic. Sistemas - OO2 Grupo 3`**.
- **`OpenApiConfig`:**
  - Inyección del CSS institucional mediante `SwaggerIndexTransformer`.
  - `festivalNombreSelectCustomizer`: convierte el parámetro `nombre` de `GET /api/v1/festivales` en un selector desplegable (`enum`) dinámico con los festivales cargados en base de datos.
  - `descripcionesAmigablesFestivalCustomizer`: reemplaza expresiones regulares internas por descripciones legibles en `FestivalDTO`, expone mínimos positivos (`>= 1`) en `FestivalDTO` y `LiquidacionRequestDTO`, y documenta el formato `dd-MM-yyyy` en los filtros `fechaDesde` / `fechaHasta`.
- **Esquemas y ejemplos OpenAPI 3:** anotaciones `@Schema` alineadas con las respuestas reales en `FestivalDTO`, `LiquidacionRequestDTO`, `ILiquidacionService.ResultadoLiquidacion` y `LiquidacionDTO`, con ejemplos JSON para respuestas `200`, `201`, `400` y `404`.

### FestivalRestController – `/api/v1/festivales`

**Responsable:** Roberto Andrés Ruiz Pereira

Controlador REST de festivales gastronómicos (tag **Festivales** en Swagger). Reutiliza `IFestivalService` para delegar la creación y la búsqueda filtrada sin duplicar la lógica de negocio.

#### POST `/api/v1/festivales` – Crear un nuevo festival gastronómico

**Body (`FestivalDTO`)**

```json
{
  "nombre": "Epicentro Gourmet Primavera 2026",
  "temporada": "Primavera",
  "fechaInicio": "2026-11-01",
  "fechaFin": "2026-11-15",
  "unidadesVentaIds": [1, 2]
}
```

| Campo | Tipo | Obligatorio | Descripción |
| --- | --- | --- | --- |
| `nombre` | String | Sí | Nombre del festival (entre 3 y 100 caracteres, sin caracteres especiales inválidos) |
| `temporada` | String | Sí | `Invierno`, `Primavera`, `Verano` u `Otoño` |
| `fechaInicio` | `YYYY-MM-DD` | Sí | Fecha de inicio del festival (ISO-8601) |
| `fechaFin` | `YYYY-MM-DD` | Sí | Fecha de finalización del festival (ISO-8601) |
| `unidadesVentaIds` | `Set<Long>` | No | IDs de las unidades de venta participantes a asociar |

**Validaciones**
- `nombre`, `temporada`, `fechaInicio` y `fechaFin` son obligatorios según las validaciones del DTO (`FestivalDTO`).
- El nombre debe tener entre 3 y 100 caracteres y respetar el patrón `^[a-zA-ZáéíóúÁÉÍÓÚñÑ0-9\s,.'()\-]+$`.
- La temporada debe ser `Invierno`, `Primavera`, `Verano` u `Otoño`.
- La fecha de fin (`YYYY-MM-DD`) debe ser al menos un día posterior a la fecha de inicio.
- Si se envían `unidadesVentaIds`, se vinculan al festival las unidades de venta existentes correspondientes.

**Respuestas**

| Código | Descripción |
| --- | --- |
| 201 Created | Festival creado. Header `Location: /api/v1/festivales/{id}` y body `FestivalDTO` (`id`, `nombre`, `temporada`, `fechaInicio`, `fechaFin`, `unidadesVentaIds`, `cantidadUnidades`, `activo`, `estado`, `diasDuracion`). |
| 400 Bad Request | Datos inválidos, temporada incorrecta o rango de fechas incorrecto (`ApiErrorDTO`). |

#### GET `/api/v1/festivales` – Listar y filtrar festivales

Permite buscar festivales combinando hasta 7 parámetros opcionales; si no se envía ninguno, devuelve todos los registrados. En Swagger UI, el parámetro `nombre` se muestra como un selector desplegable (`enum`) cargado dinámicamente con los festivales disponibles en la base de datos.

**Query params**

| Parámetro | Tipo | Obligatorio | Descripción |
| --- | --- | --- | --- |
| `nombre` | String | No | Nombre del festival (selector desplegable en Swagger UI; búsqueda parcial en el servicio) |
| `temporada` | String | No | `Invierno`, `Primavera`, `Verano` u `Otoño` |
| `activo` | Boolean | No | Estado lógico en el sistema (`true` = activo, `false` = dado de baja) |
| `estado` | String | No | Estado operativo calculado (`En curso`, `Próximo`, `Finalizado`, `Dado de baja`) |
| `fechaDesde` | `dd-MM-yyyy` | No | Fecha mínima de vigencia |
| `fechaHasta` | `dd-MM-yyyy` | No | Fecha máxima de vigencia |
| `unidadVentaId` | Long | No | Id de una unidad de venta habilitada en el festival |

Ejemplo:

```text
GET /api/v1/festivales?temporada=Primavera&activo=true&fechaDesde=01-01-2026&fechaHasta=31-12-2026&unidadVentaId=1
```

**Respuestas**

| Código | Descripción |
| --- | --- |
| 200 OK | Lista de `FestivalDTO` que coinciden con los filtros (puede estar vacía). |
| 400 Bad Request | Filtros inválidos: fechas invertidas (`fechaDesde` posterior a `fechaHasta`) o formato erróneo (`ApiErrorDTO`). |

### LiquidacionRestController – `/api/v1/liquidaciones`

**Responsable:** Roberto Andrés Ruiz Pereira

Controlador REST de liquidaciones de haberes (tag **Liquidaciones** en Swagger). Utiliza `ILiquidacionService` para calcular, registrar y consultar liquidaciones persistidas, junto con las reglas de negocio ya existentes.

#### POST `/api/v1/liquidaciones` – Calcular y registrar liquidaciones de haberes

Calcula y persiste las liquidaciones del personal para un festival. Permite filtrar por unidad de venta o código comercial.

**Body (`LiquidacionRequestDTO`)**

```json
{
  "festivalId": 1,
  "unidadVentaId": 1
}
```

| Parámetro | Tipo | Obligatorio | Descripción |
| --- | --- | --- | --- |
| `festivalId` | Long | Sí | Id del festival sobre el cual se calculan las liquidaciones |
| `unidadVentaId` | Long | No | Id de la unidad de venta (opcional si se liquida todo el festival) |
| `codigoUnidad` | String | No | Código comercial de la unidad de venta (opcional) |

**Validaciones**
- `festivalId` es obligatorio y debe ser positivo (`> 0`).
- Si se informa `unidadVentaId`, debe ser positivo (`> 0`).
- Si se informa `codigoUnidad`, no puede superar los 50 caracteres.
- El festival y, en caso de indicarse, la unidad de venta deben existir en base de datos.
- Aplica el sueldo base mínimo configurado en `SueldoProperties`, proporcionalidad quincenal, adicional por antigüedad y plus por categoría cuando corresponda.

**Respuestas**

| Código | Descripción |
| --- | --- |
| 201 Created | Liquidaciones calculadas y registradas. Devuelve `ResultadoLiquidacion` (`unidad`, `diasFestival`, `liquidaciones` con detalle de cada `LiquidacionDTO`, y `totalGeneral`). |
| 400 Bad Request | Parámetros inválidos o regla de negocio incumplida (`ApiErrorDTO`). |
| 404 Not Found | El festival o la unidad indicados no existen (`ApiErrorDTO`). |

#### GET `/api/v1/liquidaciones` – Consultar historial de liquidaciones filtrado

Devuelve las liquidaciones persistidas combinando hasta 8 parámetros opcionales; si no se envía ninguno, devuelve todas.

**Query params**

| Parámetro | Tipo | Obligatorio | Descripción |
| --- | --- | --- | --- |
| `festivalId` | Long | No | Id del festival |
| `unidadVentaId` | Long | No | Id de la unidad de venta |
| `email` | String | No | Búsqueda parcial por email del empleado |
| `rol` | String | No | Rol operativo (`Cocinero`, `Cajero`, `Responsable`, `Empleado`) |
| `fechaDesde` | `dd-MM-yyyy` | No | Fecha mínima del período liquidado |
| `fechaHasta` | `dd-MM-yyyy` | No | Fecha máxima del período liquidado |
| `montoMinimo` | BigDecimal | No | Monto neto mínimo liquidado |
| `montoMaximo` | BigDecimal | No | Monto neto máximo liquidado |

Ejemplo:

```text
GET /api/v1/liquidaciones?festivalId=1&unidadVentaId=1&rol=Cajero&fechaDesde=01-01-2026&fechaHasta=31-12-2026&montoMinimo=50000&montoMaximo=500000
```

**Respuestas**

| Código | Descripción |
| --- | --- |
| 200 OK | Lista de `LiquidacionDTO` que coinciden con los filtros (puede estar vacía). |
| 400 Bad Request | Filtros inválidos: fechas invertidas, `montoMinimo` mayor a `montoMaximo` o formato erróneo (`ApiErrorDTO`). |
| 404 Not Found | El festival o la unidad de venta indicados no existen (`ApiErrorDTO`). |

### Controlador y Endpoints desarrollados por Leonel Alejandro Soloaga ([@Le0oneL](https://github.com/Le0oneL))

| Controlador | Ruta Base | Endpoints | Filtros / Descripción | Pull Request |
| --- | --- | --- | --- | --- |
| `PedidoRestController` | `/api/v1/pedidos` | `POST /`, `GET /`, `GET /historial` | Reutiliza `IPedidoService`, con las mismas reglas de negocio que la aplicación web. `POST`: registra un pedido validando fecha del día, festival vigente, unidad habilitada, platos activos de la unidad y empleado RESPONSABLE/CAJERO asignado. `GET /`: historial filtrado por 6 parámetros (`festivalId`, `unidadVentaId`, `platoId`, `fechaDesde`, `fechaHasta`, `estado`). `GET /historial`: historial del empleado (`staffId`) con 7 filtros opcionales y datos de anulación en los pedidos anulados. | [#104](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/104), [#113](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/113) |

### PedidoRestController – `/api/v1/pedidos`

**Responsable:** Leonel Alejandro Soloaga

Controlador REST de pedidos (tag **Pedidos** en Swagger). Reutiliza `IPedidoService`, así que aplica las mismas reglas de negocio que el alta y el historial de pedidos de la aplicación web.

#### POST `/api/v1/pedidos` – Registrar un pedido

**Query param**

| Parámetro | Tipo | Obligatorio | Descripción |
| --- | --- | --- | --- |
| `staffId` | Long | Sí | Id del empleado (Staff) que registra el pedido |

**Body (`PedidoAltaDTO`)**

```json
{
  "fecha": "21-11-2026",
  "festivalId": 1,
  "unidadVentaId": 1,
  "items": [
    { "platoId": 1, "cantidad": 2 },
    { "platoId": 2, "cantidad": 1 }
  ]
}
```

**Validaciones**
- `fecha`, `festivalId` y `unidadVentaId` son obligatorios; `items` debe tener al menos un plato y cada `cantidad` debe ser ≥ 1.
- La fecha (formato `dd-MM-yyyy`) debe ser la del día.
- El festival debe estar vigente y la unidad de venta habilitada en ese festival.
- Los platos tienen que estar activos y pertenecer a la unidad.
- El empleado tiene que ser **RESPONSABLE** o **CAJERO**, estar asignado a la unidad y estar activo.
- El precio unitario se toma del plato al momento de la venta.

**Respuestas**

| Código | Descripción |
| --- | --- |
| 201 Created | Pedido registrado. Header `Location: /api/v1/pedidos/{id}` y body `PedidoResponseDTO` (id, fecha, estado, festival, unidad, empleado, ítems con subtotal y total). |
| 400 Bad Request | Datos inválidos o regla de negocio incumplida (`ApiErrorDTO`). |

#### GET `/api/v1/pedidos` – Historial de pedidos filtrado

Devuelve los pedidos ordenados del más reciente al más antiguo. Los filtros se pueden combinar y, si no se envía ninguno, se devuelven todos.

| Parámetro | Tipo | Descripción |
| --- | --- | --- |
| `festivalId` | Long | Id del festival |
| `unidadVentaId` | Long | Id de la unidad de venta |
| `platoId` | Long | Trae los pedidos que incluyen ese plato |
| `fechaDesde` | `dd-MM-yyyy` | Fecha de transacción desde |
| `fechaHasta` | `dd-MM-yyyy` | Fecha de transacción hasta |
| `estado` | `A` / `R` | A = activo, R = anulado |

Ejemplo:

```text
GET /api/v1/pedidos?festivalId=1&unidadVentaId=1&platoId=1&fechaDesde=01-11-2026&fechaHasta=30-11-2026&estado=A
```

| Código | Descripción |
| --- | --- |
| 200 OK | Lista de `PedidoResponseDTO` (puede estar vacía). |
| 400 Bad Request | Filtros inválidos: fechas invertidas, estado incorrecto o formato erróneo. |
| 404 Not Found | El festival, la unidad o el plato indicados no existen. |

#### GET `/api/v1/pedidos/historial` – Historial de pedidos del empleado

Funciona igual que la página **Historial de pedidos** de la aplicación web, pero con los filtros resueltos en el servidor.

**Reglas**
- `staffId` es obligatorio: el empleado debe existir, estar activo (empleado y usuario) y tener rol **RESPONSABLE** o **CAJERO**.
- El empleado debe estar asociado al menos a una unidad de venta y solo ve los pedidos de **sus** unidades.
- El **RESPONSABLE** ve los pedidos de todos los festivales; el **CAJERO**, solo los de festivales vigentes.
- Si se filtra por `unidadVentaId`, la unidad tiene que ser una de las del empleado.
- Si se filtra por `pedidoId`, el pedido tiene que existir (si no, 404 "No existe el pedido N.º X") y pertenecer a una unidad del empleado (si no, 403 "pertenece a otra unidad de venta"). Si el pedido es de su unidad pero el empleado es cajero y el festival ya no está vigente, devuelve 403 "pertenece a un festival que no está vigente".
- Los pedidos anulados (estado `R`) incluyen además los datos de la anulación: `motivoAnulacion`, `fechaAnulacion` y `anuladoPor`. En los pedidos activos esos campos no se envían ([#113](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/113)).

**Query params**

| Parámetro | Tipo | Obligatorio | Descripción |
| --- | --- | --- | --- |
| `staffId` | Long | Sí | Id del empleado que consulta |
| `pedidoId` | Long | No | N.º de pedido |
| `unidadVentaId` | Long | No | Id de la unidad de venta (una de las del empleado) |
| `festivalId` | Long | No | Id del festival |
| `empleadoId` | Long | No | Id del empleado que registró el pedido (operador) |
| `estado` | `A` / `R` | No | A = activo, R = anulado |
| `fechaDesde` | `dd-MM-yyyy` | No | Fecha de registro desde |
| `fechaHasta` | `dd-MM-yyyy` | No | Fecha de registro hasta |

Ejemplo:

```text
GET /api/v1/pedidos/historial?staffId=2&unidadVentaId=1&festivalId=1&estado=A&fechaDesde=01-11-2026&fechaHasta=30-11-2026
```

| Código | Descripción |
| --- | --- |
| 200 OK | Lista de `PedidoResponseDTO` del empleado, del más reciente al más antiguo (puede estar vacía). |
| 400 Bad Request | Falta `staffId` o hay filtros inválidos (fechas invertidas, estado incorrecto, formato). |
| 403 Forbidden | Empleado inactivo, sin rol RESPONSABLE/CAJERO, sin unidad asociada, sin acceso a la unidad filtrada o pedido de otra unidad / de un festival no vigente. |
| 404 Not Found | No existe el empleado, el pedido, la unidad, el festival o el empleado filtrado. |

### Controlador y Endpoints desarrollados por Ana Belén Vázquez ([@anavazquez141](https://github.com/anavazquez141))

| Controlador | Ruta Base | Endpoints | Filtros / Descripción | Pull Request |
| --- | --- | --- | --- | --- |
| `UnidadVentaRestController` | `/api/v1/unidades-venta` | `POST /`, `GET /` | Delega en `IUnidadVentaApiService`, que reutiliza `IRegistroUnidadVentaService` (mismo registro que la aplicación web). `POST`: registra Food Trucks y Puestos Desarmables, reutilizando un responsable existente o registrando uno nuevo. `GET`: consulta unidades de venta con 3 filtros opcionales (`nombreComercial`, `tipoUnidad`, `activo`). | [#118](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/118) |

### UnidadVentaRestController – `/api/v1/unidades-venta`

**Responsable:** Ana Belén Vázquez

Controlador REST de unidades de venta (tag **Unidades de Venta** en Swagger).

#### POST `/api/v1/unidades-venta` – Registrar una unidad de venta y su responsable

**Body (`UnidadVentaAltaDTO`)** – ejemplo de Food Truck:

```json
{
  "nombreComercial": "Sabores del Sur",
  "superficieM2": 25.50,
  "tipoUnidad": "FOOD_TRUCK",
  "patente": "AB123CD",
  "requiereElectricidad": true,
  "nombre": "Juan",
  "apellido": "Pérez",
  "dni": "35123456",
  "fechaNacimiento": "21-05-2000",
  "fechaIngreso": "01-03-2025",
  "email": "juan@gmail.com",
  "password": "Clave1234"
}
```

Para un Puesto Desarmable se envía `"tipoUnidad": "PUESTO_DESARMABLE"` junto con `cantidadCarpas` y `tiempoMontajeMin` en lugar de `patente` y `requiereElectricidad`.

**Validaciones**
- `nombreComercial` obligatorio (entre 2 y 50 caracteres).
- `superficieM2` obligatoria y mayor que cero (hasta 6 enteros y 2 decimales).
- `tipoUnidad` obligatorio: `FOOD_TRUCK` o `PUESTO_DESARMABLE`.
- Food Truck: `patente` obligatoria. Puesto Desarmable: `cantidadCarpas` y `tiempoMontajeMin` obligatorios.
- Responsable: `nombre` y `apellido` (entre 2 y 50 caracteres), `dni` de 7 u 8 dígitos, `email` con formato válido y fechas `fechaNacimiento` / `fechaIngreso` en formato `dd-MM-yyyy`.
- Si el DNI y el email ya existen y pertenecen al **mismo** responsable, se reutiliza su cuenta (no se crea otro usuario ni se modifica su contraseña). Si solo coincide uno de los dos, se rechaza el alta.
- Para un responsable nuevo, `password` es obligatoria (mínimo 8 caracteres).

**Respuestas**

| Código | Descripción |
| --- | --- |
| 201 Created | Unidad registrada. Body `UnidadVentaResponseDTO` (`id`, `codigo`, `nombreComercial`, `superficieM2`, `tipoUnidad`, datos propios del tipo, `responsableNombre`, `activo`). |
| 400 Bad Request | Datos inválidos o regla de negocio incumplida (`ApiErrorDTO`). |

#### GET `/api/v1/unidades-venta` – Buscar unidades de venta por filtros

Los filtros son opcionales y se pueden combinar; si no se envía ninguno, se devuelven todas las unidades.

| Parámetro | Tipo | Descripción |
| --- | --- | --- |
| `nombreComercial` | String | Búsqueda parcial por nombre comercial |
| `tipoUnidad` | String | `FOOD_TRUCK` o `PUESTO_DESARMABLE` |
| `activo` | Boolean | `true` = activa, `false` = dada de baja |
| Parámetro | Tipo | Obligatorio | Validación / Descripción |
| --- | --- | --- | --- |
| `nombre` | String | No | Búsqueda parcial por nombre (máx. 100 caracteres; selector desplegable en Swagger UI) |
=======
| Parámetro | Tipo | Obligatorio | Descripción |
| --- | --- | --- | --- |
| `nombre` | String | No | Nombre del festival (selector desplegable en Swagger UI; búsqueda parcial en el servicio) |
>>>>>>> 7e74217c6ab5b26ccca096b839726740408754ab
| `temporada` | String | No | `Invierno`, `Primavera`, `Verano` u `Otoño` |
| `activo` | Boolean | No | Estado lógico en el sistema (`true` = activo, `false` = dado de baja) |
| `estado` | String | No | Estado operativo calculado (`En curso`, `Próximo`, `Finalizado`, `Dado de baja`) |
| `fechaDesde` | `dd-MM-yyyy` | No | Fecha mínima de vigencia |
| `fechaHasta` | `dd-MM-yyyy` | No | Fecha máxima de vigencia |
| `unidadVentaId` | Long | No | Id entero positivo (`> 0`) de una unidad de venta habilitada en el festival |
=======
| `unidadVentaId` | Long | No | Id de una unidad de venta habilitada en el festival |
>>>>>>> 7e74217c6ab5b26ccca096b839726740408754ab
>>>>>>> Api-rest

Ejemplo:

```text
GET /api/v1/unidades-venta?nombreComercial=sabores&tipoUnidad=FOOD_TRUCK&activo=true
```

| Código | Descripción |
| --- | --- |
| 200 OK | Lista de `UnidadVentaResponseDTO` (puede estar vacía). |
| 400 Bad Request | `tipoUnidad` distinto de `FOOD_TRUCK` / `PUESTO_DESARMABLE` o formato erróneo (`ApiErrorDTO`). |

#### Pruebas realizadas en Swagger UI

- `POST /api/v1/unidades-venta`: alta exitosa de un Food Truck (HTTP 201 Created).
- `POST /api/v1/unidades-venta`: alta exitosa de un Puesto Desarmable (HTTP 201 Created).
- `GET /api/v1/unidades-venta`: consulta de todas las unidades.
- `GET /api/v1/unidades-venta?tipoUnidad=FOOD_TRUCK`: consulta filtrada por tipo Food Truck.
- `GET /api/v1/unidades-venta?tipoUnidad=PUESTO_DESARMABLE`: consulta filtrada por tipo Puesto Desarmable.
- Búsqueda por nombre comercial parcial.
- Búsqueda por estado activo/inactivo.
- Combinación de los tres filtros en una misma consulta.
- Verificación de que las unidades registradas aparecen correctamente en las consultas GET.

### Controladores y Endpoints desarrollados por Federico Matías Salvatierra ([@Fsalvatierra](https://github.com/Fsalvatierra))

| Controlador | Ruta Base | Endpoints | Filtros / Descripción | Pull Request |
| --- | --- | --- | --- | --- |
| `EmpleadoRestController` | `/api/v1/empleados` | `POST /`, `GET /` | `POST`: da de alta un empleado (cajero, cocinero o general), crea su usuario y lo asocia a una unidad de venta, reutilizando `IEmpleadoService` a través de `IEmpleadoApiService`. `GET`: busca empleados por 7 parámetros opcionales (`unidadId`, `nombre`, `apellido`, `dni`, `estado`, `rol`, `email`). | [#112](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/112), [#114](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/114) |
| `CanonRestController` | `/api/v1/canon` | `GET /unidad/{unidadId}` | Calcula el canon de una unidad de venta según su tipo, superficie y características, delegando en `ICanonService`. | [#114](https://github.com/rpruiz33/TPGrupalOO2Hito2Grupo3/pull/114) |

### EmpleadoRestController – `/api/v1/empleados`
Calcula y persiste las liquidaciones del personal para un festival, permitiendo acotar el cálculo a una unidad de venta específica.
>>>>>>> Api-rest

**Responsable:** Federico Matías Salvatierra

Controlador REST de empleados (tag **Empleados** en Swagger).
  "unidadVentaId": 1
}
```
>>>>>>> Api-rest

#### POST `/api/v1/empleados` – Dar de alta un empleado

Los datos se envían como campos individuales (`@ModelAttribute` sobre `EmpleadoDTO`), por lo que en Swagger UI cada campo aparece como un parámetro propio.

| Campo | Tipo | Obligatorio | Descripción |
| --- | --- | --- | --- |
| `unidadVentaId` | Long | Sí | Id de la unidad de venta a la que se asocia el empleado |
| `nombre` | String | Sí | Entre 2 y 50 caracteres, solo letras y espacios |
| `apellido` | String | Sí | Entre 2 y 50 caracteres, solo letras y espacios |
| `dni` | String | Sí | 7 u 8 dígitos, sin puntos ni espacios |
| `email` | String | Sí | Correo electrónico válido (se usa para crear el usuario) |
| `fechaNacimiento` | `YYYY-MM-DD` | Sí | Fecha de nacimiento |
| `fechaIngreso` | `YYYY-MM-DD` | Sí | Fecha de ingreso |
| `sueldo` | BigDecimal | Sí | Mayor a cero, hasta 2 decimales |
| `tipo` | String | No | `CAJERO`, `COCINERO` o `GENERAL` (por defecto, `GENERAL` → rol `EMPLEADO`) |
| `turno` | String | No | Cajero: `MAÑANA`, `TARDE` o `NOCHE` |
| `numeroCaja` | Integer | No | Cajero: número de caja (≥ 1) |
| `categoriaCocinaId` | Long | Para cocineros | Id de la categoría de cocina |
| `especialidad`, `libretaSanitaria`, `bonoPeligrosidad`, `plusOadicional` | — | No | Datos adicionales según el tipo de empleado |

**Validaciones**
- La unidad de venta es obligatoria y debe existir.
- El empleado debe tener entre 18 y 100 años, y la fecha de ingreso no puede ser anterior a la de nacimiento.
- El DNI y el email no pueden estar registrados previamente.
- Los cocineros deben tener una categoría de cocina existente.
- Se crea el usuario con el rol correspondiente (`CAJERO`, `COCINERO` o `EMPLEADO`) y el empleado queda asociado a la unidad de venta indicada.
| `festivalId` | Long | Sí | Id entero positivo (`> 0`) del festival sobre el cual se calculan las liquidaciones |
| `unidadVentaId` | Long | No | Id entero positivo (`> 0`) de la unidad de venta; si se omite, se liquidan todas las unidades del festival |

**Validaciones**
- `festivalId` es obligatorio (`@NotNull`) y debe ser positivo (`@Positive`).
- Si se informa `unidadVentaId`, debe ser positivo (`@Positive`).
- El festival y, en caso de indicarse, la unidad de venta deben existir en base de datos.
- Aplica el sueldo base mínimo configurado en `SueldoProperties`, proporcionalidad quincenal, adicional por antigüedad y plus por categoría cuando corresponda.
>>>>>>> Api-rest

**Respuestas**

| Código | Descripción |
| --- | --- |
| 201 Created | Empleado registrado. Body `EmpleadoDTO` con los datos del empleado creado. |
| 400 Bad Request | Datos inválidos, DNI/email duplicados, unidad inexistente o regla de negocio incumplida (`ApiErrorDTO`). |

#### GET `/api/v1/empleados` – Buscar empleados por filtros

Los filtros son opcionales y se pueden combinar. Sin `unidadId` busca en todos los empleados.

| Parámetro | Tipo | Descripción |
| --- | --- | --- |
| `unidadId` | Long | Id de la unidad de venta |
| `nombre` | String | Búsqueda parcial por nombre |
| `apellido` | String | Búsqueda parcial por apellido |
| `dni` | String | Búsqueda parcial por DNI |
| `estado` | String | `ACTIVOS`, `INACTIVOS` o `TODOS` (por defecto `TODOS`) |
| `rol` | String | Rol del usuario (`CAJERO`, `COCINERO`, `EMPLEADO`, `RESPONSABLE`) |
| `email` | String | Búsqueda parcial por email |
| Parámetro | Tipo | Obligatorio | Validación / Descripción |
| --- | --- | --- | --- |
| `festivalId` | Long | No | Id entero positivo (`> 0`) del festival |
| `unidadVentaId` | Long | No | Id entero positivo (`> 0`) de la unidad de venta |
| `email` | String | No | Búsqueda parcial por email del empleado (máx. 254 caracteres) |
| `rol` | String | No | Rol operativo (`Cocinero`, `Cajero`, `Responsable`, `Empleado`) |
| `fechaDesde` | `dd-MM-yyyy` | No | Fecha mínima del período liquidado |
| `fechaHasta` | `dd-MM-yyyy` | No | Fecha máxima del período liquidado |
| `montoMinimo` | BigDecimal | No | Monto neto mínimo liquidado (`>= 0.00`) |
| `montoMaximo` | BigDecimal | No | Monto neto máximo liquidado (`>= 0.00`) |
>>>>>>> Api-rest

Ejemplo:

```text
GET /api/v1/empleados?unidadId=1&apellido=perez&estado=ACTIVOS&rol=CAJERO
```

| Código | Descripción |
| --- | --- |
| 200 OK | Lista de `EmpleadoDTO` ordenada por apellido y nombre (puede estar vacía). |

### CanonRestController – `/api/v1/canon`

**Responsable:** Federico Matías Salvatierra

#### GET `/api/v1/canon/unidad/{unidadId}` – Calcular el canon de una unidad de venta

Calcula el canon según el tipo de unidad: para Food Truck, superficie × costo por m² más el plus eléctrico si corresponde; para Puesto Desarmable, superficie × costo por m² menos el descuento por tiempo de montaje (con piso en $0). Los valores se toman de `CanonProperties` (`application.yml`).

| Parámetro | Tipo | Obligatorio | Descripción |
| --- | --- | --- | --- |
| `unidadId` | Long (path) | Sí | Id de la unidad de venta |

| Código | Descripción |
| --- | --- |
| 200 OK | Monto del canon (`BigDecimal`). |

## Requisitos previos

Antes de ejecutar la aplicación, se debe contar con:

- JDK 17.
- MySQL instalado y en funcionamiento.
- Maven, o utilizar el Maven Wrapper incluido (`mvnw`).
- Acceso al repositorio del proyecto.

## Configuración

La aplicación obtiene la configuración sensible desde variables de entorno o desde un archivo `.env` ubicado en la carpeta `codificacion-grup03/`. En el proyecto se incluye una plantilla de ejemplo lista para usar denominada `.envexample` (o `.env.example`). No se deben subir credenciales reales al repositorio.

Para configurarlo rápidamente:

```bash
cd codificacion-grup03
cp .envexample .env
```

Y completar el archivo `codificacion-grup03/.env` con los valores de tu entorno:

```properties
# Base de datos MySQL
DB_URL=jdbc:mysql://localhost:3306/ghsicilianotfi?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
DB_USERNAME=root
DB_PASSWORD=tu_clave_aqui

# Correo electrónico para notificaciones asíncronas (Gmail SMTP)
MAIL_USERNAME=tu_correo@gmail.com
MAIL_PASSWORD=tu_clave_de_aplicacion_16_caracteres
```

La base de datos `ghsicilianotfi` (o la que se configure en `DB_URL`) debe existir previamente en MySQL. Al iniciar la aplicación, Hibernate actualiza el esquema automáticamente y Spring Boot ejecuta la inicialización de roles y datos de `src/main/resources/CargaDatos.sql` a través de `DataCarga.java`.

## Usuarios y credenciales de prueba

Para facilitar la evaluación y prueba de todos los roles del sistema, la carga inicial (`CargaDatos.sql` y `DataCarga.java`) provee usuarios preconfigurados protegidos con BCrypt. La contraseña inicial común para todas las cuentas de prueba es:

**Contraseña por defecto:** `Epicentro2026`

| Email | Contraseña | Rol asignado | Descripción / Alcance |
| --- | --- | --- | --- |
| `admin@epicentro.com` | `Epicentro2026` | **ADMIN** | Administrador general (festivales, usuarios, reportes globales, categorías, etc.) |
| `rpruiz33@gmail.com` | `Epicentro2026` | **ADMIN** | Administrador de contingencia / evaluación |
| `responsable@epicentro.com` | `Epicentro2026` | **RESPONSABLE** | Responsable de unidad de venta (gestión de platos, empleados, ventas y reportes propios) |
| `cajero@epicentro.com` | `Epicentro2026` | **CAJERO** | Cajero operativo (alta de pedidos y operaciones de caja) |
| `cocinero@epicentro.com` | `Epicentro2026` | **COCINERO** | Cocinero (personal de cocina con categoría asignada) |
| `empleado@epicentro.com` | `Epicentro2026` | **EMPLEADO** | Empleado general (consulta de dashboard y datos personales) |

## Ejecución

Desde la carpeta del proyecto Java:

```bash
cd codificacion-grup03
./mvnw spring-boot:run
```

En Windows se puede utilizar:

```bat
mvnw.cmd spring-boot:run
```

También es posible construir el proyecto y ejecutar el archivo generado:

```bash
./mvnw clean package
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

Una vez iniciada la aplicación, ingresar desde el navegador a:

```text
http://localhost:8080
```

Para probar la API REST (Hito 3) desde Swagger UI:

```text
http://localhost:8080/swagger-ui.html
```

La especificación OpenAPI en JSON está disponible en `http://localhost:8080/v3/api-docs`.
| 400 Bad Request | Filtros inválidos: fechas invertidas, `montoMinimo` mayor a `montoMaximo`, parámetros fuera de rango o formato erróneo (`ApiErrorDTO`). |
| 404 Not Found | El festival o la unidad de venta indicados no existen (`ApiErrorDTO`). |

### Pruebas automatizadas de API REST y Swagger (Roberto Andrés Ruiz Pereira)

Además de las pruebas de negocio del Hito 2, el módulo REST incorpora **14 tests automatizados** (`FestivalRestControllerTest` (3), `LiquidacionRestControllerTest` (2) y `OpenApiConfigTest` (9)):

- **`FestivalRestControllerTest` (3 tests)** (`src/test/java/com/example/hito2grupo3/controllers/api/FestivalRestControllerTest.java`):
  - `crearFestival_retorna201YLocation`: verifica `POST /api/v1/festivales` con header `Location` y `FestivalDTO` creado.
  - `crearFestival_fechasInvertidas_retorna400`: valida respuesta `400` con `ApiErrorDTO` ante rango de fechas inválido.
  - `listarFestivales_conMultiplesFiltros_retorna200`: verifica el filtrado combinado en `GET /api/v1/festivales`.
- **`LiquidacionRestControllerTest` (2 tests)** (`src/test/java/com/example/hito2grupo3/controllers/api/LiquidacionRestControllerTest.java`):
  - `registrarLiquidacion_retorna201`: verifica `POST /api/v1/liquidaciones` devolviendo `ResultadoLiquidacion` con estado `201`.
  - `buscarHistorial_conMultiplesFiltros_retorna200`: verifica `GET /api/v1/liquidaciones` con múltiples filtros y estado `200`.
- **`OpenApiConfigTest` (9 tests)** (`src/test/java/com/example/hito2grupo3/configuration/OpenApiConfigTest.java`):
  - Verifica el bean `OpenAPI`, el selector dinámico `enum` de nombres en `GET /api/v1/festivales`, la legibilidad de validaciones en `FestivalDTO` y `LiquidacionRequestDTO`, el formato `dd-MM-yyyy` en filtros de fecha y los ejemplos `201` alineados con las respuestas reales.

>>>>>>> 7e74217c6ab5b26ccca096b839726740408754ab
## Estructura principal

- `src/main/java/com/example/hito2grupo3/controllers/api`: controladores REST del Hito 3 y manejador de errores de la API (`ApiExceptionHandler`).
- `src/main/java/com/example/hito2grupo3/dto/api`: DTOs de entrada y salida de la API.
- `src/main/java/com/example/hito2grupo3/services/api`: servicios de apoyo para la API (empleados y unidades de venta).
- `src/main/java/com/example/hito2grupo3/configuration`: `OpenApiConfig` (Swagger) y `SecurityConfiguration`.
- `src/main/resources/static/css/swagger-unla.css`: estilos institucionales de Swagger UI.
- `src/main/resources/application.yml`: configuración de base de datos, correo, JPA y springdoc.
- `src/main/resources/CargaDatos.sql`: datos iniciales de la aplicación.
