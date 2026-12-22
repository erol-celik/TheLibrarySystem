# The Library System (BookHub)

**English** · [Türkçe](README.tr.md)

A full-stack library management platform where users can rent, buy, sell, and donate books, leave reviews, and manage an in-app wallet. Librarians and admins get dedicated dashboards for moderating content, tracking donations, and viewing platform statistics.

![Reader home page](docs/images/home.jpg)

| Wallet | Admin panel |
|---|---|
| ![Wallet page](docs/images/wallet.png) | ![Admin dashboard](docs/images/admin.png) |

## Tech Stack

**Backend**
- Java 21, Spring Boot 3.4 (Web, Data JPA, Security, Validation)
- MySQL 8
- JWT-based authentication (`jjwt`)
- Maven

**Frontend**
- React + TypeScript, built with Vite
- React Router
- Radix UI primitives + Tailwind (via `class-variance-authority`, `tailwind-merge`)
- Axios, React Hook Form, Recharts

**Infrastructure**
- Docker Compose (MySQL + backend + frontend containers)

## Project Structure

```
TheLibrarySystem/
├── backend/         # Spring Boot REST API
├── frontend/        # React + Vite single-page app
├── mock.py          # Generates the seed data (backend/src/main/resources/data.sql)
├── .env.example     # Template for required environment variables (copy to .env)
└── docker-compose.yml
```

## Prerequisites

- Java 21+ and Maven (or the included `mvnw` wrapper)
- Node.js 22+ and npm
- Docker and Docker Compose (for the containerized setup)

## Getting Started

### 1. Configure secrets

```bash
git clone https://github.com/erol-celik/TheLibrarySystem.git
cd TheLibrarySystem
```

Copy `.env.example` to `.env` and fill in `DB_PASSWORD` and `JWT_SECRET` with your own values:

```bash
cp .env.example .env
```

These are read as environment variables by both `docker-compose.yml` and the backend (`application.properties`) — see [Configuration](#configuration) below.

### 2. Start the app

#### Option A: Docker Compose (recommended)

```bash
docker compose up --build
```

This starts MySQL, the backend API (port `8080`), and the frontend dev server (port `3000`), all using the values from `.env`.

#### Option B: Run services locally

**Backend** (needs a local MySQL 8; the database is created on first start)

```bash
cd backend
export DB_PASSWORD=...  JWT_SECRET=...     # the MySQL root password and your own signing key
export SPRING_DATASOURCE_URL="jdbc:mysql://localhost:3306/library_db_v2?createDatabaseIfNotExist=true&allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC"
./mvnw spring-boot:run                     # Windows: .\mvnw.cmd spring-boot:run
```

In PowerShell set the same variables with `$env:DB_PASSWORD = "..."`. The URL is needed because the default one points to the Docker container.

**Frontend**

```bash
cd frontend
npm install
npm run dev
```

The app will be available at `http://localhost:3000`.

## Available Scripts (frontend)

| Command | Description |
|---|---|
| `npm run dev` | Start the Vite dev server |
| `npm run build` | Production build |
| `npm run lint` | Run ESLint |
| `npm run preview` | Preview the production build locally |

## Tests

```bash
cd backend
./mvnw test        # needs the same variables and a running MySQL
```

## Configuration

`DB_PASSWORD` and `JWT_SECRET` are read from the environment by both `docker-compose.yml` and `application.properties`. Docker Compose takes them from `.env`, which is not committed; see `.env.example`.

## License

All rights reserved.
