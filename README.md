# Gestion des stages et du suivi des étudiants

Student project: an application to manage internships and follow the students.

- **Administrator**: students, teachers, companies, internships and statistics.
- **Teacher**: assigned students, meetings, observations, validation of the steps.
- **Student**: own internship, progress, deliverables, observations of the teacher.

The three spaces exist twice: with Thymeleaf (pages made by Spring Boot) and with Angular (which uses the REST API).

Technologies: Java 17, Spring Boot 3.5.5, MySQL 8.4, Angular 22, Bootstrap 5.3.3, Docker.

## Requirements

- With Docker: Git and Docker Desktop.
- Without Docker: also Java 17 and Node.js 24. MySQL still runs in Docker.
- Ports 3306, 8080 and 4200 must be free.

The commands are for PowerShell on Windows.

## 1. Get the project and write the secrets

```powershell
git clone https://github.com/AlaaMESFAR/Mini-projet-Spring-Boot.git
cd Mini-projet-Spring-Boot
Copy-Item .env.example .env
notepad .env
```

Replace the three values:

| Name | Value |
|---|---|
| `MYSQL_ROOT_PASSWORD` | the password of MySQL, chosen before the first start |
| `ADMIN_PASSWORD` | the password of the first administrator |
| `JWT_SECRET` | at least 32 random characters |

Use only letters and digits. The application does not start if `JWT_SECRET` is too short.

## 2. Start with Docker

```powershell
docker compose up -d --build --wait
```

The first start takes several minutes. Then open the [addresses](#addresses) below.

If something fails, read the messages of the backend: `docker compose logs backend`

To stop, and start again later:

```powershell
docker compose stop
docker compose start
```

The data stays in a Docker volume. **Never add `-v` to `docker compose down`: it deletes all the data.**

## 3. Start without Docker

Do step 1 first. If the application already runs in Docker, free its ports: `docker compose stop backend frontend`

MySQL, from the project root:

```powershell
docker compose up -d --wait db
```

Backend, in a second terminal:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Angular, in a third terminal:

```powershell
cd frontend
npm.cmd ci
npm.cmd start
```

## Addresses

| Address | Content |
|---|---|
| http://localhost:8080 | Thymeleaf pages |
| http://localhost:4200 | Angular pages |
| http://localhost:8080/api | REST API, described in [docs/API.md](docs/API.md) |

Log in with the username `admin` and your `ADMIN_PASSWORD`. The administrator then creates the accounts of the teachers and the students.

## Demo data

`demo/donnees-demo.ps1` creates 3 teachers, 8 students, 4 companies and 6 internships with the REST API. All the names are invented.

The demo runs in a second Docker project, `stages-demo`, with its own volume `stages-demo_db_data`. The real data is in another volume, `mini-projet_db_data` if the folder is called `mini-projet`: the demo never opens it.

**Start.** Stop the real application first, because both use the same ports:

```powershell
docker compose stop
docker compose -p stages-demo up -d --build --wait
powershell -ExecutionPolicy Bypass -File demo\donnees-demo.ps1
```

The script asks for the `ADMIN_PASSWORD` of `.env`, then for a new password, twice. This password is given to all the demo teachers and students. The script writes it nowhere, and refuses to run if the demo is not started or already contains data.

**Reset**, to get an empty demo. Then do the start again:

```powershell
docker compose -p stages-demo down
docker volume rm stages-demo_db_data
```

**Stop**, and go back to the real application:

```powershell
docker compose -p stages-demo stop
docker compose up -d --wait
```

## Run the tests

The backend tests need MySQL (`docker compose up -d --wait db`). They use a separate database, `gestion_stages_test`.

```powershell
cd backend
.\mvnw.cmd test
```

```powershell
cd frontend
npm.cmd ci
npm.cmd test -- --watch=false
```
