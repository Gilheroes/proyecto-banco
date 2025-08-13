# clients-service (independiente)
Java 17 + Spring Boot 3.3. CRUD de Cliente (hereda de Persona). Emite eventos a `clientes.eventos` (Kafka).

## Correr con Docker
```bash
docker compose up --build
```
- App: http://localhost:8081
- DB: localhost:5432 (clients/clients)
- Kafka: localhost:9092 (Redpanda)

## Endpoints
- POST/GET/GET{id}/PUT/DELETE `/api/clientes`

## Notas
Este proyecto es **autónomo** (no depende de otro repo). Para integrarse con otros servicios, usa la variable `KAFKA_BOOTSTRAP` para apuntar al mismo broker compartido.
