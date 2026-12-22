# Flagstone

A feature flag service for teams: turn application features on or off from a dashboard, without redeploying.

> **Status:** early development. The API and web app are connected; the features below are planned.

## Planned features

- User accounts and login
- Projects with feature flags that can be switched on and off
- An API that applications call to read their flags, secured with API keys
- An audit log of who changed what

## Tech stack

- **API:** Java 21, Spring Boot 4, Maven
- **Web:** React 19, TypeScript, Vite

## Running locally

You need Java 21 and Node.js 26.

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

| Folder          | Command                | What it does         |
| --------------- | ---------------------- | -------------------- |
| `flagstone-api` | `./mvnw test`          | Runs the API tests   |
| `flagstone-web` | `npm run build`        | Type-checks, builds  |
| `flagstone-web` | `npm run lint`         | Lints the code       |
| `flagstone-web` | `npm run format:check` | Checks formatting    |
