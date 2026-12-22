# Flagstone

[![CI](https://github.com/rachqv/flagstone/actions/workflows/ci.yml/badge.svg)](https://github.com/rachqv/flagstone/actions/workflows/ci.yml)

A feature flag service for teams: turn application features on or off from a dashboard, without redeploying.

> **Status:** early development. You can sign up, log in and log out; the features below are planned.

## Planned features

- Projects with feature flags that can be switched on and off
- An API that applications call to read their flags, secured with API keys
- An audit log of who changed what

## Tech stack

- **API:** Java 21, Spring Boot 4, Spring Security, Spring Data JPA, Flyway, Maven
- **Database:** PostgreSQL 18
- **Web:** React 19, TypeScript, React Router, Vite
- **Tests:** JUnit and Testcontainers, against a real PostgreSQL

## Running locally

You need Java 21, Node.js 26 and Docker.

Copy `.env.example` to `.env`, set a password in it, then start PostgreSQL:

```sh
docker compose up -d
```

Start the API on http://localhost:8080:

```sh
cd flagstone-api
./mvnw spring-boot:run
```

In a second terminal, start the web app on http://localhost:5173:

```sh
cd flagstone-web
npm install
npm run dev
```

On Windows, use `.\mvnw.cmd` instead of `./mvnw`.

The Vite dev server forwards `/api` requests to the API.

## Checks

| Folder          | Command                | What it does                       |
| --------------- | ---------------------- | ---------------------------------- |
| `flagstone-api` | `./mvnw test`          | Runs the API tests (needs Docker)  |
| `flagstone-web` | `npm run build`        | Type-checks, builds                |
| `flagstone-web` | `npm run lint`         | Lints the code                     |
| `flagstone-web` | `npm run format:check` | Checks formatting                  |
