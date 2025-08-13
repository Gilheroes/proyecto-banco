# accounts-service (independiente)
Java 17 + Spring Boot 3.3. Gestión de **Cuentas** y **Movimientos** + Reporte (F4). Consume eventos `clientes.eventos` para poblar `cliente_view`.

## Correr con Docker
```bash
docker compose up --build
```
- App: http://localhost:8082
- DB: localhost:5433 (accounts/accounts)
- Kafka: localhost:9092 (Redpanda)

## Endpoints
- POST `/api/cuentas`
- POST `/api/movimientos`
- GET `/api/reportes?clienteId&desde&hasta`

## Notas
Proyecto **autónomo**. Para integrarlo con `clients-service`, apunta ambos a **la MISMA** URL de broker con `KAFKA_BOOTSTRAP` (por ejemplo `host.docker.internal:9092` o un Redpanda/Kafka externo).
