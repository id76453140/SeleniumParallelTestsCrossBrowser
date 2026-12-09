# Selenium Parallel Cross-Browser Tests

Cross-browser UI tests written with **Java, Selenium 4 and TestNG**. The same test runs in **Chrome, Firefox and Edge in parallel** against a **Selenium Grid** that is started with Docker Compose. The whole run is containerized, so it works the same on a laptop and in a **Jenkins** pipeline.

## How it works

```
 ┌────────────────────┐        ┌──────────────┐        ┌─────────────────┐
 │ tests container    │  HTTP  │ selenium-hub │ ─────► │ node-chrome     │
 │ (Maven + TestNG)   │ ─────► │   :4444      │ ─────► │ node-firefox    │
 └────────────────────┘        └──────────────┘ ─────► │ node-edge       │
                                                       └─────────────────┘
```

- `testNG.xml` defines three `<test>` blocks (Chrome, Firefox, Edge) with `parallel="tests"`, so they run at the same time.
- `SeleniumTest` creates a `RemoteWebDriver` per thread (`ThreadLocal`) and connects to the Grid URL passed in `-Dhub.url`.
- The Docker entrypoint waits until all Grid nodes are registered, then runs `mvn test`.
- On failure the test saves a screenshot to `target/screenshots/`.

## Tech stack

Java 11+ (Docker image uses JDK 17), Maven, Selenium 4.54.0, TestNG, Docker / Docker Compose, Selenium Grid, Jenkins.

## Project structure

```
.
├── Dockerfile                 # Maven + JDK image that runs the tests
├── docker-compose.yml         # Grid (hub + chrome/firefox/edge nodes) + tests service
├── docker-entrypoint.sh       # waits for the Grid, then runs mvn test
├── run-tests.sh               # one-command local run (build, run, collect reports, clean up)
├── Jenkinsfile                # CI pipeline
├── pom.xml
├── testNG.xml                 # parallel suite definition
└── src/test/java/parallelTest/SeleniumTest.java
```

## Prerequisites

- Docker Desktop (Linux containers) with `docker compose`
- For running without the tests container: JDK 11+ and Maven 3.9+

Note: the Edge node image is available for **amd64 only**.

## Run locally

### Everything in Docker (recommended)

```bash
./run-tests.sh
```

The script builds the test image, starts the Grid, runs the tests, copies `target/` to your machine and removes all containers.

Or manually:

```bash
docker compose build tests
docker compose up -d selenium-hub chrome firefox edge
docker compose run --rm tests
docker compose down -v
```

### Grid in Docker, tests on your machine

```bash
docker compose up -d selenium-hub chrome firefox edge
mvn test                                   # uses http://localhost:4444 by default
# mvn test -Dhub.url=http://localhost:4444 # explicit Grid URL
docker compose down -v
```

While the Grid is running, its UI is available at <http://localhost:4444>.

## Configuration

| Name | Where | Default | Description |
|---|---|---|---|
| `hub.url` | `-Dhub.url=...` (Maven) | `http://localhost:4444` | Selenium Grid URL used by the tests |
| `HUB_URL` | env var (tests container) | `http://selenium-hub:4444` | Grid URL inside the Docker network |
| `EXPECTED_NODES` | env var (tests container) | `3` | Number of Grid nodes to wait for before starting |
| `SELENIUM_VERSION` | `.env` / env var | `latest` | Tag of the `selenium/*` images; pin it to match `selenium-java` |

## Reports

After a run, results are in:

- `target/surefire-reports/` — JUnit XML and TestNG HTML reports (open `emailable-report.html`)
- `target/screenshots/` — screenshots of failed tests, one per browser

## Jenkins

The `Jenkinsfile` runs these stages: checkout → build test image → start Grid → run tests. It always collects JUnit results and archives reports and screenshots, then tears the containers down.

Setup:

1. Create a **Pipeline** job, choose *Pipeline script from SCM*, set the repository URL, branch `*/master` and script path `Jenkinsfile`.
2. The Jenkins agent needs Docker with `docker compose` available to the user that runs Jenkins.
3. Optional trigger: *Poll SCM* (`H/5 * * * *`), or a GitHub webhook if Jenkins is reachable from the internet.

## Troubleshooting

| Problem | Fix |
|---|---|
| `Bind for 0.0.0.0:4444 failed: port is already allocated` | Another Grid or process uses the port. Run `docker ps -a`, remove old selenium containers (`docker rm -f <name>`) or change the host port in `docker-compose.yml` (`"4455:4444"`). |
| Tests do not pick up code changes | The test image must be rebuilt: `docker compose build tests` (`run-tests.sh` does this). |
| `docker-entrypoint.sh: not found` / `bad interpreter` | Windows line endings (CRLF) in the script. The Dockerfile strips them; also keep `*.sh text eol=lf` in `.gitattributes`. |
| `Grid is not ready after 120s` | Nodes did not register. Check `docker compose logs selenium-hub chrome`. |
| Git Bash rewrites paths like `/apps/qa/target` | Set `MSYS_NO_PATHCONV=1` (already done in `run-tests.sh`). |
| Element "not visible" for the menu toggle | The hamburger checkbox is invisible by design, so the test waits for its presence, not visibility. |
