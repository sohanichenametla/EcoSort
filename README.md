# EcoSort — Sort Smart. Live Green.

EcoSort is a local full-stack waste segregation assistant. It includes a React/Vite dashboard and a Spring Boot REST API backed by MySQL.

## Important: classification and AI integration

The inspected workspace contained role-prompt Markdown files in `../ai_agents/`, but no Java AI-agent source code, agent methods, model provider, or credentials. EcoSort does **not** claim to provide AI classification. It currently uses a small, explicit rules-based classifier and asks for more details when the item is unknown or ambiguous.

The backend exposes a `WasteClassificationAgent` integration interface. When the real Java agent source is available, implement and register that interface; a valid agent result will be used first, and the rules-based classifier will remain the disclosed fallback. No simulated AI response or confidence score is generated.

## Requirements

- Java 17+
- Maven 3.9+
- Node.js 20+ and npm
- MySQL 8+

## 1. Configure MySQL

Create a database and a local user (or use an existing development database):

```sql
CREATE DATABASE ecosort CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'ecosort'@'localhost' IDENTIFIED BY 'change-this-password';
GRANT ALL PRIVILEGES ON ecosort.* TO 'ecosort'@'localhost';
```

Set connection variables in the terminal that will run the backend:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/ecosort?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME = "ecosort"
$env:DB_PASSWORD = "change-this-password"
```

The backend creates/updates tables using Hibernate for local development. Use managed migrations and set `spring.jpa.hibernate.ddl-auto=validate` before deploying to production.

## 2. Run the backend

From `EcoSort\backend`:

```powershell
mvn spring-boot:run
```

The API listens at `http://localhost:8080`. Useful endpoints:

- `POST /api/waste/classify` — classify and persist an item
- `GET /api/waste/history?q=&category=` — search/filter saved items
- `GET /api/waste/stats` — stored category counts
- `GET /api/waste/analytics?period=7d|30d|12m` — chart data
- `GET /api/waste/categories` — category descriptions and counts
- `GET /api/waste/guide` — disposal guide
- `DELETE /api/waste/{id}` — delete a saved classification

Classification request:

```json
{ "itemName": "banana peel" }
```

An unrecognized or ambiguous item returns HTTP `422` with a clarification message instead of guessing.

## 3. Run the frontend

From `EcoSort\frontend`:

```powershell
npm install
npm run dev
```

Open the Vite URL shown in the terminal (normally `http://localhost:5173`). Set `VITE_API_URL` if the backend API is hosted somewhere other than `http://localhost:8080/api`.

## Verification

Backend tests:

```powershell
cd backend
mvn test
```

The automated API tests use an in-memory H2 database in MySQL compatibility mode; the running application still connects to MySQL.

Frontend production build:

```powershell
cd frontend
npm run build
```

## Current limitations

- No real AI agent implementation was present in the inspected workspace; add it by implementing `WasteClassificationAgent`.
- Disposal recommendations are general guidance, not jurisdiction-specific. Check local municipal instructions, especially for hazardous waste.
- Authentication and multi-user data isolation are not included; run only in a trusted local/development environment until those are added.
