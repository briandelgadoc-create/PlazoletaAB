# Microservicio Trazabilidad - Plazoleta

Java 21 · Maven · Spring Boot 3.3 · **MongoDB** · JWT · Arquitectura hexagonal

Guarda un documento por cada cambio de estado de un pedido y calcula los tiempos (HU 17 y 18).

## Base de datos
MongoDB local en `mongodb://localhost:27017`. La base `trazabilidad_db` y la colección `logs_pedidos`
se crean solas al guardar el primer registro (no hay script SQL).
Variables: `MONGO_URI`, `JWT_SECRET` (debe ser la misma que en los otros microservicios).

## Ejecutar
```
mvn test
mvn spring-boot:run
```
Puerto 8084 · Swagger: http://localhost:8084/swagger-ui.html

## Seguridad (JWT emitido por usuarios-ms)
| Endpoint | Rol |
|---|---|
| `POST /api/v1/trazabilidad` | autenticado (lo llama plazoleta-ms reenviando el token del usuario) |
| `GET /api/v1/trazabilidad/pedidos/{idPedido}` | CLIENTE (el cliente sale del token; solo ve sus pedidos) |
| `GET /api/v1/trazabilidad/restaurantes/{idRestaurante}/eficiencia` | PROPIETARIO (solo de su restaurante) |

## Endpoints
- HU17 `POST /api/v1/trazabilidad`
- HU17 `GET  /api/v1/trazabilidad/pedidos/{idPedido}` -> historial con los segundos que duró cada estado
- HU18 `GET  /api/v1/trazabilidad/restaurantes/{idRestaurante}/eficiencia` -> tiempo por pedido y ranking de empleados

## Git (una HU por rama)
```
git checkout -b feature/hu17-trazabilidad-pedido
git checkout -b feature/hu18-eficiencia-pedidos
```
