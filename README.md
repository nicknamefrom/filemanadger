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
- Пароль задайте свой и укажите его в локальном конфиге (см. ниже).

Параметры подключения задаются в локальных файлах `.env` / `application-dev.yaml`, которые не коммитятся.

### 2. Локальные секреты

Скопируйте шаблоны и заполните значения:

- `src/main/resources/application-dev.yaml.example` → `src/main/resources/application-dev.yaml`
- `.env.example` → `.env` (опционально, если вы запускаете приложение с загрузкой переменных из `.env`)

Обязательно задайте:

- `POSTGRES_PASSWORD` — пароль пользователя PostgreSQL;
- `JWT_SECRET` — случайная строка не короче 32 символов;
- `MASTER_KEY` — 64 hex-символа (32 байта);
- `APP_ADMIN_PASSWORD` — пароль администратора; если оставить пустым, администратор автоматически создаваться не будет.

Файлы `application-dev.yaml`, `.env`, `logs/` и `storage/` добавлены в `.gitignore` и не должны попадать в репозиторий.
`MASTER_KEY` нельзя менять, если в `storage/` уже есть зашифрованные файлы — иначе они не расшифруются.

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

### Переменные (опционально)

- `MASTER_KEY` — 64 hex-символа (32 байта)
- `JWT_SECRET` — секрет для JWT
- `POSTGRES_PASSWORD` — пароль PostgreSQL
- `APP_ADMIN_USERNAME` / `APP_ADMIN_PASSWORD` — учётная запись администратора, создаваемая при старте (если пароль не задан, создание пропускается)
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
