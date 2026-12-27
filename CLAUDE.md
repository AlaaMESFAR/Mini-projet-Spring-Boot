# Gestion des stages

Spring Boot backend (Thymeleaf + REST) and Angular frontend. Student project.
Full plan, API and business rules: [docs/PLAN.md](docs/PLAN.md). Read it before each step.

## Architecture rules

- Each layer calls only the next one: controller → service → repository.
- No business logic in controllers. Business and access rules live in the services.
- Thymeleaf and REST controllers use the same services.
- Services receive and return entities. DTOs are used only by REST controllers.
- Services are an interface plus an implementation: `IStageService`, `StageServiceImpl`.
- An API error is always JSON, never HTML.
- Secrets come from `.env`, which is never committed.

## Style

- Follow the ateliers in `../ateliers` (read only, never modify them).
- Simple code, clear names, short methods. The student must be able to explain every line.
- Comment only where the reason is not obvious.
- No new library, pattern or feature without asking first.

## Way of working

- One step at a time. Stop after each step and wait for "next".
- One branch per step: commit, merge into `main` with `git merge --no-ff`, then push `main` and the branch. Only step 15 uses a Pull Request, merged by the user on GitHub.
- Before each commit, show `git status` and confirm that `.env` is not in the list.
- Commit with the user's own Git identity. Ask before pushing. Never force push.

## Commands

- Start everything in Docker, from the project root: `docker compose up -d --build --wait`
- Start MySQL only, from the project root: `docker compose up -d --wait db`
- Never run `docker compose down -v`: it deletes the data
- Test, from `backend/`: `.\mvnw.cmd test`
- Run, from `backend/`: `.\mvnw.cmd spring-boot:run`
- Angular, from `frontend/`: `npm.cmd ci` (first time), `npm.cmd start`, `npm.cmd test -- --watch=false`, `npm.cmd run build`
