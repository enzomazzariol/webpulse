# WebPulse — Proyecto de portfolio

**Website Performance Monitoring Platform**  
**Stack principal:** Java 21+ · Spring Boot · PostgreSQL · React · TypeScript

## 1. Visión del producto

WebPulse será una plataforma SaaS para agencias digitales, freelancers y desarrolladores que necesitan monitorizar el rendimiento y la salud técnica de múltiples sitios web.

El producto permitirá registrar sitios, ejecutar auditorías, conservar históricos, detectar degradaciones, configurar alertas y generar informes para clientes.

**Problema que resuelve:** centralizar el seguimiento del rendimiento de webs de distintos clientes y reducir el trabajo manual de revisar métricas y preparar informes.

**Enfoque:** monitorización de rendimiento web. No intentar construir una suite SEO completa ni competir directamente con plataformas como Semrush.

## 2. Funcionalidades del producto

1. **Dashboard general:** sitios monitorizados, puntuaciones, tendencias y alertas pendientes.
2. **Auditorías:** PageSpeed Insights/Lighthouse, métricas de laboratorio y datos de campo cuando estén disponibles.
3. **Histórico:** evolución de métricas, comparativas por periodo y detección de regresiones.
4. **Alertas:** notificaciones cuando una métrica cruza un umbral configurado.
5. **Informes:** informes PDF periódicos con métricas, evolución y observaciones.

## 3. Arquitectura técnica

Empezar con un **monolito modular** en Spring Boot. Es más sencillo de desarrollar y operar que una arquitectura de microservicios, pero permite separar claramente los dominios.

```text
React + TypeScript
        |
        | HTTPS / REST
        v
Spring Boot API
  |-- Auth / Security
  |-- Workspaces
  |-- Websites
  |-- Audits
  |-- Alerts
  |-- Reports
  |-- Notifications
        |
        +------ PostgreSQL
        |
        +------ PageSpeed Insights API
        |
        +------ Email provider
```

### Stack recomendado

| Tecnología | Responsabilidad |
|---|---|
| Java 21+ | Lenguaje |
| Spring Boot | Backend |
| Spring Security | Autenticación y autorización |
| Spring Data JPA / Hibernate | Persistencia |
| PostgreSQL | Base de datos |
| Flyway | Migraciones |
| Spring Scheduler | Programación de auditorías |
| React + TypeScript | Frontend |
| Tailwind CSS | Estilos |
| Recharts | Gráficas |
| Docker | Entornos reproducibles |
| JUnit 5 + Mockito | Tests unitarios |
| Testcontainers | Tests de integración |
| GitHub Actions | CI/CD |
| Swagger / OpenAPI | Documentación API |

**No añadir inicialmente:** Kubernetes, microservicios, Kafka o Redis. Incorporarlos solo si aparece una necesidad concreta.

## 4. Modelo de datos

Entidades principales:

- `User`: identidad y credenciales del usuario.
- `Workspace`: espacio de trabajo de una agencia o equipo.
- `WorkspaceMember`: relación entre usuarios y workspaces, con roles.
- `Website`: sitio web monitorizado, asociado a un workspace.
- `Audit`: ejecución individual de una auditoría.
- `AuditMetric`: métricas obtenidas en una auditoría.
- `AlertRule`: umbrales y condiciones de alerta.
- `Notification`: notificaciones generadas y su estado de entrega.
- `Report`: informes generados para un workspace y periodo.

Relaciones principales:

```text
User > WorkspaceMember < Workspace
Workspace > Website
Website > Audit
Audit > AuditMetric
Website > AlertRule
Website > Notification
Workspace > Report
```

### Decisiones de diseño

- **Multi-tenancy:** `Workspace` es la unidad de aislamiento. Toda consulta debe comprobar que el usuario pertenece al workspace correspondiente.
- **Auditorías inmutables:** cada ejecución crea un nuevo registro; nunca se sobrescribe el histórico.
- **Métricas flexibles:** guardar nombre, valor y unidad para admitir nuevas métricas.
- **Separar datos de campo y laboratorio:** CrUX refleja experiencias reales agregadas; Lighthouse ofrece mediciones sintéticas. No son intercambiables.
- **Integridad:** claves foráneas, restricciones de unicidad, transacciones e índices por `website_id + audited_at` y `workspace_id`.

## 5. API REST inicial

| Método | Endpoint | Función |
|---|---|---|
| POST | `/api/auth/register` | Registro |
| POST | `/api/auth/login` | Inicio de sesión |
| GET | `/api/websites` | Listar sitios |
| POST | `/api/websites` | Registrar sitio |
| GET | `/api/websites/{id}` | Consultar sitio |
| DELETE | `/api/websites/{id}` | Eliminar sitio |
| POST | `/api/websites/{id}/audits` | Solicitar auditoría |
| GET | `/api/websites/{id}/audits` | Consultar histórico |
| GET | `/api/audits/{id}` | Consultar resultado |
| GET | `/api/websites/{id}/metrics` | Consultar evolución |
| GET | `/api/alerts` | Consultar alertas |
| POST | `/api/reports` | Generar informe |
| GET | `/api/reports/{id}` | Consultar informe |

Una petición de auditoría debe responder rápidamente con un identificador y estado `PENDING`. El trabajo pesado se procesa en segundo plano.

La API debe utilizar DTOs, validación, paginación, códigos HTTP correctos y un formato de error consistente.

## 6. MVP

El primer lanzamiento debe permitir:

1. Registrarse e iniciar sesión.
2. Crear un workspace.
3. Añadir un sitio web.
4. Ejecutar una auditoría manual con PageSpeed Insights.
5. Guardar resultados en PostgreSQL.
6. Consultar el historial de auditorías.
7. Visualizar tendencias.
8. Comparar Mobile y Desktop.

**Criterio de MVP terminado:** una persona puede registrarse, añadir su web, lanzar una auditoría, consultar los resultados y volver días después para comparar una segunda ejecución.

Consideraciones: la API de PageSpeed tiene cuotas y puede devolver datos de campo incompletos. Implementar timeouts, límites, errores parciales y reintentos controlados.

## 7. Roadmap de desarrollo

Estimación orientativa: ~17 semanas a 1–2 h/día, incluyendo el refresh de Java previo. El MVP utilizable llega en las semanas 9–11. El calendario detallado y el progreso diario viven en `estado.md`.

| Periodo | Trabajo | Resultado |
|---|---|---|
| Semanas 1–2 | Refresh de Java: POO, Collections, streams/lambdas, generics, excepciones | Base del lenguaje |
| Semanas 3–5 | Spring Core/Boot/Web. WebPulse simple sin multi-tenancy (`User`, `Website`, `Audit`), cliente PageSpeed, JSON, persistencia inicial | Primer hito: registrar un sitio, auditarlo, guardar y consultar el resultado |
| Semanas 6–8 | JPA/Hibernate, PostgreSQL, Flyway, Spring Security + JWT, tests con JUnit/Mockito | Backend sólido y seguro |
| Semanas 9–11 | React + TypeScript conectado a la API, dashboard con histórico y gráficas (Recharts), Mobile/Desktop | MVP utilizable |
| Semanas 12–14 | `Workspace` y multi-tenancy, permisos, Spring Scheduler, Docker, despliegue (Railway/Render + Vercel) | Auditorías programadas y entorno desplegado |
| Semanas 15–17 | Testcontainers, formato de errores consistente, OpenAPI, alertas, email, reportes PDF, README | Primera versión pública |

**Nota sobre el alcance del MVP:** el MVP (semanas 9–11) funciona primero con un único espacio de usuario. `Workspace` y multi-tenancy se incorporan en las semanas 12–14, por lo que el punto 2 del MVP (crear un workspace) se completa en esa fase.

### Evolución posterior

- V2: integración con Google Search Console.
- V2: informes mensuales y espacios compartidos con clientes.
- V2: enlaces públicos de informes y exportación CSV.
- V3: detección de anomalías y presupuestos de rendimiento.
- V3: resúmenes asistidos por IA, solo cuando aporten valor verificable.
- V3: planes, cuotas y suscripciones si existe demanda.

## 8. Despliegue y costes

Opciones iniciales:

- **Frontend:** Vercel.
- **Backend:** Railway, Render o VPS.
- **Base de datos:** PostgreSQL gestionado o instancia propia.
- **Repositorio y CI/CD:** GitHub + GitHub Actions.
- **Auditorías:** Google PageSpeed Insights API.
- **Email:** proveedor transaccional como Resend.

Empezar con la infraestructura más sencilla y económica que soporte el MVP. Revisar límites, cuotas, persistencia y condiciones de los planes gratuitos antes de depender de ellos.

## 9. Calidad de ingeniería y portfolio

El proyecto debe demostrar más que endpoints CRUD.

### Competencias que se pueden demostrar

| Competencia | Aplicación |
|---|---|
| OOP y SOLID | Diseño de servicios y dominio |
| REST | Contratos y endpoints |
| SQL | Modelo relacional e índices |
| JPA / Hibernate | Persistencia |
| Spring Security | Autenticación y autorización |
| Concurrencia | Auditorías simultáneas y límites |
| Procesamiento asíncrono | Trabajos en segundo plano |
| Scheduling | Auditorías periódicas |
| Integración HTTP | PageSpeed API |
| Testing | JUnit, Mockito y Testcontainers |
| Docker | Entornos reproducibles |
| CI/CD | Construcción y despliegue |

### Requisitos de calidad

- Tests unitarios, de integración y de autorización.
- Logs estructurados y trazabilidad por auditoría.
- Timeouts, reintentos con backoff y límites de concurrencia.
- Idempotencia para evitar trabajos duplicados.
- Aislamiento estricto entre workspaces.
- Validación de URLs y protección frente a SSRF.
- Gestión segura de secretos.
- Documentación OpenAPI y README con arquitectura y decisiones técnicas.

### Presentación

El portfolio debería incluir:

- Demo pública funcional.
- Repositorio GitHub organizado.
- README con problema, arquitectura, decisiones y cómo ejecutar localmente.
- Documentación de API.
- Capturas o vídeo corto.
- Caso de uso con datos reales y métricas obtenidas honestamente.

## 10. Plan de inicio

### Primeras dos semanas (refresh de Java)

1. Crear el repositorio `webpulse`.
2. Practicar con un gestor de sitios en consola (`Website`, `List`, streams, excepciones), que sirve de germen de la entidad `Website`.
3. Repasar Collections, generics, `Optional` y excepciones propias.

### Semanas 3–5 (primer backend con Spring)

- Inicializar Spring Boot y crear las entidades simples `User`, `Website` y `Audit` (sin `Workspace` todavía).
- Endpoint para registrar, listar y consultar webs desde Postman.
- Integración con PageSpeed Insights, procesamiento de la respuesta y persistencia de la primera auditoría.
- PostgreSQL y Docker Compose se incorporan en las semanas 6–8, junto con JPA y Flyway.

**Orden de trabajo recomendado:** backend primero, validación con Postman y tests; después construir el frontend sobre una API estable.

### Primer hito demostrable

Registrar una web, lanzar una auditoría real, guardar el resultado y consultarlo mediante un endpoint. Ese flujo vertical es la primera prueba de que el producto funciona.

---

## Principio de alcance

Construir un producto pequeño que funcione de extremo a extremo antes de ampliar funcionalidades. No añadir complejidad tecnológica sin una necesidad demostrable. La diferenciación debe venir del usuario objetivo, el flujo de trabajo y la calidad de ejecución, no de acumular integraciones.
