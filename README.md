# PetConnect

PetConnect is a web application for connecting pet owners with pet sitters. It provides account registration and login, pet profiles, sitter profiles and search, service listings, and appointment management.

## Features

- Register and sign in as a pet owner or pet sitter.
- Manage pet and user profile information, including profile photos.
- Create and manage pet-sitter profiles and browse available sitters and services.
- Request, track, and manage appointments.
- Use role-protected REST endpoints secured with stateless JWT authentication.
- Browse the application through its static HTML, CSS, and JavaScript interface.

## Technology

- Java 17 and Spring Boot 3.4.5
- Spring Web, Spring Security, Spring Data JPA, and Bean Validation
- H2 database, persisted locally in `./data/petconnectdb`
- Maven (Maven Wrapper included)
- Cucumber, JUnit Platform, Selenium, and WebDriverManager for browser acceptance tests

## Requirements

- Java 17 or newer
- A Chromium-based browser for the Selenium/Cucumber acceptance tests

The Maven Wrapper downloads and uses the Maven version configured for the project, so a separate Maven installation is not required.

## Run locally

Clone the repository and change into the project directory. Then start the Spring Boot application:

```bash
# macOS / Linux
./mvnw spring-boot:run

# Windows PowerShell
.\mvnw.cmd spring-boot:run
```

By default, the application listens on `http://localhost:8080`. Open the login page at [http://localhost:8080/html/login.html](http://localhost:8080/html/login.html). The H2 console is available at [http://localhost:8080/h2-console](http://localhost:8080/h2-console) during local development.

The application creates a local H2 database under `data/` on first startup. The default datasource settings are in `src/main/resources/application.properties`.

## Authentication and local admin account

The application initializes an administrator account if one does not already exist:

| Email | Password |
| --- | --- |
| `admin@petconnect.com` | `Admin@123` |

This account is intended for local development. Change or remove the seeded credentials before deploying the application in any shared or production environment. Set a private JWT signing secret with the `JWT_SECRET` environment variable; the configured fallback is for local development only.

## Tests

Run the test suite with:

```bash
# macOS / Linux
./mvnw test

# Windows PowerShell
.\mvnw.cmd test
```

The Cucumber scenarios are under `src/test/resources/features`. The acceptance-test hooks start and stop a Selenium WebDriver for each scenario; WebDriverManager may download a compatible driver if one is not already available.

## Project layout

```text
src/main/java/com/PetConnect/          Spring Boot application, API, domain, and security
src/main/resources/static/             HTML, CSS, JavaScript, and image assets
src/main/resources/application.properties
                                       Application and H2 database configuration
src/test/java/com/PetConnect/          Cucumber steps, page objects, hooks, and runner
src/test/resources/features/           Gherkin acceptance scenarios
data/                                  Local file-backed H2 database (created at runtime)
```

## Main API areas

- `/auth/**` — login, logout, and account registration
- `/users/**` — user information and profile data
- `/pets/**` — pet profiles
- `/petowners/**` and `/petsitters/**` — owner and sitter profiles
- `/services/**` — service listings and administrator service management
- `/appointments/**` — appointment requests and status management

Protected endpoints require a bearer token returned by the login endpoint. Public endpoints include registration, login, the service listing, and static web resources.
