# Ссылки на Swagger и OpenAPI (filemanadger)

Базовый URL приложения: `http://localhost:{PORT}`  
Порт задаётся переменной **`MAIN_SERVICE_PORT`** (в `application.yaml` по умолчанию **18080**). Подставьте свой порт вместо `{PORT}`.

## Swagger UI (интерактивная документация)

| Описание | Относительный путь | Пример (порт 18080) |
|----------|-------------------|-------------------|
| Основная страница UI | `/swagger-ui/index.html` | http://localhost:18080/swagger-ui/index.html |
| Редирект на UI | `/swagger-ui.html` | http://localhost:18080/swagger-ui.html |

## OpenAPI (сырая спецификация)

| Описание | Относительный путь | Пример (порт 18080) |
|----------|-------------------|-------------------|
| Спецификация JSON | `/v3/api-docs` | http://localhost:18080/v3/api-docs |
| Спецификация YAML | `/v3/api-docs.yaml` | http://localhost:18080/v3/api-docs.yaml |

## Быстрый список (скопировать под свой порт)

```
http://localhost:{PORT}/swagger-ui/index.html
http://localhost:{PORT}/swagger-ui.html
http://localhost:{PORT}/v3/api-docs
http://localhost:{PORT}/v3/api-docs.yaml
```

Включение и выключение UI и API-docs настраивается в `application.yaml`: `springdoc.swagger-ui.enabled`, `springdoc.api-docs.enabled`.
