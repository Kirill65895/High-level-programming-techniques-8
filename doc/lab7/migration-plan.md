# Лабораторная работа №7 — миграция на Spring Boot и Maven

## 1. Цель и выбранный подход

Проект лабораторной №6 перенесён на Kotlin + Spring Boot. Spring используется только как IoC/DI-контейнер и точка входа CLI-приложения. Web/MVC/REST/Security не подключаются. Веб-режим отключён через `spring.main.web-application-type=none`.

Версии проекта:
- Spring Boot: 3.5.7
- Kotlin: 2.2.21
- Maven Wrapper: Maven 3.9.11
- Java target: 17
- H2 JDBC: версия управляется Spring Boot dependency management.

## 2. Архитектура и компоненты

```text
com.example.access
├── AccessControlApplication.kt   # Spring Boot entry point
├── cli/
│   ├── CliRunner.kt              # CommandLineRunner, CLI parsing, exit code
│   └── HelpText.kt               # текст справки
├── application/
│   ├── AccessService.kt          # бизнес-сценарий проверки доступа
│   └── PasswordHasher.kt         # SHA-256 + salt
├── domain/
│   └── Domain.kt                 # сущности, коды, порт репозитория
└── infrastructure/
    └── JdbcAccessRepository.kt   # JDBC адаптер к H2
```

### Spring-аннотации и DI

- `@SpringBootApplication` — конфигурация и запуск контейнера.
- `@Component` на `PasswordHasher` — компонент хэширования.
- `@Service` на `AccessService` — бизнес-сервис.
- `@Repository` на `JdbcAccessRepository` — JDBC-адаптер.
- `@Component` на `CliRunner` — CLI-компонент, реализующий `CommandLineRunner`.
- Все зависимости внедряются через конструкторы. В production-коде нет ручного создания `AccessService` или `JdbcAccessRepository`.

Spring Boot создаёт `DataSource` автоматически по `spring.datasource.*` из `application.properties`. Репозиторий получает `DataSource` через конструктор и открывает/закрывает JDBC connection для каждого запроса.

## 3. Жизненный цикл CLI

1. `main()` создаёт Spring Application и запускает контекст.
2. Spring создаёт `DataSource`, репозиторий, сервис, хэшер и CLI runner.
3. `CliRunner.run(args)` разбирает прежние аргументы `--login`, `--password`, `--action`, `--resource`, `--volume`.
4. `AccessService` выполняет бизнес-проверки через интерфейс `AccessRepository`.
5. Runner сохраняет статус-код; `SpringApplication.exit(context)` возвращает его операционной системе.
6. Приложение завершает процесс с тем же кодом, что и в предыдущих лабораторных.

Коды 0–10 и порядок проверок сохранены. Ошибка открытия JDBC-соединения отображается как 9, SQL-ошибка — как 10.

## 4. Логирование

Подключён `spring-boot-starter`, который включает SLF4J и Logback. Конфигурация `logback-spring.xml` содержит только файловый RollingFileAppender. Логи пишутся в `logs/application.log`, консольный appender отсутствует. Обычный CLI-ответ остаётся тихим; справка печатается только при `--help` или некорректном наборе аргументов.

## 5. Maven и зависимости

`pom.xml` объявляет:
- `spring-boot-starter` — Spring Core/DI и логирование;
- `kotlin-reflect`, `kotlin-stdlib`;
- `kotlinx-cli-jvm:0.3.6` — разбор аргументов;
- `h2` со scope `runtime` — файловая JDBC база;
- `spring-boot-starter-test` и `kotlin-test-junit5` — тестирование.

`kotlin-maven-plugin` компилирует Kotlin, `kotlin-maven-allopen` открывает Spring-компоненты для проксирования. `spring-boot-maven-plugin` собирает исполняемый fat JAR.

## 6. Скрипты

- `scripts/build.sh` — `mvn clean package` или Maven Wrapper.
- `scripts/run.sh` — сборка и запуск fat JAR с исходными CLI-аргументами.
- `scripts/test.sh` — запуск unit-тестов Maven.
- `scripts/init-db.sh` — компиляция и применение `init.sql` и `fill.sql` через H2 RunScript.
- `scripts/e2e-test.sh` — сквозные проверки кодов возврата.

## 7. Проверка

На машине с JDK 17+ и доступом к Maven Central выполнить:

```bash
./mvnw clean test
./mvnw package
./scripts/init-db.sh
./scripts/run.sh --login alice --password qwerty --action read --resource A.B.C --volume 10
echo $?
./scripts/e2e-test.sh
```

В Windows PowerShell используйте `.\mvnw.cmd clean test`, `.\mvnw.cmd package`; Bash-скрипты запускайте через Git Bash.

## 8. CI

GitHub Actions workflow `.github/workflows/ci.yml` запускает тесты и package на JDK 17 при push и pull request.
