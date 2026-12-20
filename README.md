# CloudWatch Lite

A small server monitoring system: it reads **real** CPU, memory, disk and uptime values from the machine it runs on (via [OSHI](https://github.com/oshi/oshi)), stores history in MySQL, raises alerts when configurable thresholds are crossed, and shows everything on a live dashboard that refreshes every 3 seconds.

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 3.5, Spring Data JPA, Maven Wrapper |
| System metrics | OSHI 7.9 |
| Database | MySQL 8 |
| Frontend | React 19, Vite, React Router, Recharts |

```
cloudwatch-lite/
├── backend/                Spring Boot API + collector
│   └── src/main/java/com/cloudwatchlite/
│       ├── controller/     REST endpoints
│       ├── service/        metrics, alerts, thresholds, health rules
│       ├── collector/      OSHI metric collection
│       ├── repository/     Spring Data repositories (MySQL)
│       ├── entity/         JPA entities + enums
│       ├── dto/            API request/response records
│       ├── config/         typed settings, CORS
│       ├── scheduler/      3-second collection + retention cleanup
│       └── exception/      error handling (one JSON error shape)
├── frontend/               React dashboard
│   └── src/{components,pages,api,hooks,styles,utils}
├── database/               init.sql (database + user), schema.sql (reference)
├── docker-compose.yml      optional MySQL in Docker
└── .env.example            backend configuration template
```

## How it works

1. Every 3 s (`cloudwatch.sampling.interval-ms`) the scheduler asks OSHI for CPU load, memory, disk usage of the system drive and uptime.
2. The latest reading is kept in memory for the live dashboard and a row is written to `metric_samples`.
3. For each resource the reading is compared with its thresholds (stored in `alert_thresholds`, seeded from `application.yml`). Crossing a limit **opens** an alert; dropping back below it **resolves** it. Moving between warning and critical replaces the alert. One alert per episode, no spam every 3 s.
4. Overall server health is the worst of the three resources: Healthy, Warning or Critical.
5. History is averaged inside MySQL into at most ~300 chart points. Samples older than 7 days are deleted nightly.

## Prerequisites (Windows 10/11)

| Tool | Version | Check with |
|---|---|---|
| JDK | 21 (e.g. Temurin) | `java -version` |
| Node.js | 22 LTS (20.19 or newer) | `node -v` |
| MySQL | 8.x | `mysql --version` |

Maven does **not** need to be installed: `mvnw.cmd` downloads it on first run (needs internet access).

## Setup on Windows (PowerShell)

### 1. Create the database

Edit `database\init.sql` and replace `change-me` with a password of your choice, then run it as the MySQL admin:

```powershell
mysql -u root -p < database\init.sql
```

No MySQL installed? Use Docker instead: put `DB_PASSWORD` in `.env` (step 2) and run `docker compose up -d`.

### 2. Configure the backend

```powershell
Copy-Item .env.example .env
notepad .env        # set DB_PASSWORD to the same password as in init.sql
```

`.env` is git-ignored. Alternatively set real environment variables (`$env:DB_PASSWORD = "..."`).

### 3. Run the backend (port 8080)

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Check it: <http://localhost:8080/api/health> and <http://localhost:8080/api/metrics/current>.
Tables are created automatically on first start.

### 4. Run the frontend (port 5173)

In a second PowerShell window:

```powershell
cd frontend
npm install
npm run dev
```

Open <http://localhost:5173>. In development Vite forwards `/api` to `http://localhost:8080`, so no CORS setup is needed.

### Tests and production build

```powershell
cd backend;  .\mvnw.cmd test        # backend unit tests (uses real OSHI, no database needed)
cd frontend; npm test               # frontend tests
cd frontend; npm run build          # static files in frontend\dist
```

## API

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/health` | Health of the service itself: database + collector (503 if the DB is down) |
| GET | `/api/metrics/current` | Latest CPU/memory/disk/uptime, per-resource status, overall server health |
| GET | `/api/metrics/history?minutes=60` | Averaged history, `minutes` 1 to 10080 |
| GET | `/api/alerts?status=all\|active\|resolved&limit=20` | Alerts, newest first, plus the active count |
| GET | `/api/thresholds` | Warning/critical limits per resource |
| PUT | `/api/thresholds/{CPU\|MEMORY\|DISK}` | Body: `{"warningPercent":70,"criticalPercent":90,"enabled":true}` |

Errors always look like `{"timestamp","status","error","message","path","details":[]}`.

## Configuration

Set in `.env` or the environment (defaults in `backend/src/main/resources/application.yml`):

| Variable | Default | Meaning |
|---|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/cloudwatch_lite?...` | JDBC URL |
| `DB_USERNAME` | `cloudwatch` | MySQL user |
| `DB_PASSWORD` | *(none, required)* | MySQL password |
| `SERVER_PORT` | `8080` | API port |
| `CLOUDWATCH_COLLECTION_INTERVAL_MS` | `3000` | Sampling interval |
| `CLOUDWATCH_RETENTION_DAYS` | `7` | How long history is kept |
| `CLOUDWATCH_DISK_MOUNT` | *(system drive)* | Drive to monitor, e.g. `D:\` |
| `CLOUDWATCH_CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | Only needed when the browser calls the API directly |

Default thresholds (CPU 70/90, memory 75/90, disk 80/95) are copied into MySQL on first start. Change them afterwards on the **Settings** page.

## Verification status (what was actually tested)

Built and tested in a Linux sandbox without access to Maven Central, so the full Spring Boot application could **not** be started there.

| Area | Status |
|---|---|
| OSHI collector (CPU, RAM, disk, uptime) | Tested: 3 integration tests against the real machine, real OSHI 7.9.0 |
| Alert, health, bucketing, validation logic | Tested: 17 JUnit 5 tests (20 backend tests in total, all passing) |
| MySQL 8.0.46 scripts and SQL | Tested on a real MySQL 8: `init.sql`, `schema.sql`, the history bucketing query and the retention delete |
| Frontend | Tested: 28 Vitest tests pass, production build succeeds |
| UI in a real browser | Checked with headless Firefox (desktop, tablet, mobile) against a throwaway server built from the project's real collector and evaluator classes |
| Spring wiring (controllers, JPA entities and repositories, scheduler, exception handler, config import) | **Not run.** Compiled only against hand-written stubs of the Spring/JPA API, so a first `mvnw.cmd spring-boot:run` on your machine is the real test |
| `mvnw` (Linux/macOS) | Download-and-run logic tested with a stand-in archive |
| `mvnw.cmd` + `bootstrap.ps1` (Windows) | **Not run** (no Windows/PowerShell available) |
| `docker-compose.yml` | **Not run** |

If the backend fails on first start, the error message will normally point at the cause (wrong DB password, MySQL not running, port in use). Please send me the log and I will fix it.

## Implemented

CPU, RAM, disk, uptime from OSHI; overall health; configurable thresholds (database + UI); alert open/escalate/resolve; MySQL history with retention cleanup; live dashboard (3 s refresh), history charts (15 min to 24 h), alerts page, settings page, responsive layout (sidebar, icon rail, bottom tabs); structured API errors; Windows run instructions.

## Not implemented (ideas for later)

- Authentication or user accounts: the API is open, run it on a trusted network only.
- Notifications (email, Slack, webhook) when an alert opens.
- Monitoring several servers: one backend instance monitors the machine it runs on.
- Per-disk or per-process views, network and load-average metrics.
- Database migrations (Flyway): tables are managed by Hibernate `ddl-auto=update`.
- Spring integration tests (MockMvc, Testcontainers) and end-to-end browser tests.
- Alert acknowledgement, alert dampening (for example "above 90% for 1 minute").
- Code-splitting: the frontend bundle is about 690 kB because of Recharts.
