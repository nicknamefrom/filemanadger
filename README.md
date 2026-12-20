# Secure File Exchange Service

Веб-сервис для защищённого обмена файлами (курсовая работа): контекстно-зависимое шифрование, ACL, автоматическое удаление по TTL.

## Возможности

- **Шифрование**: AES-256-GCM, ГОСТ 28147-89, ChaCha20-Poly1305 — выбор через `EncryptionStrategyFactory` и `encryption-rules.yaml`
- **ACL**: битовая маска прав READ / WRITE / DELETE / SHARE (`AclManager`)
- **TTL**: автоудаление просроченных файлов каждые 5 минут (`CleanupScheduler`)
- **Хранение**: локальная ФС с иерархией `storage/XX/<uuid>.enc` (`FileStorageService`)
- **Ключи**: мастер-ключ из переменной окружения `MASTER_KEY`, ключи файлов шифруются AES-GCM

## Запуск

### 1. PostgreSQL

Создайте БД и пользователя (если ещё нет):

- БД: `filemanadger_db`
- Пользователь: `filemanadger_user`
- Пароль укажите в `application-dev.yaml`.

### 2. Настройка

Скопируйте `src/main/resources/application-dev.yaml.example` в `src/main/resources/application-dev.yaml` и заполните `POSTGRES_PASSWORD`, `JWT_SECRET`, `MASTER_KEY` и `APP_ADMIN_PASSWORD`.

Если в `storage/` уже есть зашифрованные файлы, используйте тот же `MASTER_KEY`, иначе они не расшифруются.

### 3. Запуск на ПК

В корне проекта (PowerShell или CMD):

```powershell
cd путь\к\filemanadger
.\gradlew.bat bootRun
```

Дождитесь строки `Started FilemanadgerApplication`. Порт по умолчанию: **18080**.

- Вход: http://localhost:18080/
- Регистрация: http://localhost:18080/register.html
- Swagger: http://localhost:18080/swagger-ui.html

Остановка: `Ctrl+C` в том же окне терминала.

### 4. Доступ с телефона (та же Wi‑Fi)

1. Узнайте IP компьютера в Wi‑Fi: `ipconfig` → **IPv4** (например `192.168.0.100`).
2. Телефон подключите к **той же Wi‑Fi**, не только к мобильному интернету.
3. В браузере на телефоне: **http://192.168.0.100:18080/** (подставьте свой IP).
4. Если не открывается — разрешите порт **18080** в брандмауэре Windows (PowerShell от администратора):

```powershell
New-NetFirewallRule -DisplayName "Filemanadger 18080" -Direction Inbound -LocalPort 18080 -Protocol TCP -Action Allow
```

5. Для теста ChaCha20 войдите **не под admin**, загрузите файл **> 100 МБ** — телефон сам отправит мобильный User-Agent.

### Переменные окружения

- `POSTGRES_PASSWORD` — пароль пользователя PostgreSQL
- `JWT_SECRET` — случайная строка не короче 32 символов
- `MASTER_KEY` — 64 hex-символа (32 байта)
- `APP_ADMIN_USERNAME` / `APP_ADMIN_PASSWORD` — администратор; если пароль не задан, учётная запись не создаётся
- `MAIN_SERVICE_PORT` — порт (по умолчанию 18080)

## REST API (курсовая)

| Метод | Путь | Описание |
|-------|------|----------|
| POST | `/api/auth/login` | Вход, access + refresh token |
| POST | `/api/auth/refresh` | Обновление токенов |
| POST | `/api/auth/register` | Регистрация |
| POST | `/api/files/upload` | Загрузка файла (multipart) |
| GET | `/api/files/{id}` | Скачивание |
| GET | `/api/files` | Список доступных файлов |
| POST | `/api/files/{id}/share` | Выдача прав |
| DELETE | `/api/files/{id}` | Удаление |

Лабораторные CRUD-эндпоинты сохранены под `/api/v1/...` (метаданные users/files/shares).

## Правила шифрования

Файл `src/main/resources/encryption-rules.yaml` — приоритетные правила (уровень доступа ≥2 → ГОСТ, мобильное + файл >100 МБ → ChaCha20, и т.д.).

Лабораторная документация: `REST_API_RU.md`.
