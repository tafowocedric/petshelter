# Pet Shelter Management System

[Русский](#русский) | [English](#english)

## Русский

Веб-приложение на Spring Boot для управления приютом для животных — животные, клиенты и усыновления. Интерфейс приложения на русском языке.

Первая версия проекта была написана без фреймворков (чистый JDBC, встроенный в JDK HTTP-сервер и самописный слой HTML). Эта версия — то же самое приложение, переписанное на Spring; см. [Что заменил Spring](#что-заменил-spring).

### Технологии
- **Java 17**
- **Spring Boot 3.5** (один Maven-проект)
- **Spring MVC** + **Thymeleaf** — контроллеры и HTML-шаблоны, встроенный Tomcat
- **Spring Security** — вход через форму, пароли BCrypt, роли ADMIN / CLIENT, защита от CSRF
- **Spring Data JPA** (Hibernate 6) — `@Inheritance(SINGLE_TABLE)` для Animal → Dog / Cat / Bird и User → Admin / Client
- **SQLite** (через `org.xerial:sqlite-jdbc` и диалект SQLite из Hibernate community dialects)
- **Docker** / **Docker Compose** — запуск без установки Java и Maven

### Структура проекта
```
src/main/java/com/petshelter/
├── PetShelterApplication.java — точка входа (@SpringBootApplication)
├── model/       — JPA-сущности (Animal, Dog, Cat, Bird, User, Admin, Client, Adoption)
├── enums/       — Species, Gender, AnimalStatus, AdoptionStatus, UserRole
├── exception/   — ShelterException и его подклассы
├── repository/  — репозитории Spring Data JPA
├── service/     — бизнес-логика, транзакции, проверки прав
├── security/    — настройка Spring Security и данные пользователя
├── config/      — проверки и логи при запуске
└── web/         — контроллеры, фильтр журнала запросов, обработка ошибок

src/main/resources/
├── application.properties — база данных, инициализация SQL, настройки JPA
├── schema.sql, seed.sql    — таблицы и демо-данные, выполняются при каждом запуске
├── templates/              — страницы Thymeleaf (layout, страницы клиента, admin/, error/)
└── static/css/style.css
```

### Требования
- JDK 17+ и Maven 3.8+
- или только Docker (см. [Запуск в Docker](#запуск-в-docker))

### Как запустить
```bash
git clone https://github.com/tafowocedric/petshelter.git
cd petshelter
mvn spring-boot:run
```

Или собрать jar и запустить его:
```bash
mvn clean package
java -jar target/petshelter.jar
```

Приложение работает на http://localhost:8080. При запуске оно создаёт файл `petshelter.db` в текущей папке, создаёт таблицы из `schema.sql` и добавляет демо-данные из `seed.sql`, если база пустая. Чтобы начать с чистыми данными, удалите `petshelter.db`.

При запуске через `mvn spring-boot:run` Spring Boot DevTools перезапускает приложение после каждой перекомпиляции. В jar DevTools не входит.

### Запуск в Docker
Нужен только Docker (с Docker Compose), Java и Maven устанавливать не нужно — проект собирается внутри контейнера.
```bash
docker compose up -d --build
```
Приложение будет доступно на http://localhost:8080. Если порт 8080 занят, можно выбрать другой: `PORT=9090 docker compose up -d --build`.

База данных хранится в Docker-томе `petshelter-data`, поэтому данные сохраняются после перезапуска контейнера.
```bash
docker compose logs -f   # журнал приложения
docker compose down      # остановить
docker compose down -v   # остановить и удалить базу данных (при следующем запуске — демо-данные заново)
```

### Учётные записи по умолчанию
| Роль          | Имя пользователя | Пароль      |
| ------------- | ---------------- |-------------|
| Администратор | `admin`          | `admin1234` |
| Клиент        | `john_doe`       | `admin1234` |

### Возможности

#### Гость
- Главная страница
- Вход
- Регистрация нового клиента (после регистрации вход выполняется автоматически)

#### Клиент
- Каталог доступных животных (фильтр по виду)
- Просмотр информации о животном
- Заявка на усыновление с примечаниями
- История своих заявок
- Отмена заявок в статусе «на рассмотрении» или «одобрена»

#### Администратор
- Панель управления со статистикой
- Полное управление животными (добавление, редактирование, удаление; статус меняется автоматически)
- Управление пользователями (удаление клиентов; администраторов удалить нельзя)
- Обработка заявок (одобрить / отклонить ожидающие, завершить одобренные)

### Соглашения проекта
- Доступ к базе данных идёт через репозитории Spring Data JPA, поэтому все запросы параметризованы (защита от SQL-инъекций)
- Hibernate проверяет сущности по `schema.sql` при запуске (`ddl-auto=validate`) и никогда не меняет схему сам
- Действия с заявками, которые меняют и заявку, и животное, выполняются в одном методе с `@Transactional`
- Thymeleaf по умолчанию экранирует весь вывод (защита от XSS)
- Пароли хешируются BCrypt (cost 12)
- Сессиями управляет Spring Security; каждая форма содержит CSRF-токен
- Права проверяются и на уровне URL (`SecurityConfig`), и в сервисном слое (`requireAdmin()`)
- Каждый запрос записывается в журнал в формате access log: `[Запрос] <ip> <user> "<method> <url> <protocol>" <status> <time>ms`

### Что заменил Spring
| Было (без фреймворка) | Стало (Spring) |
| --- | --- |
| 6 Maven-модулей (`db`, `core`, `repository`, `service`, `web`, `app`) | Один проект Spring Boot, слои — это пакеты |
| `Main`, вручную запускающий базу данных и веб-сервер | `@SpringBootApplication` — Spring Boot запускает всё сам |
| `config.properties`, `Database`, `DatabaseConnection` | `application.properties` и `DataSource` Spring (пул соединений HikariCP) |
| `DatabaseInitializer`, выполняющий `schema.sql` / `seed.sql` | `spring.sql.init` |
| JDBC-репозитории с `PreparedStatement` и ручным разбором строк | Интерфейсы Spring Data JPA; запросы строятся по именам методов |
| Создание сервисов и репозиториев через `new` | Внедрение зависимостей: `@Service`, `@Repository`, внедрение через конструктор |
| Нет транзакций | `@Transactional` в процессе усыновления |
| `com.sun.net.httpserver`, `WebServer`, `Router`, `Route`, `Request`, `Response`, `StaticHandler` | Spring MVC со встроенным Tomcat: `@Controller`, `@GetMapping`, `@PostMapping`, `@PathVariable`, `@RequestParam`; статические файлы из `static/` |
| DSL `Html`, `Layout` и классы `*View` | Шаблоны Thymeleaf с общим `layout.html` |
| `SessionManager`, `Session`, `CurrentUser` | Сессия Spring Security; текущий пользователь через `@AuthenticationPrincipal` |
| `Guards.authenticated` / `Guards.adminOnly` | Правила URL в `SecurityConfig` (`authenticated()`, `hasRole("ADMIN")`) |
| `AuthService.login()` и `PasswordHasher` | Вход через форму Spring Security, `UserDetailsService` и `BCryptPasswordEncoder` |
| `?notice=` / `?error=` в адресах перенаправления | Flash-атрибуты (`RedirectAttributes`) |
| `try/catch` в `Router`, превращавший любую ошибку в 500 | `@ControllerAdvice` (404 / 403 / 500) и страницы `templates/error/` |

---

## English

A Spring Boot web application for managing an animal shelter — animals, clients, and adoptions. The user interface is in Russian.

The first version of this project was written without any framework (plain JDBC, the JDK's built-in HTTP server and a hand-written HTML layer). This version is the same application rewritten on Spring; see [What Spring replaced](#what-spring-replaced).

### Tech stack
- **Java 17**
- **Spring Boot 3.5** (single Maven project)
- **Spring MVC** + **Thymeleaf** — controllers and HTML templates, embedded Tomcat
- **Spring Security** — form login, BCrypt passwords, ADMIN / CLIENT roles, CSRF protection
- **Spring Data JPA** (Hibernate 6) — `@Inheritance(SINGLE_TABLE)` for Animal → Dog / Cat / Bird and User → Admin / Client
- **SQLite** (via `org.xerial:sqlite-jdbc` and Hibernate's community SQLite dialect)
- **Docker** / **Docker Compose** — run without installing Java or Maven

### Project structure
```
src/main/java/com/petshelter/
├── PetShelterApplication.java — entry point (@SpringBootApplication)
├── model/       — JPA entities (Animal, Dog, Cat, Bird, User, Admin, Client, Adoption)
├── enums/       — Species, Gender, AnimalStatus, AdoptionStatus, UserRole
├── exception/   — ShelterException and its subclasses
├── repository/  — Spring Data JPA repositories
├── service/     — business logic, transactions, authorization checks
├── security/    — Spring Security configuration and user details
├── config/      — startup checks and logs
└── web/         — controllers, request log filter, error handling

src/main/resources/
├── application.properties — database, SQL init, JPA settings
├── schema.sql, seed.sql    — tables and demo data, run on every start
├── templates/              — Thymeleaf pages (layout, client pages, admin/, error/)
└── static/css/style.css
```

### Prerequisites
- JDK 17+ and Maven 3.8+
- or only Docker (see [Run with Docker](#run-with-docker))

### How to run
```bash
git clone https://github.com/tafowocedric/petshelter.git
cd petshelter
mvn spring-boot:run
```

Or build a jar and run it:
```bash
mvn clean package
java -jar target/petshelter.jar
```

The app listens on http://localhost:8080. On startup it creates `petshelter.db` in the current folder, creates the tables from `schema.sql`, and inserts the demo data from `seed.sql` if the database is empty. Delete `petshelter.db` to start over with fresh data.

When started with `mvn spring-boot:run`, Spring Boot DevTools restarts the app after every recompile. DevTools is not included in the jar.

### Run with Docker
Only Docker (with Docker Compose) is needed; Java and Maven don't have to be installed, the project is built inside the container.
```bash
docker compose up -d --build
```
The app is available on http://localhost:8080. If port 8080 is taken, pick another one: `PORT=9090 docker compose up -d --build`.

The database is kept in the Docker volume `petshelter-data`, so the data survives container restarts.
```bash
docker compose logs -f   # application log
docker compose down      # stop
docker compose down -v   # stop and delete the database (the demo data is loaded again on the next start)
```

### Default credentials
| Role   | Username   | Password    |
| ------ | ---------- |-------------|
| Admin  | `admin`    | `admin1234` |
| Client | `john_doe` | `admin1234` |

### Features

#### Anonymous
- Home page
- Sign in
- Register a new client account (signed in automatically afterwards)

#### Client
- Browse available animals (filter by species)
- View animal details
- Request adoption with notes
- View own adoption history
- Cancel pending or approved adoptions

#### Admin
- Dashboard with live stats
- Full animal CRUD (add, edit, delete, status managed automatically)
- User management (delete client accounts; admins are protected)
- Adoption approval workflow (approve / reject pending, complete approved)

### Project conventions
- Database access goes through Spring Data JPA repositories, so all queries are parameterized (SQL injection safe)
- Hibernate validates the entities against `schema.sql` on startup (`ddl-auto=validate`) and never changes the schema itself
- Adoption actions that change both the adoption and the animal run in one `@Transactional` method
- Thymeleaf escapes all output by default (XSS safe)
- Passwords are hashed with BCrypt (cost 12)
- Sessions are managed by Spring Security; every form carries a CSRF token
- Authorization is enforced both at the URL level (`SecurityConfig`) and at the service layer (`requireAdmin()`)
- Every request is logged in access log format: `[Запрос] <ip> <user> "<method> <url> <protocol>" <status> <time>ms`

### What Spring replaced
| Before (no framework) | Now (Spring) |
| --- | --- |
| 6 Maven modules (`db`, `core`, `repository`, `service`, `web`, `app`) | One Spring Boot project, the layers are packages |
| `Main` starting the database and the web server by hand | `@SpringBootApplication` — Spring Boot starts everything |
| `config.properties`, `Database`, `DatabaseConnection` | `application.properties` and Spring's `DataSource` (HikariCP connection pool) |
| `DatabaseInitializer` running `schema.sql` / `seed.sql` | `spring.sql.init` |
| JDBC repositories with `PreparedStatement` and manual row mapping | Spring Data JPA interfaces; queries derived from method names |
| Creating services and repositories with `new` | Dependency injection: `@Service`, `@Repository`, constructor injection |
| No transactions | `@Transactional` on the adoption workflow |
| `com.sun.net.httpserver`, `WebServer`, `Router`, `Route`, `Request`, `Response`, `StaticHandler` | Spring MVC with embedded Tomcat: `@Controller`, `@GetMapping`, `@PostMapping`, `@PathVariable`, `@RequestParam`; static files from `static/` |
| `Html` DSL, `Layout` and the `*View` classes | Thymeleaf templates with a shared `layout.html` |
| `SessionManager`, `Session`, `CurrentUser` | Spring Security session; current user via `@AuthenticationPrincipal` |
| `Guards.authenticated` / `Guards.adminOnly` | URL rules in `SecurityConfig` (`authenticated()`, `hasRole("ADMIN")`) |
| `AuthService.login()` and `PasswordHasher` | Spring Security form login, `UserDetailsService` and `BCryptPasswordEncoder` |
| `?notice=` / `?error=` in redirect URLs | Flash attributes (`RedirectAttributes`) |
| `try/catch` in `Router` turning every error into a 500 | `@ControllerAdvice` (404 / 403 / 500) and `templates/error/` pages |
