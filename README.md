# WebPulse API

<!-- TODO: 1-2 frases: qué problema resuelve WebPulse y para quién -->

API REST para registrar sitios web, auditarlos con Google PageSpeed Insights y consultar la evolución de su puntuación.

## Stack

Java 25 · Spring Boot 4 · Spring Data JPA · PostgreSQL 17 · Flyway · Docker Compose · JUnit 5 + Mockito

## Arrancar en local

Requisitos: Java 25, Docker y una [API key de PageSpeed Insights](https://developers.google.com/speed/docs/insights/v5/get-started).

```sh
cp .env.example .env          # rellena tus valores
docker compose up -d          # PostgreSQL
./mvnw spring-boot:run        # API en http://localhost:8080
```

## Endpoints

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/websites` | Lista los sitios |
| GET | `/websites/search?domain=` | Busca por dominio |
| POST | `/websites` | Registra un sitio `{"url": "...", "name": "..."}` |
| DELETE | `/websites?url=` | Borra un sitio y sus auditorías |
| POST | `/audits?url=` | Audita un sitio con PageSpeed |
| GET | `/audits?url=` | Histórico de auditorías |

<!-- TODO: ejemplo de respuesta JSON de una auditoría -->

Hay ejemplos listos en `requests.http` (VS Code REST Client) y `request.sh` (curl).

## Tests

```sh
./mvnw test
```

<!-- TODO: qué cubren los tests (unitarios con Mockito, repositorios con @DataJpaTest) -->

## Decisiones de diseño

<!-- TODO: 3-5 puntos. Ideas: por qué Flyway + ddl-auto=validate, FK sin CASCADE (la BD protege, Java decide),
     DTOs en vez de exponer entidades, errores con formato común (ErrorResponse) -->

## Roadmap

<!-- TODO: lo siguiente del plan (seguridad JWT, frontend React, auditorías programadas...) -->
