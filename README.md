# Netflix Clone

Full-stack streaming platform using React, TypeScript, Java 21, Spring Boot, and MySQL.

## Local development

### Backend

Run `infrastructure/mysql/bootstrap.sql` as a MySQL administrator after replacing its placeholder password. Set `SPRING_DATASOURCE_PASSWORD` to that password, and optionally override the URL or username. The default URL targets a local MySQL instance at `127.0.0.1:3306`.

```powershell
cd backend
$env:SPRING_DATASOURCE_PASSWORD = "your-local-database-password"
mvn spring-boot:run
```

The API health endpoint is `http://localhost:8080/api/health`.

### Frontend

```powershell
cd frontend
npm install
npm run dev
```

The Vite development server proxies `/api` requests to the backend at `http://localhost:8080`.
