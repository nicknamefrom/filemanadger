# REST API документация (ru)

## 1. Что реализовано
Проект реализует REST API на Spring Boot для доступа к данным по сущностям:
`users`, `files`, `shares`, `access_requests`.

Для каждой сущности реализован полный набор CRUD операций согласно заданию:
1) `GET /api/v1/<entity>` (получить список)
2) `GET /api/v1/<entity>/{id}` (получить по ID)
3) `POST /api/v1/<entity>` (создать)
4) `PUT /api/v1/<entity>/{id}` (полностью обновить)
5) `DELETE /api/v1/<entity>/{id}` (удалить)

Автоматическая документация OpenAPI 3.0 генерируется через `springdoc-openapi` и аннотации в контроллерах.

ID во всех новых API для этих сущностей представлены типом `UUID`.

## 2. Структура проекта (где что находится)
Ключевые пакеты и назначение:

1) `src/main/java/com/filemanadger/controller`
- Контроллеры REST: принимают HTTP-запросы, вызывают сервисы, возвращают DTO.
- Классы контроллеров для новых сущностей:
  - `UserController` (`/api/v1/users`)
  - `FileController` (`/api/v1/files`)
  - `ShareController` (`/api/v1/shares`)
  - `AccessRequestController` (`/api/v1/access-requests`)

2) `src/main/java/com/filemanadger/controller/request`
- DTO для входных данных (`POST`/`PUT`) + Jakarta Validation аннотации.

3) `src/main/java/com/filemanadger/controller/response`
- DTO для ответов API.

4) `src/main/java/com/filemanadger/service`
- Интерфейсы бизнес-логики для сущностей.

5) `src/main/java/com/filemanadger/service/impl`
- Реализации сервисов: создание/обновление/удаление через репозитории, генерация `UUID`, управление timestamp полями.

6) `src/main/java/com/filemanadger/entity`
- JPA-сущности, сопоставленные с таблицами БД.

7) `src/main/java/com/filemanadger/repository`
- `Spring Data JPA` репозитории (`JpaRepository`).

8) `src/main/java/com/filemanadger/exception`
- `GlobalExceptionHandler` — единый обработчик ошибок в формате JSON.

## 3. Архитектура и как это работает
Типовой поток запроса:
1) Клиент вызывает endpoint контроллера (например, `POST /api/v1/files`).
2) Контроллер:
- валидирует входной JSON (`@Valid`)
- вызывает соответствующий метод сервиса
- возвращает ответ в виде DTO (JSON).
3) Сервис:
- проверяет существование связанных сущностей (например, для `files` проверяется `ownerId` в `users`)
- генерирует `id` (`UUID.randomUUID()`) для новых записей
- выставляет `createdAt/updatedAt` (для новых записей `createdAt` устанавливается в `now`)
- сохраняет данные через репозиторий.
4) Репозиторий выполняет запрос в БД через Spring Data JPA.
5) Ошибки:
- если сущность не найдена, возбуждается `EntityNotFoundException`, и контроллер возвращает `404` через локальный обработчик.
- если ошибка валидации/парсинга/типа запроса — возвращается `400`.
- остальные ошибки — `500`.

## 4. Swagger / OpenAPI 3.0
1) Подключение библиотеки: в `build.gradle` используется `org.springdoc:springdoc-openapi-starter-webmvc-ui`.
2) Настройка включения Swagger UI: в `src/main/resources/application.yaml` заданы флаги:
- `springdoc.api-docs.enabled`
- `springdoc.swagger-ui.enabled`
3) Контроллеры аннотированы через `io.swagger.v3.oas.annotations.*`:
- `@Tag` — группировка
- `@Operation` — summary/description
- `@ApiResponse` — описания кодов ответов
- `@Schema` — схема DTO.

Открыть UI можно по адресу:
- `/swagger-ui.html`

Спецификация OpenAPI (по умолчанию springdoc) доступна через:
- `/v3/api-docs`

## 5. HTTP статусы и формат ошибок
Ожидаемое поведение (как по заданию):
1) Успех:
- `201 Created` для `POST`
- `200 OK` для `GET` и `PUT`
- `204 No Content` для `DELETE`
2) Ошибки клиента:
- `400 Bad Request` при неверном JSON, неверных типах/Enum значениях, ошибках валидации (`@Valid`), а также при `DataIntegrityViolationException`.
- `404 Not Found` если объект с заданным ID не найден.
3) Ошибки сервера:
- `500 Internal Server Error` для непредвиденных исключений.

Ошибки возвращаются JSON-объектом `ErrorResponse`:
- `timestamp`
- `status`
- `error`
- `path`

## 6. Эндпоинты (users / files / shares / access-requests)
### 6.1 Users
Базовый путь: `/api/v1/users`
1) `GET /api/v1/users` — список пользователей
2) `GET /api/v1/users/{id}` — получить по `UUID`
3) `POST /api/v1/users` — создать пользователя
4) `PUT /api/v1/users/{id}` — полностью обновить пользователя
5) `DELETE /api/v1/users/{id}` — удалить пользователя

Валидация входных данных задаётся в `UserRequest` (например, `email`, `passwordHash`, `isActive`).

### 6.2 Files
Базовый путь: `/api/v1/files`
1) `GET /api/v1/files`
2) `GET /api/v1/files/{id}`
3) `POST /api/v1/files`
4) `PUT /api/v1/files/{id}`
5) `DELETE /api/v1/files/{id}`

Для `POST/PUT` используется `FileRequest`. В сервисе проверяется существование `ownerId` (пользователь должен существовать).

### 6.3 Shares
Базовый путь: `/api/v1/shares`
1) `GET /api/v1/shares`
2) `GET /api/v1/shares/{id}`
3) `POST /api/v1/shares`
4) `PUT /api/v1/shares/{id}`
5) `DELETE /api/v1/shares/{id}`

Для `permission` используется Enum `PermissionEnum` (`VIEW`, `EDIT`).
В сервисе проверяется существование файла по `fileId`.

### 6.4 Access Requests
Базовый путь: `/api/v1/access-requests`
1) `GET /api/v1/access-requests`
2) `GET /api/v1/access-requests/{id}`
3) `POST /api/v1/access-requests`
4) `PUT /api/v1/access-requests/{id}`
5) `DELETE /api/v1/access-requests/{id}`

Для `status` используется Enum `AccessRequestStatusEnum` (`PENDING`, `APPROVED`, `REJECTED`).
В сервисе проверяется существование `fileId` и `userId`.

## 7. База данных и Liquibase
1) Подключение Liquibase задано в `src/main/resources/application.yaml` через:
- `spring.liquibase.change-log`
2) Основной changelog подключается цепочкой:
- `src/main/resources/db/changelog/main-changelog.yaml`
- далее `v1/v1-accumulate-changelog.yaml`
3) Для новых сущностей добавлен changelog:
- `src/main/resources/db/changelog/v1/005-19032026-v1-create-users-files-shares-access-requests.yaml`

В нём создаются таблицы:
- `users`
- `files`
- `shares`
- `access_requests`

Также добавлены необходимые внешние ключи (`FK`) и индексы.

## 8. Как проверить, что всё работает
1) Запустить приложение (Spring Boot).
2) Открыть Swagger UI:
- `/swagger-ui.html`
3) Убедиться, что в документации появились группы `Users`, `Files`, `Shares`, `AccessRequests`.
4) Для каждой сущности попробовать `POST` и `GET` через UI.

