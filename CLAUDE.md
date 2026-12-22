# Flagstone

Feature flag service. `flagstone-api` is Spring Boot, `flagstone-web` is React + TypeScript.

## Code style

- Write the least code that solves the problem and is still easy to follow.
- Prefer clear names and small functions over clever code.
- Comment only when the reason isn't obvious from the code, in one line.
- Don't add abstractions, options or error handling for cases that don't exist yet.
- Use what the framework already provides before writing your own.
- Delete unused code. Don't comment it out.
- Match the style of the surrounding code.

## Working

- Read the relevant code before changing it.
- Change only what the task needs. Suggest other improvements instead of making them.
- If a request is ambiguous in a way that changes the result, ask first.
- Fix the cause of a bug, not the symptom.
- Ask before adding a dependency.
- Never weaken or skip a test to make it pass.
- Run the checks below before calling work done, and report any failures.
- Don't commit or push unless asked.
- Never commit secrets. Local ones go in `.env`.

## API

- Organize packages by feature (`auth`, `user`), not by layer.
- Use constructor injection, and records for requests and responses.
- Put every class and record in its own file.
- Never return entities from controllers.
- Change the schema with a new Flyway migration. Never edit one that has been pushed.
- Test behavior through HTTP against real PostgreSQL.

## Web

- Use `const` arrow functions, not `function` declarations.
- Keep API calls in `src/api` and pages in `src/pages`.
- Don't use `any`.

## Checks

- `flagstone-api`: `./mvnw test` (`.\mvnw.cmd test` on Windows, needs Docker running)
- `flagstone-web`: `npm run build`, `npm run lint`, `npm run format:check`
