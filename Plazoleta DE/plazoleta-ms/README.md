# Microservicio de Plazoleta — restaurantes, platos y pedidos

**HU cubiertas:** 2, 3, 4, 6 (creación de empleados desde aquí), 7, 9, 10, 11, 12, 13 y 14. La autenticación (HU 5) se valida con el JWT emitido por Usuarios.

- Puerto **8082** · Swagger: http://localhost:8082/swagger-ui.html
- Base de datos: `plazoleta_db` (MySQL) o perfil `h2`
- Llama a **Usuarios** (validar propietario, obtener celular del cliente, crear empleados) y a **Mensajería** (SMS con el PIN)

## Estructura
```
domain/          model, api (puertos de entrada), spi (puertos de salida), usecase, exception   <- Java puro
application/    dto, handler (@Transactional), mapper
infrastructure/ input/rest · out/jpa (entity, repository, adapter) · out/client (Usuarios, Mensajería) · security · configuration · exception
```

## Endpoints
| Método | Ruta | Rol | HU |
|---|---|---|---|
| POST | /api/v1/restaurantes | ADMINISTRADOR | 2 |
| GET | /api/v1/restaurantes?pagina&tamanio | CLIENTE | 9 |
| GET | /api/v1/restaurantes/{id}/platos?idCategoria&pagina&tamanio | CLIENTE | 10 |
| POST | /api/v1/restaurantes/{id}/empleados | PROPIETARIO | 6 |
| POST | /api/v1/platos | PROPIETARIO | 3 |
| PUT | /api/v1/platos/{id} | PROPIETARIO | 4 |
| PATCH | /api/v1/platos/{id}/estado | PROPIETARIO | 7 |
| GET | /api/v1/categorias | autenticado | — |
| POST | /api/v1/pedidos | CLIENTE | 11 |
| GET | /api/v1/pedidos?estado&pagina&tamanio | EMPLEADO | 12 |
| PUT | /api/v1/pedidos/{id}/asignar | EMPLEADO | 13 |
| PUT | /api/v1/pedidos/{id}/listo | EMPLEADO | 14 |

## Ejecutar
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2   # sin MySQL
mvn spring-boot:run                                  # con MySQL
mvn test
```
Variables: `USUARIOS_URL`, `MENSAJERIA_URL`, `JWT_SECRET`, `DB_URL`, `DB_USER`, `DB_PASSWORD`.
