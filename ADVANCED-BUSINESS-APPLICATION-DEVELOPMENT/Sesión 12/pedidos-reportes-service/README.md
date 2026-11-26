# pedidos-reportes-service

Servicio REST de solo lectura de la Sesión 12. Lee `pedidosdb` con Spring JDBC y lo consume `sistema-pedidos-springboot` mediante `PedidoReporteClient`.

- Puerto: **8083**
- Contexto: `/pedidos-reportes-service`
- Base de datos: MySQL `pedidosdb`, usuario `spedidos_reportes` con permiso `SELECT`

## Ejecución

```bash
./mvnw spring-boot:run
```

Variables de entorno: `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`. Los valores por defecto de `application.properties` son solo de laboratorio.

## Endpoints

| Método y ruta | Origen |
|---|---|
| `GET /api/v1/pedidos/{id}` | Sesión 12 |
| `GET /api/v1/pedidos?cliente=` | Sesión 12 |
| `GET /api/v1/pedidos/estadisticas/resumen` | Sesión 12 |
| `GET /api/v1/pedidos/estadisticas/productos` | Sesión 12 |
| `GET /api/v1/orders`, `GET /api/v1/orders/resumen` | Sesión 12 |
| **`GET /api/v1/pedidos/revisiones?estado=PENDIENTE\|REVISADO`** | **PA4** |
| **`GET /api/v1/pedidos/estadisticas/revisiones`** | **PA4** |

### PA4: recursos de revisión

```text
PedidoRevisionReporteController
        |
        v
PedidoRevisionReporteService(Impl)   <- valida el estado y calcula pendientes y porcentaje
        |
        v
PedidoRevisionReporteJdbcRepository  <- SQL con parámetros con nombre (NamedParameterJdbcTemplate)
        |
        v
MySQL: pedido LEFT JOIN pedido_revision
```

- `estado` es opcional. Sin `estado` se devuelven todos los pedidos.
- Un estado distinto de `PENDIENTE` o `REVISADO` responde **400** con `ProblemDetail` (`ApiExceptionHandler`).
- En pedidos pendientes el JSON no incluye `observacion` ni `fechaRevision` (`@JsonInclude(NON_NULL)`).
- `porcentajeRevisado` se calcula en el Service con dos decimales. Si no hay pedidos vale `0.00`.

Ejemplo:

```bash
curl "http://localhost:8083/pedidos-reportes-service/api/v1/pedidos/estadisticas/revisiones"
# {"totalPedidos":4,"totalRevisados":2,"totalPendientes":2,"porcentajeRevisado":50.00}
```

## Pruebas

```bash
./mvnw test   # 12 pruebas, H2 en memoria, no necesita MySQL
```

| Clase | Qué comprueba |
|---|---|
| `PedidoRevisionReporteJdbcRepositoryTest` | Filtros REVISADO/PENDIENTE y conteo con H2 |
| `PedidoRevisionReporteServiceImplTest` | Porcentaje, división entre cero y estado inválido (Mockito) |
| `PedidoRevisionReporteControllerTest` | Contrato JSON, 200 y 400 con MockMvc |

`src/test/resources/application.properties` usa H2 con `schema-test.sql`. Así `PedidosReportesServiceApplicationTests` también corre sin MySQL.
