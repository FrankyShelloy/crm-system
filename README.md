# CRM System

Упрощённая CRM-система для управления продавцами и транзакциями для Шифт

## Функциональность

### Продавцы
- GET /api/sellers - список всех
- GET /api/sellers/{id} - информация о продавце
- POST /api/sellers - создать
- PUT /api/sellers/{id} - обновить
- DELETE /api/sellers/{id} - удалить

### Транзакции
- GET /api/transactions - список всех
- GET /api/transactions/{id} - информация о транзакции
- POST /api/transactions - создать
- GET /api/transactions/seller/{sellerId} - транзакции продавца

### Аналитика
- GET /api/transactions/best-seller?start=...&end=... - самый продуктивный продавец
- GET /api/transactions/low-performance?limit=...&start=...&end=... - продавцы с суммой < лимита
- GET /api/transactions/seller/{sellerId}/best-period - лучший период для продавца

## Технологический стек

- Java 17
- Spring Boot 4.0.6
- Spring Data JPA
- PostgreSQL
- H2 (для тестирования)
- Gradle
- JUnit 5

## Зависимости

```gradle
implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
implementation 'org.springframework.boot:spring-boot-starter-validation'
implementation 'org.springframework.boot:spring-boot-starter-web'
implementation 'org.postgresql:postgresql'

testImplementation 'org.springframework.boot:spring-boot-starter-test'
runtimeOnly 'com.h2database:h2'
```

## Сборка и запуск

### Требования
- Java 17+
- PostgreSQL 12+
- Gradle 8+

### Создание БД PostgreSQL

```bash
psql -U postgres

CREATE DATABASE crm_db;
CREATE USER crm_user WITH PASSWORD 'crm_password';
GRANT ALL PRIVILEGES ON DATABASE crm_db TO crm_user;
\q
```

### Конфигурация

Файл `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/crm_db
spring.datasource.username=crm_user
spring.datasource.password=crm_password
spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
```

### Сборка

```bash
./gradlew clean build
```

### Запуск

```bash
./gradlew bootRun
```

Приложение запустится на `http://localhost:8080`

## Примеры использования API

### Создать продавца

```bash
curl -X POST http://localhost:8080/api/sellers \
  -H "Content-Type: application/json" \
  -d '{"name": "Иван Петров", "contactInfo": "ivan@email.com"}'
```

### Получить всех продавцов

```bash
curl http://localhost:8080/api/sellers
```

### Создать транзакцию

```bash
curl -X POST http://localhost:8080/api/transactions \
  -H "Content-Type: application/json" \
  -d '{"sellerId": 1, "amount": 1500.00, "paymentType": "CARD"}'
```

### Получить самого продуктивного продавца за май 2026

```bash
curl 'http://localhost:8080/api/transactions/best-seller?start=2026-05-01T00:00:00&end=2026-05-31T23:59:59'
```

### Получить продавцов с суммой < 5000 за май

```bash
curl 'http://localhost:8080/api/transactions/low-performance?limit=5000&start=2026-05-01T00:00:00&end=2026-05-31T23:59:59'
```

### Получить лучший период для продавца

```bash
curl http://localhost:8080/api/transactions/seller/1/best-period
```

## Тестирование

```bash
./gradlew test
```

Результаты: `build/reports/tests/test/index.html`

