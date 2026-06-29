# Deduplication Service

REST API сервис с дедупликацией запросов. Принимает произвольный JSON,
обрабатывает его асинхронно через очередь статусов. При повторной подаче
одинакового запроса возвращает id уже существующего вместо создания нового.

## Технологии

- Java 17
- Spring Boot 3.5
- Spring Data JPA + Hibernate
- PostgreSQL 16

## Запуск через Docker

```bash
cp .env.example .env
# заполнить .env своими значениями

docker-compose up --build
```

## Запуск локально

1. Создать БД: `CREATE DATABASE deduplicationdb;`
2. Задать переменные окружения (см. `.env.example`)
3. Запустить `DeduplicationServiceApplication.java` в IntelliJ IDEA

## API Endpoints

| Метод | URL | Описание |
|-------|-----|----------|
| POST | /api/requests | Подать запрос |
| GET | /api/requests/{id}/status | Получить текущий статус |

## Пример запроса

```json
POST /api/requests
{
    "data": "тестовый запрос",
    "value": 123
}
```

### Ответ — новый запрос
```json
{
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "status": "ACCEPTED",
    "duplicate": false,
    "duplicateCount": 0
}
```

### Ответ — дубликат
```json
{
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "status": "DUPLICATE",
    "duplicate": true,
    "duplicateCount": 1
}
```

## Статусы обработки

| Статус | Описание |
|--------|----------|
| ACCEPTED | Принят в систему |
| VALIDATING | Валидация данных |
| PROCESSING | Обработка |
| FINALIZING | Финализация |
| COMPLETED | Завершён успешно |
| FAILED | Ошибка (невалидный JSON) |

## Дедупликация

Уникальность запроса определяется по SHA-256 хешу от содержимого.
Дедупликация работает только пока запрос в нетерминальном статусе
(не COMPLETED и не FAILED). При обнаружении дубля увеличивается
счётчик `duplicateCount`.


## Автор

Арина Павлова — [github.com/inugn](https://github.com/inugn)