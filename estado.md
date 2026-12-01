# Estado — WebPulse (Java / Spring Boot)

**Inicio del plan:** 2026-11-08
**Semana actual:** 3 — Spring Core/Boot/Web (hito cumplido)
**Última actualización:** 2026-11-15 (documento maestro: `webpulse_project_plan.md`)

## Plan (~17 semanas, 1-2h/día)

- **Semanas 1-2:** refresh de Java (POO, Collections, streams/lambdas, generics, excepciones)
- **Semanas 3-5:** Spring Core/Boot/Web. WebPulse simple sin multi-tenancy (User, Website, Audit). Hito: registrar un sitio, llamar a PageSpeed Insights, guardar y consultar el resultado
- **Semanas 6-8:** JPA/Hibernate, Flyway, Spring Security + JWT, tests con JUnit/Mockito
- **Semanas 9-11:** React + TypeScript conectado a la API, dashboard con histórico y gráficas (Recharts). MVP usable
- **Semanas 12-14:** Workspace/multi-tenancy, Spring Scheduler, Docker, despliegue (Railway/Render + Vercel)
- **Semanas 15-17:** Testcontainers, errores consistentes, OpenAPI, alertas, reportes PDF, README

## Progreso

- [x] Semanas 1-2 — Refresh de Java
- [x] Semanas 3-5 — Spring Core/Boot/Web: hito PageSpeed cumplido por adelantado (2026-11-17)
- [ ] Semanas 6-8 — JPA, Flyway, Security + JWT, tests

## Registro diario

### 2026-11-08 (día 1)

**Hecho:** gestor de websites en consola (`Main.java` + `Website.java`, paquete `org.example`)
- `Website`: url, nombre, fechaAlta (`LocalDate`); dos constructores (con y sin fecha), getters/setters, `toString`
- Menú con `Scanner` + `do-while` + `switch`: añadir, listar, borrar, filtrar por dominio, salir
- Borrar con `removeIf` (devuelve boolean, mensaje si no existe)
- Filtro con `stream().filter().sorted().toList()`: `contains` sobre la URL en minúsculas, orden por fecha, mensaje si no hay resultados
- `try/catch NumberFormatException` en la lectura de la opción del menú

**Conceptos repasados:** encapsulación, sobrecarga de constructores, `List`/`ArrayList`, buffer de `Scanner` (no mezclar `next()` con `nextLine()`), lambdas, referencias a método (`::`), `Comparator.comparing`, `isEmpty()`, `try/catch` acotado

**Errores a recordar:** `contains` al revés (el texto grande va a la izquierda); descartar el valor de retorno de un método; condición del filtro sin depender de la variable de la lambda

### 2026-11-09 (día 2)

**Hecho:** validación de entrada en `createWebsite`
- Bucle `do-while` con reintento hasta que la URL sea válida; `urlValida` como única fuente de verdad
- Tres validaciones con mensaje propio: vacía (`isBlank`), duplicada (`urlExists` con `anyMatch`), formato (`startsWith` http/https)
- `urlExists` extraído a método propio con una sola responsabilidad

**Conceptos repasados:** variables efectivamente finales en lambdas, alcance (scope) de variables en `do-while`, un método = una responsabilidad, `&&` vs `||` con negaciones

**Errores a recordar:** el mensaje no bloquea nada si no se cambia el estado que controla el bucle; reiniciar el flag al empezar cada vuelta; negar cada parte (`!a && !b`), no una sola; el nombre de una variable debe decir lo que guarda

### 2026-11-10 (día 3)

**Hecho:** `Set`/`Map` y refactor del gestor
- `Practica.java`: `HashSet`, `HashMap`, `Map` con URL como clave
- `Website`: `equals`/`hashCode` por `url` (con `Objects`), URL normalizada a minúsculas en constructores y setter
- Gestor refactorizado a `LinkedHashMap<String, Website>`: `containsKey`, `put`, `remove`, listar con `Collection<Website>` (`values()`)
- `Optional<Website> buscarPorUrl` + opción 5 del menú con `ifPresentOrElse`

**Conceptos repasados:** `Set` sin duplicados, `Map` clave→valor, `equals`/`hashCode` siempre juntos y con los mismos campos, `Map.get` O(1) de media frente a `List` O(n), `Collection` como tipo común, `Optional`

**Errores a recordar:** `toList()` devuelve `List`, no `Map`; al quitar la asignación del `catch` la opción anterior se quedaba atascada; normalizar entrada del usuario en un solo sitio (buscar no normalizaba la URL)

**Hecho (refactor por capas):** `Main` (arranque) → `ConsoleMenu` (interfaz, `Scanner`, handlers, bucle con `try/catch`) → `WebsiteService` (lógica, dueño del `Map`, lanza excepciones) + paquete `exceptions` (`DuplicateUrlException`, `InvalidUrlException`, `NotExistsException`). Es la misma estructura que Controller → Service en Spring.

**Conceptos nuevos:** separación interfaz/lógica, excepciones propias (`extends RuntimeException`), `throw` sale del método, el servicio lanza y la interfaz captura, inyección por constructor

**Corregido tras la revisión:** `filterByDomain` (stream desde `values()`, devuelve `List<Website>`), `remove` lanza `NotExistsException` y el menú la captura sin bucle, `add` y `filterByDomain` normalizan en el servicio, `findAll` devuelve una copia (`List.copyOf`), datos de prueba cargados desde `Main`. El proyecto compila.

**Errores a recordar:** la normalización de entrada vive en el servicio, no en la interfaz; capturar el tipo concreto de excepción, nunca `Exception`; quien lanza (servicio) y quien captura (menú) no son el mismo; al mover código entre capas revisar que no se pierda ninguna regla (el `toLowerCase` del filtro)

**Pendiente menor:** `;;` sobrante en `handleAdd`; `readOption()` vacío y sin usar (implementarlo o borrarlo); `fillWebsites` dentro del servicio (opcional: moverlo a `Main` con `add(Website)`); validar nombre vacío (opcional)

**Siguiente (por orden):**
1. [x] Cerrar los pendientes menores de arriba (`readOption` eliminado, `InvalidNameException` añadida y nombre pedido dentro del bucle de `handleAdd`)
2. [x] Terminar `Practica.java`: `LinkedHashSet`/`TreeSet`, prueba de `HashSet<Website>` con dos URLs iguales (marcado como hecho por el usuario)
3. [x] Generics: `<T>`, `Optional<T>`, `Caja<T>`, comodines (`List<?>`, `? extends Number`) y `sumarWildcard`
4. [x] Tests con JUnit sobre `WebsiteService` (9 tests: añadir, duplicado, URL vacía/sin http, nombre vacío, borrar, buscar, normalización, filtrar y ordenar)
5. [x] Cierre de semana 1-2: `Optional` y excepciones repasados
6. Spring Boot (semana 3), con `Website` como germen de la entidad. Empezando por inyección de dependencias


### 2026-11-12 a 2026-11-15 (días 5-8)

**Hecho:** tests JUnit de `WebsiteService` y Generics
- `WebsiteServiceTest`: 9 tests con `@BeforeEach`, patrón AAA, `assertThrows`, `assertEquals`, `assertTrue/False`; `filterByDomain` con fechas al revés del orden de inserción para probar el `sorted`
- `PracticaGenerics`: comodines `List<?>` y `List<? extends Number>`, `sumarWildcard` con `Integer` y `Double`

**Conceptos nuevos:** un test sin assert no es un test; un assert que no puede fallar no prueba nada; `Optional` nunca es `null` (se comprueba con `isPresent`); `List<String>` no es `List<Object>` (misma lista, se rompería la garantía de tipo); con `? extends T` se lee como `T` pero no se puede añadir; `NullPointerException` es error de ejecución, no de compilación; `Optional` avisa en el tipo y obliga a decidir

**Errores a recordar:** descartar el valor de retorno (otra vez, `toString()` sin imprimir); `=` en vez de `+=` al acumular; test con datos que no distinguen el comportamiento (filtro que coincide con todo, orden igual al de inserción); `assertNull` sobre un `Optional`; poner el assert de tamaño antes de los `get(i)`

### 2026-11-16 (día 9) — Semana 3 empieza

**Hecho:** migración al proyecto Spring Boot (`webpulse-api`, paquete `com.enzomazzariol.webpulse`): `Website`, `services.WebsiteService`, `exceptions.*`, `WebsiteServiceTest`. `./mvnw test` en verde (10 + `contextLoads`). Aún sin anotaciones de Spring.

**Conceptos en curso:** inyección de dependencias (por constructor vs `new` dentro de la clase), contenedor de Spring

**Hecho (DI):** `@Service` en `WebsiteService`; en `WebpulseApplicationTests` dos campos `@Autowired` + `assertSame` → mismo objeto. Experimento sin `@Service` → `UnsatisfiedDependencyException` / `No qualifying bean`.

**Conceptos nuevos:** bean, `@Service` registra la clase en el contenedor, `@Autowired` pide un bean por tipo, scope singleton por defecto (estado compartido entre todos los que lo usan), component scan desde el paquete de `@SpringBootApplication` hacia abajo, `assertSame` (identidad) vs `assertEquals` (`equals`)

**Errores a recordar:** confundir "instancia nueva en cada test" con la ventaja real de la DI (poder elegir qué dependencia se le pasa, p. ej. una falsa); al terminar un experimento, deshacerlo (se quedó sin `@Service`)

**Hecho (API REST):** `WebsiteController` (`@RestController`, inyección por constructor con campo `final`): `GET /websites`, `GET /websites/search?domain=`, `POST /websites` (201, body `dtos.NuevaWebsite` record), `DELETE /websites?url=`. `GlobalExceptionHandler` (`@RestControllerAdvice` + `@ExceptionHandler`) con `ErrorResponse` record: duplicada 409, URL/nombre inválido 400, no existe 404. Probado con curl.

**Conceptos nuevos:** DTO/record para la entrada (el cliente no manda `fechaAlta`), Jackson necesita un constructor que pueda usar, `@RequestParam` se llama igual que el parámetro de la URL, inyección por campo (reflexión, `null` sin Spring) vs constructor (`final`, testeable con `new`), `@ResponseStatus`, `ResponseEntity`

**Errores a recordar:** nombre del `@RequestParam` distinto del que se usa en la URL; probar contra clases sin recompilar (reiniciar la app); JSON sin un campo → `null` → `NullPointerException` → 500 (validar en el límite de confianza)

**Cerrado:** `add` comprueba `null` antes de normalizar (orden: null → normalizar → vacío → reglas); 2 tests nuevos de `null` (12 en total, verde); curl: sin campo → 400, alta → 201, duplicada en mayúsculas → 409. Handlers de 400 unificados con `@ExceptionHandler({A.class, B.class})`.

**Opcional pendiente:** excepción padre `InvalidInputException`; renombrar `handleInvalidName`; Bean Validation (`@NotBlank` + `@Valid`) en el DTO

**Siguiente:** hito semana 3 — servicio que llama a PageSpeed Insights con `RestClient` y guarda el resultado

### 2026-11-17 (día 10) — PageSpeed en curso

**Hecho:** `Audit` (record), `PageSpeedClient` (`@Component`, `RestClient`, URI con plantilla `{url}`), `AuditService` (inyecta client + `WebsiteService`), `AuditController` (`POST`/`GET /audits`).

**Por corregir:** el contexto no arranca (`No qualifying bean RestClient$Builder`: en Boot 4 el builder va en un starter aparte); se mapea el JSON de Google directamente a `Audit` (faltan records que imiten `lighthouseResult.categories.performance.score`); `Map` sin inicializar (NPE); `singletonList` machaca el histórico y es inmutable; clave del `Map` sin normalizar; parámetro `websiteService1` sobrante; `POST` devuelve `void`; `GET` vacío; método `AnalyzeWebScore` en PascalCase

**Errores a recordar:** un test en verde de `WebsiteServiceTest` no dice nada del contexto de Spring: ejecutar la suite completa

**Revisión 2:** `spring-boot-starter-restclient` añadido (sobran `<version>`/`<scope>`, los gestiona el parent); records anidados creados pero ahora `Audit` es la respuesta de Google y no hay tipo para el resultado propio; no compila (`AuditService` sintaxis, 4 `public record` en un fichero).

**Errores a recordar:** `return` dentro de una lambda sale de la lambda, no del método → `ifPresentOrElse` no sirve para devolver valores, usar `orElseThrow`; no mezclar el modelo externo (JSON de Google) con el propio (`Audit`); un fichero = una clase `public`; leer la firma de un método antes de usarlo (`computeIfAbsent` recibe `k -> ...` y devuelve la lista; `add` devuelve `boolean`); imports basura del autocompletado (`OpInc`)

**Revisión 3:** `Audit` y `PageSpeedResponse` ya separados (records anidados package-private en un fichero: bien). Falta: `PageSpeedClient` sigue con `Audit.class`; `Optional.of(...orElseThrow())` re-envuelve; `int * 100` con un score `double` 0-1; `computeIfAbsent` sigue con `() ->` y el `.add` dentro; métodos sin `return`; `computeIfPresent` en vez de `getOrDefault`.

**Errores a recordar:** cuando algo te devuelve el valor ya desenvuelto, guárdalo en su tipo (`Website`), no lo vuelvas a meter en un `Optional`; `double` 0.87 → `int` 87 necesita `Math.round(score * 100)`

**Revisión 4 (funciona):** client devuelve `double` desde `PageSpeedResponse`; servicio con `orElseThrow`, `Math.round`, `computeIfAbsent(k -> new ArrayList<>()).add(...)`, `getOrDefault`. Compila, 14 tests en verde. curl: auditar web inexistente → 404, histórico vacío → `[]`. Google responde **429** sin API key (cuota anónima = 0) → nuestro 500.

**✅ HITO SEMANA 3 CUMPLIDO (2026-11-17):** alta de `https://example.com` → auditoría real → `{"url":"https://example.com","score":100,...}` en ~8 s → histórico con 1 entrada. API key con `@Value("${pagespeed.api-key}")` y parámetro `{apiKey}` en la URI. 14 tests en verde.

**Conceptos nuevos:** `${NOMBRE}` en properties = buscar variable/propiedad con ese nombre (no es el valor); `@Value`; secretos fuera del código (variable de entorno); plantilla URI rellena por orden; 429 = cuota agotada

**Cerrado:** key fuera del código (`${PAGESPEED_API_KEY}`), `RestClientException` → 502 (probado con key falsa), `pom` limpio.

**Cerrado también:** `${PAGESPEED_API_KEY:}` (valor por defecto vacío, 14 tests en verde); 502 con mensaje genérico; `handleInvalidInput`.

**Cerrado (2026-11-18):** logging con SLF4J: `log.info` al auditar, `log.warn(msg, er)` en `handleRestClient` (probado con key falsa: aparece el 400 de Google en consola, el cliente recibe 502 genérico).

**Conceptos nuevos:** `Logger` SLF4J (`static final`), niveles info/warn, `{}` como hueco, excepción como último argumento → traza; loguear donde se captura el error, no donde pasa; errores del cliente (404) no son `warn` del servidor

**Siguiente:** semana 6 — JPA/Hibernate: `Website` y `Audit` como entidades, repositorios en vez de `Map`

### 2026-11-22 — Git + JPA (Website) en curso

**Hecho:** repo público en GitHub (`main`, 1 commit, sin secretos; `.claude/settings.local.json` y `.env` en `.gitignore`). JPA + H2 en el `pom`, `show-sql`. `Website` como `@Entity` (id `Long` IDENTITY, `url` unique). `WebsiteRepository` con derived queries. `WebsiteService` usa el repositorio.

**Por corregir:** constructor vacío mal hecho (`protected Website(Long id, ...)` con parámetros → `No default constructor for entity` → 500 al leer); `filterByDomain`/`findByUrl` normalizan pero pasan la variable sin normalizar (regresión); `deleteByUrl` devolviendo `Website` + sin `@Transactional` → mejor `findByUrl().orElseThrow()` + `delete(entity)`; `Map` sobrante; `WebsiteServiceTest` no compila (esperado, pendiente decidir a/b)

**Errores a recordar:** "constructor vacío" = sin parámetros; al cambiar la fuente de datos, revisar que cada método sigue usando la variable normalizada

**2026-11-26 — Website en BD funcionando:** constructor `protected Website() {}`, normalización usada, `remove` con `findByUrl().orElseThrow()` + `delete`, `getId()`. curl: alta 201, listar con `id`, `GOO` encuentra google, auditar en mayúsculas encuentra la web, borrar 200 y repetir 404. Sobran imports (`Transactional` en repo, `LocalDateTime` en `Website`) y `@Column` vacío.

**Cerrado (2026-11-26):** `WebsiteServiceTest` reescrito con Mockito: `@ExtendWith(MockitoExtension.class)`, `@Mock WebsiteRepository`, `new WebsiteService(repo)` en `setUp`, `when/thenReturn`, `verify`, `verify(..., never())`, `ArgumentCaptor` (URL normalizada + nombre). 14 tests en verde. Commit `166ff20` subido a GitHub.

**Conceptos nuevos:** mock = dependencia falsa que solo contesta lo que le digas; valores por defecto del mock (`false`, `null`, `Optional.empty()`, lista vacía); con mock se comprueba la interacción (`verify`), no el estado; strict stubs (`UnnecessaryStubbingException`); test unitario (lógica, mock) vs `@DataJpaTest` (consultas reales)

**Errores a recordar:** seguir pensando con el `Map` (llamar a `add` para "meter datos" en un mock); `when` dentro de la lambda de `assertThrows`; stubbear un método que el servicio no usa (`existsByUrl` en vez de `findByUrl`); intercambiar el cuerpo de dos tests y no el assert

**Siguiente:** `Audit` como entidad con `@ManyToOne` a `Website` + `AuditRepository`; luego `@DataJpaTest`

**Audit en BD, revisión 1:** paquete `entities` (`Website`, `Audit`), `AuditResponse` record, `AuditRepository`, `AuditServiceTest`. Fallos: `@JoinColumn(name = "id")` choca con el `id` propio → la app no arranca (`Column 'id' is duplicated`); `findByAudit...` (Audit no tiene campo `audit`) devolviendo `AuditResponse`; `Audit` sin getters; POST devuelve la entidad; en el test `WebsiteService` no es `@Mock` → NPE; falta el test del score.

**Errores a recordar:** el nombre de la columna FK no puede ser el de la PK propia (`website_id`); en derived queries el nombre va por el **campo** de la entidad (`findByWebsite`); toda dependencia del servicio en un test unitario es un mock, también los servicios

**Errores a recordar:** una propiedad obligatoria sin valor rompe el arranque de toda la app (y los tests de contexto); no reenviar al cliente los mensajes de errores de terceros

**(Antiguo) Siguiente:** API key en Google Cloud → `application.properties` con `${PAGESPEED_API_KEY}` + `@Value` + query param `key`; `RestClientException` → 502 en `GlobalExceptionHandler`. Menores: `List.copyOf` en el histórico, `audits` `final`, import `Audit` sobrante en el client, `<version>/<scope>` del starter.

**Errores a recordar:** mover una línea cambia el orden de las reglas (normalizar después de validar); cualquier método sobre `null` lanza NPE, no solo `trim()`; ejecutar los tests antes de decir "arreglado"

**Cerrado (2026-11-27):** `Audit` en BD. `@ManyToOne` + `@JoinColumn(name = "website_id")`, `fecha` `LocalDateTime`, `AuditResponse.from(Audit)` + `stream().map(AuditResponse::from).toList()`. `AuditServiceTest` con 3 mocks: web inexistente → `NotExistsException`, score `0.87` → `87` + `verify(repo).save(any())`. 16 tests en verde.

**Conceptos nuevos:** método factoría `static from(...)` en el record (conversión entidad → DTO en un solo sitio); method reference `X::from` = `a -> X.from(a)`; `when` solo sobre mocks y siempre con `thenReturn` (si no, `UnfinishedStubbing`); un `when` por cada mock cuyo resultado usa el código; clave foránea: borrar el padre con hijos → violación de FK → 500

**Errores a recordar:** cambiar el tipo para que compile en vez de corregir el dato (fecha de alta ≠ fecha de auditoría; `LocalDate` pierde el orden dentro del día); derived query con un campo que la entidad no tiene (`findByUrl` en `Audit`) tumba el arranque; stubbear la clase que pruebas

**Siguiente:** arreglar el 500 al borrar una web con auditorías; PostgreSQL con Docker Compose + Flyway (fuera H2 y `ddl-auto`)

**Cerrado (2026-11-29):** DELETE de web con auditorías. `WebsiteService` inyecta `AuditRepository` (no `AuditService`: dependencia circular), `remove` con `@Transactional` de Spring: `deleteByWebsite` + `delete`. `DataIntegrityViolationException` → 409 genérico + `log.warn`. Tests con `verify`/`never()`. Commits `66df4f9`, `5978250`.

**Conceptos nuevos:** dependencia circular (A necesita B y B necesita A → no arranca con constructor); integridad en la BD (FK, la BD protege) vs política en Java (qué hacer con el histórico, Java decide); `@Transactional` en el servicio = todas las operaciones o ninguna (rollback); el tipo de retorno de una derived query cambia su comportamiento

**Errores a recordar:** `Boolean deleteByWebsite` → con 2+ auditorías `IncorrectResultSizeDataAccessException` (usar `void`/`int`/`long`); los mocks no detectan errores del repositorio (eso es `@DataJpaTest`); `er.getMessage()` al cliente filtra SQL; el botón verde del IDE no tiene las variables de la terminal

**Siguiente:** PostgreSQL con Docker Compose + Flyway
