# WarehouseApp

Stock and dispatch app, Spring Boot 2.1 (Java 8), Thymeleaf, JdbcTemplate calling stored procedures. SQL Server only.

Uses two SQL Server databases (`src/main/resources/application.properties`):
- **ORDERS_DB** – products, inventory, orders to ship, receiving staging
- **AUDIT_DB** – writes audit events (shared with CustomerCare)

Pages: Dashboard, Stock, Reorder, Dispatch, Receiving, Audit log.

Run: `mvn spring-boot:run` → http://localhost:8086 (set your SQL Server password in application.properties).
