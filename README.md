# Система управления задачами (TaskFlow)

## 1. Общее описание
   TaskFlow — это REST API сервис для управления задачами в команде. Позволяет создавать проекты, добавлять в них задачи, назначать исполнителей, отслеживать статусы и оставлять комментарии. Сервис должен быть многопользовательским, с системой ролей.

## 2. Цель проекта
Продемонстрировать навыки:
- Проектирование REST API
- Работа с реляционной БД (PostgreSQL)
- Использование Spring Boot, Spring Data JPA, Spring Security
- Документирование API (Swagger/OpenAPI)
- Миграции БД (Liquibase/Flyway)
- Контейнеризация (Docker)

## 3. Функциональные требования
### 3.1 Пользователи и аутентификация
- Регистрация нового пользователя
- JWT-аутентификация (access + refresh токены)
- Три роли: ADMIN, MANAGER, USER
- CRUD-операции управления пользователями (только для ADMIN)

### 3.2 Проекты
- Создание, редактирование, удаление проекта
- Получение списка проектов с пагинацией и фильтрацией
- Добавление/удаление участников проекта (MANAGER и выше)

### 3.3 Задачи
- Создание задачи с полями: заголовок, описание, приоритет, статус, срок выполнения
- Обновление задачи, смена статуса по workflow: NEW → IN_PROGRESS → REVIEW → DONE
- Назначение исполнителя
- Комментирование задач
- Получение задач с фильтрацией (по проекту, статусу, исполнителю) и пагинацией

### 3.4 Отчёты
- Количество задач по статусам в проекте
- Нагрузка по исполнителям (количество задач в работе)

## 4. Сущности и схема БД
### 4.1 Таблицы:
- users:
  - id
  - username
  - email
  - password_hash
  - role
  - created_at
- projects:
  - id
  - name
  - description
  - owner_id
  - created_at
  - updated_at
- project_members:
  - project_id
  - user_id
  - joined_at
- tasks:
  - id
  - title
  - description
  - status
  - priority
  - due_date
  - project_id
  - assignee_id
  - reporter_id
  - created_at
  - updated_at
- comments:
  - id
  - text
  - task_id
  - author_id
  - created_at
- refresh_tokens:
  - id
  - user_id
  - token
  - expiry_date

### 4.2 Схема БД:
```mermaid
erDiagram
    users {
        int id PK
        string username
        string email
        string password_hash
        string role
        datetime created_at
    }

    projects {
        int id PK
        string name
        text description
        int owner_id FK
        datetime created_at
        datetime updated_at
    }

    project_members {
        int project_id FK
        int user_id FK
        datetime joined_at
    }

    tasks {
        int id PK
        string title
        text description
        string status
        string priority
        date due_date
        int project_id FK
        int assignee_id FK
        int reporter_id FK
        datetime created_at
        datetime updated_at
    }

    comments {
        int id PK
        text text
        int task_id FK
        int author_id FK
        datetime created_at
    }

    refresh_tokens {
        int id PK
        int user_id FK
        string token
        datetime expiry_date
    }

    users ||--o{ projects : "owns"
    users ||--o{ project_members : "participates in"
    projects ||--o{ project_members : "has members"
    users ||--o{ tasks : "assigned to"
    users ||--o{ tasks : "reported by"
    projects ||--o{ tasks : "contains"
    users ||--o{ comments : "writes"
    tasks ||--o{ comments : "has"
    users ||--o{ refresh_tokens : "has"
```
## 5. Технологический стек
- Java 17+
- Spring Boot 4.x (Web, Data JPA, Security, Validation)
- PostgreSQL 16
- Liquibase для миграций
- JWT (jjwt библиотека)
- MapStruct для маппинга DTO
- Lombok
- Swagger/OpenAPI 3 (springdoc-openapi)
- Docker + docker-compose
- JUnit 5 + Mockito + Testcontainers для тестов

## 6. Требования к API
- Версионирование (префикс /api/v1/)
- Валидация входных данных
- Обработка ошибок (глобальный ExceptionHandler)
- Пагинация через Pageable
- Документация через Swagger UI

## 7. Нефункциональные требования
- Покрытие тестами ≥ 60%
- Логирование запросов
- Конфигурация через application.yml с профилями (dev, prod)

## 8. Дополнительные фичи (для усложнения)
- Загрузка файлов-вложений к задачам (MinIO или локально)
- Кэширование через Redis (для списка проектов)
- Отправка email-уведомлений при назначении задачи (MailHog в dev-окружении)
- Экспорт задач проекта в Excel/CSV
- Rate limiting на эндпоинты аутентификации

## 9. Структура проекта
```text
   src/
   ├── main/
   │   ├── java/com/taskflow/
   │   │   ├── config/          # Security, Swagger, CORS конфиги
   │   │   ├── controller/      # REST контроллеры
   │   │   ├── dto/             # Request/Response DTO
   │   │   ├── entity/          # JPA сущности
   │   │   ├── exception/       # Кастомные исключения
   │   │   ├── mapper/          # MapStruct мапперы
   │   │   ├── repository/      # Spring Data репозитории
   │   │   ├── security/        # JWT фильтр, UserDetails
   │   │   └── service/         # Бизнес-логика
   │   └── resources/
   │       ├── db/changelog/    # Liquibase миграции
   │       └── application.yml
   └── test/
   └── java/com/taskflow/   # Unit и интеграционные тесты
```

## 10. Docker-окружение
docker-compose.yml включает:
- PostgreSQL (порт 5432)
- Приложение (порт 8080)
- (опционально) Redis, MinIO, MailHog

## 11. Проектирование базы данных

### 11.1 ACID

Проект использует **PostgreSQL** — реляционную СУБД, обеспечивающую ACID-транзакции:

| Свойство | Описание | Пример в проекте |
|----------|----------|------------------|
| **Atomicity** (Атомарность) | Транзакция выполняется целиком или не выполняется вообще | Создание задачи + назначение исполнителя — в одной транзакции (`@Transactional`) |
| **Consistency** (Согласованность) | Транзакция переводит БД из одного согласованного состояния в другое | Внешние ключи (`REFERENCES`) гарантируют, что задача не может ссылаться на несуществующий проект |
| **Isolation** (Изоляция) | Параллельные транзакции не мешают друг другу | Уровень изоляции PostgreSQL по умолчанию — `READ COMMITTED` |
| **Durability** (Долговечность) | Зафиксированные данные сохраняются даже при сбое | Все изменения записываются в WAL (Write-Ahead Log) |

### 11.2 Индексы

| Таблица | Индекс | Тип | Обоснование |
|---------|--------|-----|-------------|
| `users` | `username` (UNIQUE) | B-tree | Поиск при логине — частая операция |
| `users` | `email` (UNIQUE) | B-tree | Поиск при логине и проверка уникальности |
| `projects` | `name` (UNIQUE) | B-tree | Проверка уникальности названия |
| `tasks` | `project_id` (FK) | B-tree (автоматически) | Фильтрация задач по проекту |
| `tasks` | `assignee_id` (FK) | B-tree (автоматически) | Фильтрация задач исполнителя |
| `project_members` | `(project_id, user_id)` (PK) | B-tree (автоматически) | Проверка участия в проекте |
| `refresh_tokens` | `token` (не уникальный) | Требуется B-tree | Поиск токена при refresh |

## 12. Использование
### 12.1 Настройка Docker Compose и подключение к БД
1. Скопируйте `.env.example` в `.env`
```bash
cp .env.example .env
```
2. Укажите свои `username` и `password` для PostgreSQL
```env
#.env
POSTGRES_DB=taskflow
POSTGRES_USER=your_username_here
POSTGRES_PASSWORD=your_password_here
```
3. Поднимите базу данных
```bash
docker compose up -d
```

### 12.2 Настройка Профиля Spring и подключение к БД
1. Скопируйте `application-dev.example.yaml` в `application-dev.yaml`
```bash
cp src/main/resources/application-dev.example.yaml src/main/resources/application-dev.yaml
```
2. Укажите те же `username` и `password` для PostgreSQL что и в `.env`
```yaml
#src/main/resources/application-dev.yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/taskflow
    username: your_username_here
    password: your_password_here
```
3. Запустите с профилем `dev`
```bash
./gradlew bootRun --args='--spring.profiles.active=dev'
```

### 12.3 Настройка JWT
1. Скопируйте `application-dev.example.yaml` в `application-dev.yaml` (если ещё не сделали)
2. Укажите секретный ключ для JWT в `application-dev.yaml`
```yaml
jwt:
  secret: your_jwt_secret_here_at_least_256_bits
```
3. Секретный ключ должен быть длиной не менее 256 бит (64 символа в hex). Можно сгенерировать командой
```bash
openssl rand -hex 32
```