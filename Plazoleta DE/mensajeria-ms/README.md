# Microservicio de Mensajería — Plazoleta de comidas

Envía SMS a los clientes. **HU 14:** lo invoca Plazoleta cuando un pedido queda `LISTO` para enviar el PIN de entrega.

- Puerto **8083** · Swagger: http://localhost:8083/swagger-ui.html
- Requiere JWT (mismo `jwt.secret` que Usuarios).
- No tiene base de datos.

## Proveedores de SMS
| `mensajeria.proveedor` | Comportamiento |
|---|---|
| `log` (por defecto) | Simula el envío: el SMS aparece en la consola del servicio |
| `twilio` | Envío real. Define `TWILIO_ACCOUNT_SID`, `TWILIO_AUTH_TOKEN`, `TWILIO_FROM` |

```bash
mvn spring-boot:run                                   # simulado
SMS_PROVEEDOR=twilio TWILIO_ACCOUNT_SID=... TWILIO_AUTH_TOKEN=... TWILIO_FROM=+1... mvn spring-boot:run
```

## Endpoint
`POST /api/v1/mensajes/sms` → `{"celular":"3001234567","mensaje":"Tu PIN es 123456"}`
