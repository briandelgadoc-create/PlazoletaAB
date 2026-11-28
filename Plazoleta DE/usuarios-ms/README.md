# Microservicio de Usuarios — Plazoleta de comidas

Cuentas, roles y autenticación (JWT). Arquitectura hexagonal.

**HU cubiertas:** 1 (crear propietario), 5 (login/JWT y permisos por rol), 6 (crear empleado), 8 (crear cliente).
Además expone `GET /api/v1/usuarios/{id}/rol`, que necesitará el microservicio de Plazoleta para la HU 2.

## Requisitos
JDK 17+ · Maven 3.9+ (o NetBeans/IntelliJ) · MySQL 8 (opcional: hay un perfil H2 para probar sin instalar nada)

## Cómo ejecutar
**Opción A: sin MySQL (perfil H2, en memoria)**
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```
**Opción B: con MySQL**
```bash
# crea la BD automáticamente: plazoleta_usuarios
mvn spring-boot:run
# o con tus credenciales:
DB_USER=root DB_PASSWORD=tu_clave mvn spring-boot:run
```
- Puerto: **8081**
- Swagger UI: http://localhost:8081/swagger-ui.html
- Pruebas: `mvn test`

Al arrancar se crean los 4 roles y un **administrador**: `admin@plazoleta.com` / `Admin123*`
(configurable en `application.properties`).

## Estructura
```
domain/          modelo, api (puertos de entrada), spi (puertos de salida), usecase, exception   <- Java puro
application/    dto, handler, mapper
infrastructure/ input/rest, out/jpa (entity, repository, adapter, mapper), security, configuration, exception
```
Regla de dependencia: `infrastructure → application → domain`.

## Endpoints
| Método | Ruta | Quién | HU |
|---|---|---|---|
| POST | /api/v1/auth/login | público | 5 |
| POST | /api/v1/usuarios/propietario | ADMINISTRADOR | 1 |
| POST | /api/v1/usuarios/empleado | PROPIETARIO | 6 |
| POST | /api/v1/usuarios/cliente | público | 8 |
| GET | /api/v1/usuarios/{id} | autenticado | (HU 2, 14) |
| GET | /api/v1/usuarios/{id}/rol | autenticado | (HU 2) |

## Prueba rápida
```bash
# 1. Login como administrador
curl -X POST localhost:8081/api/v1/auth/login -H "Content-Type: application/json" \
  -d '{"correo":"admin@plazoleta.com","clave":"Admin123*"}'
# -> {"token":"eyJ..."}

# 2. Crear propietario (usa el token)
curl -X POST localhost:8081/api/v1/usuarios/propietario -H "Content-Type: application/json" \
  -H "Authorization: Bearer <TOKEN>" \
  -d '{"nombre":"Ana","apellido":"Pérez","documento":"123456789","celular":"+573005698325","fechaNacimiento":"1990-05-20","correo":"ana@correo.com","clave":"Clave123"}'

# 3. Crear cliente (sin token)
curl -X POST localhost:8081/api/v1/usuarios/cliente -H "Content-Type: application/json" \
  -d '{"nombre":"Luis","apellido":"Gómez","documento":"987654321","celular":"3001234567","correo":"luis@correo.com","clave":"Clave123"}'
```

## Códigos de respuesta
201 creado · 400 datos inválidos · 401 sin sesión o credenciales incorrectas · 403 rol sin permiso · 404 usuario no existe · 409 correo o documento repetido
