# Лабораторная работа №6 — SQL-план

## 1. Сущности, атрибуты и связи

### Пользователь (`app_user`)
- `login` — первичный ключ, уникальный логин.
- `salt` — соль для вычисления хэша пароля.
- `password_hash` — SHA-256 от соли и пароля; исходный пароль не хранится.

### Ресурс (`resource`)
- `resource_path` — первичный ключ, полный путь ресурса (`A.B.C`).
- `max_volume` — максимальный разрешённый объём, целое неотрицательное число.

### Право доступа (`permission`)
- `login` — внешний ключ на `app_user.login`.
- `resource_path` — внешний ключ на `resource.resource_path`.
- `action` — одно из значений `read`, `write`, `execute`.
- Составной первичный ключ: (`login`, `resource_path`, `action`).

Связи: один пользователь имеет много записей прав; один ресурс может встречаться во многих записях прав. `permission` связывает пользователей и ресурсы отношением многие-ко-многим с дополнительным атрибутом `action`. Наследование прав по иерархии пути выполняется в репозитории: для `A.B.C` проверяется сам путь и предки `A.B`, `A`.

## 2. ER-диаграмма

```mermaid
erDiagram
    APP_USER ||--o{ PERMISSION : grants_to_user
    RESOURCE ||--o{ PERMISSION : protects

    APP_USER {
        varchar login PK
        varchar salt
        char password_hash
    }
    RESOURCE {
        varchar resource_path PK
        int max_volume
    }
    PERMISSION {
        varchar login PK, FK
        varchar resource_path PK, FK
        varchar action PK
    }
```

## 3. Техническая реализация

- СУБД: H2 в файловом режиме; файл базы создаётся в `data/accessdb`.
- Драйвер: `com.h2database:h2:2.3.232`, JAR вручную размещается в `lib/h2-2.3.232.jar`.
- Подключение выполняется стандартным JDBC через `DriverManager.getConnection` и `java.sql.Connection`.
- SQL выполняется через `PreparedStatement`; `Connection`, `PreparedStatement` и `ResultSet` закрываются с помощью `use`.
- `scripts/init.sql` создаёт таблицы и ограничения целостности; `scripts/fill.sql` добавляет начальные записи Alice, Bob, ресурсы и права.
- `scripts/init-db.sh` запускает H2 `org.h2.tools.RunScript` для применения обоих SQL-файлов. Скрипт пересоздаёт таблицы и наполняет базу тестовыми данными.
- ORM и системы сборки не используются. Kotlin компилируется `kotlinc`, зависимости подключаются через classpath.

## 4. План и структура изменений кода

- `Domain.kt` — коды возврата, `Action`, модель `User`, интерфейс `AccessRepository` и исключения доступа к данным.
- `AccessService.kt` — бизнес-сценарий проверки логина, пароля, действия, формата ресурса, существования ресурса, прав и объёма. Он зависит от интерфейса репозитория, а не от JDBC.
- `JdbcAccessRepository.kt` — инфраструктурная реализация `AccessRepository`, выполняющая SQL-запросы.
- `PasswordHasher.kt` — вычисление SHA-256 с солью.
- `Main.kt` — CLI-адаптер: читает аргументы, открывает соединение, вызывает сервис и возвращает код.
- `Code.DATABASE_CONNECTION_ERROR = 9` возвращается, если соединение не удалось открыть (включая отсутствие JDBC-драйвера или недоступность файла БД).
- `Code.DATABASE_QUERY_ERROR = 10` возвращается при ошибке SQL во время работы репозитория.

Такое разделение соответствует направлению зависимостей чистой архитектуры: CLI и JDBC являются внешними деталями, а сценарий проверки доступа работает через интерфейс `AccessRepository`.

## 5. Команды

```bash
# Сборка без Gradle/Maven
./scripts/build.sh

# Инициализация/пересоздание файловой БД
./scripts/init-db.sh

# Запуск приложения
./scripts/run.sh --login alice --password qwerty --action read --resource A.B.C --volume 10

echo $?

# Сквозные проверки
./scripts/e2e-test.sh

# Unit-тесты бизнес-логики
./scripts/unit-test.sh
```
