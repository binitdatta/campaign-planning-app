# AI Campaign Planning Workbench

A Spring Boot 3.5.9 reference app for partner-led campaign planning with Bootstrap 5 dark UI, REST APIs, MySQL persistence, versioned campaign updates, CSV upload processing, what-if controls, and placeholders for the 8K images generated in this chat.

## Stack
- Java 21
- Spring Boot 3.5.9
- Spring MVC + Thymeleaf
- Spring Data JPA
- MySQL 8+
- Apache Commons CSV
- Bootstrap 5 (WebJars)

## Key features
- Home / landing page with step-by-step application narrative
- Workbench page with campaign selection, sliders, and what-if scenario calculation
- REST APIs for campaigns, metrics, forecast upload, and upload audits
- Optimistic locking using `@Version`
- Detailed MySQL DDL and seed data
- CSV upload endpoint and sample upload file
- 8K placeholder diagrams included under `src/main/resources/static/images`

## Run locally
1. Create the schema and seed data:
   ```sql
   source src/main/resources/db/schema.sql;
   source src/main/resources/db/seed-data.sql;
   ```
2. Update `src/main/resources/application.yml` with your MySQL credentials.
3. Run:
   ```bash
   mvn spring-boot:run
   ```
4. Open:
   - `http://localhost:8080/home`
   - `http://localhost:8080/workbench`

## API summary
- `GET /api/campaigns`
- `GET /api/campaigns/{id}`
- `POST /api/campaigns`
- `PUT /api/campaigns/{id}`
- `GET /api/campaigns/dashboard/metrics`
- `GET /api/campaigns/{id}/what-if?volumeChangePct=10&budgetChangePct=5&durationWeeks=8`
- `GET /api/forecasts`
- `POST /api/forecasts/upload`
- `GET /api/forecasts/uploads`

## Notes
- The what-if engine is intentionally deterministic and simple so you can extend it with ML outputs and LangGraph / LLM orchestration later.
- The application assumes Pattern 1 data products / APIs, but includes CSV ingestion for governed batch drops.
