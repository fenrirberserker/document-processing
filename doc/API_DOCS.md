# API Documentation

Base URL: `http://localhost:8080`

All responses are JSON with `snake_case` field names. Timestamps are ISO-8601 (`Instant`).

## Common response shape

Every endpoint that returns process state uses the same `ProcessResponse`:

```json
{
  "process_id": "uuid-string",
  "status": "RUNNING",
  "progress": {
    "total_files": 10,
    "processed_files": 3,
    "percentage": 30
  },
  "started_at": "2024-01-15T10:30:00Z",
  "estimated_completion": "2024-01-15T10:32:00Z",
  "results": {
    "total_words": 1500,
    "total_lines": 75,
    "most_frequent_words": ["the", "of", "and", "to", "a"],
    "files_processed": ["doc1.txt", "doc2.txt", "doc3.txt"]
  }
}
```

`results` is `null` until the first batch completes.

## States

| Value | Meaning |
|---|---|
| `PENDING` | Created but not started (not currently emitted by `/start`, reserved). |
| `RUNNING` | Pipeline is actively processing batches. |
| `PAUSED` | User-paused. Will resume from the next batch when `/resume` is called. |
| `COMPLETED` | All batches processed successfully. |
| `FAILED` | Terminal error. `results` reflects whatever was accumulated before failure. |
| `STOPPED` | User-stopped. Terminal. |

## Endpoints

### `POST /process/start`

Start a new analysis process over a folder of `.txt` files.

**Request body**

```json
{
  "folder_path": "sample-data",
  "batch_size": 3
}
```

| Field | Type | Constraints |
|---|---|---|
| `folder_path` | string | required, non-blank, must resolve to a directory |
| `batch_size` | integer | required, ≥ 1 |

**Responses**

| Status | Body |
|---|---|
| `202 Accepted` | `ProcessResponse` with `status=RUNNING` and a generated `process_id`. |
| `400 Bad Request` | Validation failure. See *Errors*. |

### `POST /process/stop/{process_id}`

Stop a running or paused process. Terminal.

**Responses**

| Status | Body |
|---|---|
| `200 OK` | `ProcessResponse` with `status=STOPPED`. |
| `404 Not Found` | Unknown `process_id`. |
| `409 Conflict` | Process is already terminal (`COMPLETED`/`FAILED`/`STOPPED`). |

### `POST /process/pause/{process_id}`

Pause a running process. Batches in flight finish; the next batch is held until resume or stop.

**Responses**

| Status | Body |
|---|---|
| `200 OK` | `ProcessResponse` with `status=PAUSED`. |
| `404 Not Found` | Unknown `process_id`. |
| `409 Conflict` | Process is not `RUNNING`. |

### `POST /process/resume/{process_id}`

Resume a paused process.

**Responses**

| Status | Body |
|---|---|
| `200 OK` | `ProcessResponse` with `status=RUNNING`. |
| `404 Not Found` | Unknown `process_id`. |
| `409 Conflict` | Process is not `PAUSED`. |

### `GET /process/status/{process_id}`

Query current state and progress.

**Responses**

| Status | Body |
|---|---|
| `200 OK` | `ProcessResponse`. |
| `404 Not Found` | Unknown `process_id`. |

### `GET /process/list`

List all processes (running, completed, failed, stopped, paused).

**Responses**

| Status | Body |
|---|---|
| `200 OK` | Array of `ProcessResponse`. Empty array if none exist. |

### `GET /process/results/{process_id}`

Convenience endpoint returning the same shape as `/status` — kept distinct so it can be evolved (e.g. a richer results-only response) without breaking `/status` consumers.

**Responses**

| Status | Body |
|---|---|
| `200 OK` | `ProcessResponse`. |
| `404 Not Found` | Unknown `process_id`. |

## Errors

All error responses share this shape:

```json
{
  "timestamp": "2024-01-15T10:30:00.123Z",
  "status": 404,
  "error": "Not Found",
  "message": "Process not found: pid-1",
  "path": "/process/status/pid-1",
  "details": []
}
```

For validation errors, `details` contains one entry per field violation:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Request validation failed",
  "path": "/process/start",
  "details": [
    "folderPath: folderPath must not be blank",
    "batchSize: batchSize must be at least 1"
  ]
}
```

## Examples

Start:

```bash
curl -X POST http://localhost:8080/process/start \
  -H "Content-Type: application/json" \
  -d '{"folder_path": "sample-data", "batch_size": 3}'
```

Poll:

```bash
curl http://localhost:8080/process/status/<process_id>
```

Pause / resume / stop:

```bash
curl -X POST http://localhost:8080/process/pause/<process_id>
curl -X POST http://localhost:8080/process/resume/<process_id>
curl -X POST http://localhost:8080/process/stop/<process_id>
```

Results:

```bash
curl http://localhost:8080/process/results/<process_id>
```

List:

```bash
curl http://localhost:8080/process/list
```
