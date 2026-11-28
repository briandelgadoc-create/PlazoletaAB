# Plazoleta de comidas — microservicios (HU 1 a 18)

Backend con **arquitectura hexagonal**, Java 17, Spring Boot 3.3, JWT y MySQL.

```
                         ┌────────────────────┐
   Cliente HTTP ───────▶ │  usuarios-ms :8081 │  MySQL: plazoleta_usuarios
        │                └─────────▲──────────┘
        │ (JWT)                    │ consulta rol/celular, crea empleados
        │                ┌─────────┴──────────┐
        └──────────────▶ │ plazoleta-ms :8082 │  MySQL: plazoleta_db
                         └───┬─────────────┬──┘
                    envía SMS con el PIN│             │ registra cada cambio de estado
                         ┌─────────▼──────────┐   ┌───▼─────────────────────┐
                         │ mensajeria-ms :8083│   │ trazabilidad-ms :8084   │  MongoDB: trazabilidad_db
                         └────────────────────┘   └─────────────────────────┘
```

| Microservicio | HU | Base de datos |
|---|---|---|
| `usuarios-ms` | 1, 5, 6, 8 | `plazoleta_usuarios` |
| `plazoleta-ms` | 2, 3, 4, 6, 7, 9, 10, 11, 12, 13, 14, 15, 16 | `plazoleta_db` |
| `mensajeria-ms` | 14 | — |
| `trazabilidad-ms` | 17, 18 | MongoDB `trazabilidad_db` |


## Requisitos
JDK 21 · Maven 3.9+ (o NetBeans/IntelliJ) · MySQL 8 *(opcional)* · **MongoDB 7 (obligatorio para trazabilidad-ms)** · Postman *(opcional)*

## Base de datos
Tienes tres formas:

1. **Sin instalar nada (más fácil para probar):** perfil `h2`, en memoria. Los datos se borran al apagar.
2. **MySQL instalado:** crea las bases solas al arrancar (`ddl-auto=update`). Usuario/clave por defecto `root`/`root`, cámbialos con `DB_USER` y `DB_PASSWORD`.
3. **MySQL y MongoDB con Docker:** `docker compose up -d` crea las bases MySQL con los scripts de `database/` y levanta MongoDB.

Trazabilidad **siempre** usa MongoDB (no tiene perfil H2): la base y la colección se crean solas.

Los scripts `database/01_usuarios.sql` y `database/02_plazoleta.sql` muestran el esquema completo (tablas, llaves y categorías base).

## Cómo ejecutar (abre 4 terminales o 4 proyectos en NetBeans)
Arranca **en este orden** (Plazoleta depende de los otros tres; si trazabilidad no está arriba, los cambios de estado fallan con 502):
```bash
cd usuarios-ms   && mvn spring-boot:run -Dspring-boot.run.profiles=h2     # :8081
cd mensajeria-ms && mvn spring-boot:run                                    # :8083
cd trazabilidad-ms && mvn spring-boot:run                                  # :8084 (requiere MongoDB encendido)
cd plazoleta-ms  && mvn spring-boot:run -Dspring-boot.run.profiles=h2     # :8082
```
(sin el sufijo `-Dspring-boot.run.profiles=h2` usarán MySQL)

En NetBeans: abre cada carpeta con **File → Open Project**, haz **Clean and Build** y ejecuta con ▶ (cada proyecto trae `nbactions.xml`, que hace que ▶ ejecute `spring-boot:run`, y la propiedad `start-class` en el `pom.xml`). Para el perfil H2 agrega `spring.profiles.active=h2` en el `application.properties` de usuarios-ms y plazoleta-ms.

## Probar todo el flujo
1. Importa `docs/Plazoleta.postman_collection.json` en Postman.
2. Ejecuta las 33 peticiones **en orden** (clic derecho en la colección → *Run collection*). Los tokens e ids se guardan solos.
3. 3. En la petición 22 (HU 14) mira la **consola de mensajeria-ms**: ahí aparece el SMS simulado con el PIN. **Antes de la petición 27 (HU 15) pega ese PIN en la variable de colección `pin`.**

Swagger: usuarios http://localhost:8081/swagger-ui.html · plazoleta http://localhost:8082/swagger-ui.html · mensajería http://localhost:8083/swagger-ui.html · trazabilidad http://localhost:8084/swagger-ui.html

Pruebas unitarias: `mvn test` dentro de cada microservicio.

## Decisiones de diseño (para la sustentación)
- **Hexagonal en cada microservicio:** el dominio es Java puro; `BeanConfiguration` conecta casos de uso y puertos.
- **Seguridad:** Usuarios emite el JWT; los otros dos lo validan con la misma clave `jwt.secret`. Los roles se exigen por URL y la pertenencia (propietario de *su* restaurante, empleado de *su* restaurante) se valida en el dominio.
- **Empleados:** se crean desde Plazoleta (`POST /restaurantes/{id}/empleados`), que crea la cuenta en Usuarios y guarda la relación empleado–restaurante (`restaurante_empleado`). Así Plazoleta sabe a qué restaurante pertenece cada empleado (HU 12–14).
- **HU 14 transaccional:** si el SMS falla, el pedido no queda en `LISTO` (se revierte la transacción) y se responde 502.
- **Trazabilidad (HU 17 y 18):** plazoleta-ms llama a trazabilidad-ms en cada cambio de estado (incluida la creación del pedido) dentro de la misma transacción; si trazabilidad falla, el cambio se revierte. El cliente y el propietario salen del JWT, nunca de un parámetro. Se usa MongoDB porque son registros de eventos (sin relaciones) y el reto recomienda base no relacional para este servicio.
- **HU 15 y 16:** entregar exige el PIN del cliente y que el pedido esté `LISTO`; cancelar solo lo puede hacer el dueño del pedido y solo en `PENDIENTE`.
- **El PIN no se devuelve en las respuestas** de pedidos: solo llega al cliente por SMS.
- **Comunicación entre servicios** con `RestClient` de Spring (reenvía el token del usuario).
