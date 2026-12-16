# Лабораторная работа №8 — JPA и Flyway

## Сущности и атрибуты

- **User (`app_user`)**: `id` — генерируемый первичный ключ; `username` — уникальный логин (до 64 символов); `salt` — соль пароля; `password_hash` — SHA-256-хеш.
- **Resource (`resource`)**: `id` — генерируемый первичный ключ; `resource_path` — уникальный путь ресурса; `max_volume` — неотрицательный лимит объёма.
- **Permission (`permission`)**: `id` — генерируемый первичный ключ; `action` — `read`, `write` или `execute`; `user_id` и `resource_id` — внешние ключи.

Один пользователь может иметь много разрешений, один ресурс может иметь много разрешений. Каждое разрешение относится ровно к одному пользователю и одному ресурсу. Уникальность пары «пользователь — ресурс — действие» исключает дубликаты.

## ER-диаграмма

```mermaid
erDiagram
    APP_USER ||--o{ PERMISSION : owns
    RESOURCE ||--o{ PERMISSION : protects
    APP_USER {
        bigint id PK
        varchar username UK
        varchar salt
        char password_hash
    }
    RESOURCE {
        bigint id PK
        varchar resource_path UK
        int max_volume
    }
    PERMISSION {
        bigint id PK
        bigint user_id FK
        bigint resource_id FK
        varchar action
    }
```

## Техническая реализация

- База данных: файловая H2 `./data/accessdb`.
- Доступ к данным: Spring Data JPA (`JpaRepository`) и Hibernate как реализация JPA.
- Kotlin JPA/no-arg compiler plugin генерирует необходимые конструкторы; Spring plugin открывает классы компонентов.
- Flyway автоматически применяет SQL-миграции из `src/main/resources/db/migration` при старте приложения.
- `spring.jpa.hibernate.ddl-auto=validate`: Hibernate проверяет соответствие entity-модели схеме, но не изменяет её. Изменения схемы принадлежат Flyway.
- Начальные данные загружаются миграцией `V3__seed_initial_data.sql`.

## Миграции

1. `V1__init.sql` — создание таблиц и первичных ключей.
2. `V2__add_relations_and_indexes.sql` — внешние ключи и индексы.
3. `V3__seed_initial_data.sql` — тестовые пользователи, ресурсы и разрешения.

## Изменения кода и слои

- `infrastructure/persistence/*Entity` — JPA-сущности и связи ORM.
- `infrastructure/persistence/*JpaRepository` — Spring Data интерфейсы с методами поиска по имени.
- `infrastructure/JpaAccessRepository` — адаптер, реализующий доменный `AccessRepository`; преобразует сущности БД в доменные модели.
- `application/AccessService` и CLI остаются независимыми от JPA и не знают о Hibernate.

Таким образом, бизнес-логика не переписывается: меняется инфраструктурная реализация порта `AccessRepository` с JDBC на JPA. Это ограничивает влияние ORM на остальные слои.

## Проверки

- Существующие unit-тесты `AccessServiceTest` продолжают проверять бизнес-логику через fake-репозиторий.
- `JpaAccessRepositoryTest` проверяет загрузку начальных данных Flyway, поиск ресурса и прямые/унаследованные права через JPA.
- Запуск: `./mvnw clean test`, затем `./mvnw package`.
