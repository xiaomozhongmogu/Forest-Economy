# Repository Guidelines

## Project Structure & Module Organization
- Root Maven project in `forest-project` (Java 21, Spring Boot).
- Source code under `forest-project/src/main/java/edu/scau/forestproject`:
  - `controller/`, `service/`, `mapper/` (MyBatis), `pojo/`, `utils/`, `filter/`.
- Resources in `forest-project/src/main/resources` (e.g., `application.yml`).
- Tests belong in `forest-project/src/test/java`, mirroring the main package.
- Entry point: `edu.scau.forestproject.ForestProjectApplication`.

## Build, Test, and Development Commands
- `mvn clean package` — compile and build the JAR into `target/`.
- `mvn spring-boot:run` — run the app locally with the active profile.
- `mvn test` — run unit/integration tests.
- Requirements: Java 21, local MySQL (default URL `jdbc:mysql://localhost:3306/forest-economy`).

## Coding Style & Naming Conventions
- Java style with 4‑space indentation, 120‑column soft limit.
- Packages: lowercase; Classes: PascalCase; methods/fields: camelCase.
- Suffixes: `*Controller`, `*Service`, `*Mapper`; DTOs/POJOs in `pojo/`.
- Prefer Lombok (`@Getter`, `@Setter`, `@Builder`) where already used.
- Keep controllers thin; move business logic to services; mappers only access DB.

## Testing Guidelines
- Framework: JUnit 5 with Spring Boot Test; MyBatis test support present.
- Place tests in `src/test/java` with names like `XxxServiceTest`.
- Use `@SpringBootTest` for slice/integration tests; prefer mocking for unit tests.
- Run `mvn test`; aim for meaningful coverage of controllers/services and mappers.

## Commit & Pull Request Guidelines
- Commits: imperative, scoped messages, e.g., `controller: add login endpoint`.
- Keep changes focused; include why + what changed in body.
- PRs: clear description, linked issues, steps to test (curl examples or request/response), and screenshots/logs when relevant.

## Security & Configuration Tips
- Do not commit secrets. Move credentials/API keys from `application.yml` to env vars or profile overrides.
  - Examples: `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `LANGCHAIN4J_OPEN_AI_CHAT_MODEL_API_KEY`.
- Use `application-local.yml` (git‑ignored) for developer settings; document required vars in the PR.
