# Flujo de prueba (HU 1 a 18)

Usa la colección de Postman (`Plazoleta.postman_collection.json`). Resumen del orden y de lo que debe responder cada paso:

| # | Petición | Esperado |
|---|---|---|
| 01 | Login administrador | 200 + token |
| 02 | HU1 Crear propietario | 201 |
| 03 | Login propietario | 200 |
| 04 | HU2 Crear restaurante | 201 |
| 05 | Listar categorías | 200 (ids 1 a 4) |
| 06-07 | HU3 Crear platos | 201 |
| 08 | HU4 Modificar plato | 200 |
| 09-10 | HU7 Deshabilitar / habilitar | 200 |
| 11 | HU6 Crear empleado | 201 |
| 12 | Login empleado | 200 |
| 13-14 | HU8 Crear cliente y login | 201 / 200 |
| 15-17 | HU9 y HU10 Listados | 200 |
| 18 | HU11 Realizar pedido | 201, estado PENDIENTE |
| 19 | HU11 Segundo pedido | **409** |
| 20 | HU12 Listar pendientes | 200 |
| 21 | HU13 Asignarse | 200, EN_PREPARACION |
| 22 | HU14 Marcar LISTO | 200, SMS con PIN en la consola de mensajeria-ms |
| 23 | Marcar LISTO otra vez | **409** |
| 24 | Cliente lista pedidos de empleado | **403** |
| 25 | Sin token | **401** |
| 26 | HU15 Entregar con PIN incorrecto | **400** |
| 27 | HU15 Entregar con el PIN correcto (pégalo antes en la variable `pin`) | 200, ENTREGADO |
| 28 | HU11 Nuevo pedido del cliente | 201 |
| 29 | HU16 Cancelar pedido PENDIENTE | 200, CANCELADO |
| 30 | HU16 Cancelar otra vez | **409** "Lo sentimos, tu pedido ya está en preparación y no puede cancelarse" |
| 31 | HU17 Cliente ve la trazabilidad | 200, 4 registros con los segundos de cada estado |
| 32 | HU18 Propietario ve la eficiencia | 200, tiempo por pedido y ranking de empleados |
| 33 | HU17 Propietario intenta ver trazabilidad de pedidos | **403** |

Requiere MongoDB encendido y los 4 microservicios arriba (usuarios 8081, mensajería 8083, trazabilidad 8084, plazoleta 8082).

Si repites la prueba con MySQL (datos persistentes) obtendrás 409 por correos/documentos repetidos: cambia los datos o usa el perfil `h2`.
