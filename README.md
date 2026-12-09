# Selenium Grid Cross-Browser Testing

Test automation framework using Selenium Grid, Docker Compose and TestNG.

## Technologies

- Java 11
- Maven
- Selenium WebDriver
- Selenium Grid
- Docker
- Docker Compose
- TestNG

## Project Structure

```text
src/test/java/
├── parallelTest/
│   └── SeleniumTest.java

testNG.xml
docker-compose.yml
pom.xml
```

## Features

- Cross-browser testing
- Parallel execution
- Selenium Grid support
- Dockerized test environment

## Supported Browsers

- Chrome
- Firefox
- Edge

## Start Selenium Grid

```bash
docker compose up -d
```

Grid UI:

```text
http://localhost:4444/ui
```

## Run Tests

```bash
mvn clean test
```

## Test Scenario

1. Open Google
2. Open Ace Online Shoe Portal
3. Login with test credentials
4. Verify selected shoe type
5. Close browser session

## Author

Davit