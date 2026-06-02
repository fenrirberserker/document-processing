# Document Processing System

> _Async file processor and data summary._

---

## 1. Overview

_File processing system that reads files from a specific path, ingests, process in async mode, logs and extract summary information._

---

## 2. Approach & Design Decisions

### 2.1 Architecture
_This is a project that uses the following tech stack:_
- Springboot as the main framework that handles features like DI, Component lifecycle, etc. out of the box
- Java 21: This provides support for virtual threads and records for DTOs
- Lombok for ease of logging, defining class methods
- Gradle for dependency management
- Spring WebFlux to handle the request as async, nonblocking, providing base methods for subscribe and react to events
- Netty as the native async server that handles requests on a non blocking architecture
- MongoDB a non relational db that can hold unstructured json-like data, good for logging or json structures

### 2.2 Reactive Pipeline

1. Lists files via FileService.ingest(folderPath) and persists an initial Process (status RUNNING).
2. Returns the initial record to the caller immediately, while a background subscription does the work.
3. The background Flux iterates files, runs each summary.merge(path) on a virtual-thread scheduler, then persist(...) writes a fresh progress + results snapshot to Mongo after every file.
4. On completion → complete(processId) sets COMPLETED. On error → fail(processId, …) sets FAILED. On POST /process/stop → the stored Disposable is disposed and status flips to STOPPED.

---

## 3. Installation & Usage

### Prerequisites
- JDK 21
- Docker (for the bundled MongoDB container)
- Gradle wrapper (included)

### Run
```bash
./gradlew bootRun
```
Spring Boot's docker-compose integration starts MongoDB from `compose.yaml` on startup. The API listens on `http://localhost:8080`.

### Configuration

`src/main/resources/application.yaml`:

```yaml
spring:
  application:
    name: DocumentProcessing
  data:
    mongodb:
      host: localhost
      port: 27017
      database: mydatabase
      username: root
      password: secret
      authentication-database: admin
  jackson:
    property-naming-strategy: SNAKE_CASE

config:
  file:
    path: data/files
  summary:
    freq-cap: 5
```

Values explained:

- `spring.application.name` — logical name of the Spring Boot app; used in logs and metrics.
- `spring.data.mongodb.host` / `port` — address of the MongoDB server. Defaults match the container started by `compose.yaml`.
- `spring.data.mongodb.database` — database used to store `Process` and `ActivityLog` documents.
- `spring.data.mongodb.username` / `password` — credentials for the Mongo user. Must match the credentials defined in `compose.yaml`.
- `spring.data.mongodb.authentication-database` — the DB where the user is registered (`admin` for the bundled container).
- `spring.jackson.property-naming-strategy: SNAKE_CASE` — serializes/deserializes JSON in `snake_case` while keeping Java fields in camelCase. Clients must send and expect snake_case.
- `config.file.path` — folder scanned by `FileService.ingest`. Resolved **relative to the working directory** when the app starts. Every regular file in this folder is processed.
- `config.summary.freq-cap` — maximum number of top-frequency words returned in `Results.mostFrequentWords` by `SummaryService.toSummary()`.

### Endpoints

- `POST /process/start` — start a new processing job.
- `POST /process/stop/{processId}` — stop a running job.
- `GET /process/status/{processId}` — get current status + progress.
- `GET /process/results/{processId}` — get aggregated results.
- `GET /process/list` — list all jobs.

### Quick test
```bash
curl -X POST http://localhost:8080/process/start
curl http://localhost:8080/process/status/<processId>
```

See `doc/API_DOCS.md` and `doc/document-processing.postman_collection.json` for full request/response details.

### Run tests
```bash
./gradlew test
```

---

## 5. Key Findings & Technical Considerations

- **JDK 21 is mandatory.** The reactive pipeline schedules work on a virtual-thread-per-task executor (`Executors.newVirtualThreadPerTaskExecutor()`); older JDKs will not compile or run.
- **Docker must be running before `./gradlew bootRun`.** The Spring Boot docker-compose plugin starts MongoDB from `compose.yaml`. Without Docker, the app fails to connect to Mongo on startup.
- **Required free ports.** `8080` (API) and `27017` (MongoDB). Both must be available on the host.
- **Mongo credentials are hardcoded** in `application.yaml` (`root` / `secret`, database `mydatabase`, auth DB `admin`). These match the `compose.yaml` container; change both together if customized.
- **Input folder must exist and contain readable `.txt` files.** `config.file.path` defaults to `data/files` and is **resolved relative to the working directory** (the project root when launched via `./gradlew bootRun`). Sample files are provided under `data/files/`.
- **Fire-and-forget background work.** `POST /process/start` returns immediately with the initial `Process` record while file processing continues asynchronously. Clients must poll `/process/status/{processId}` to observe progress; results are persisted snapshot-by-snapshot, not pushed.
- **In-memory state is not durable.** The `Disposable` subscriptions and `SystemState` references live in `ConcurrentHashMap`s on the JVM. A restart drops them — jobs persisted as `RUNNING` in Mongo will no longer be controllable and will not resume.
- **Stop is best-effort.** `POST /process/stop` disposes the reactive subscription; an in-flight file read may still finish before cancellation propagates.
- **JSON contract is `snake_case`.** Configured globally via `spring.jackson.property-naming-strategy: SNAKE_CASE`; clients must use snake_case field names.
- **Blocking file I/O is offloaded.** `FileService.ingest` uses `Schedulers.boundedElastic()` and `SummaryService.merge` runs on the virtual-thread scheduler, keeping the Netty event loop free.

---

## 6. AI Usage

**The logic and code of this project were defined by the user.** Claude Code (Anthropic, Claude Opus 4.6) was used as an assistant to execute changes explicitly directed by the user.

How the AI was used:
- Translated the user's intent into boilerplate where the structure was already decided (controllers, repositories, exception classes, test skeletons).
- Drafted documentation (this README, API docs) following the user's outline and feedback.
- Generated the sample text files under `data/files/` on request.

What the user owned end-to-end:
- All architectural and design decisions: package layout, domain model, endpoint contract, reactive pipeline shape, persistence model.
- The behavior of `ProcessService`, `SummaryService`, `FileService`, and every business rule.
- Configuration values in `application.yaml` and `compose.yaml`.

The assistant did not introduce features, endpoints, or logic that were not explicitly requested by the user.
