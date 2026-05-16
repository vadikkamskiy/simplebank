# Simple Bank REST

REST API для управления банковскими картами по ТЗ: JWT-аутентификация, роли `ADMIN` и `USER`, CRUD карт для администратора, просмотр своих карт с поиском и пагинацией, запрос блокировки, баланс и переводы между своими картами.

## Стек

- Java 17
- Spring Boot
- Spring Security + JWT
- Spring Data JPA
- PostgreSQL
- Liquibase
- Docker Compose
- Swagger / OpenAPI

## Запуск

1. Поднять PostgreSQL:

```bash
docker compose up -d
```

2. Запустить приложение:

```bash
./gradlew bootRun
```

Для Windows:

```powershell
.\gradlew.bat bootRun
```

3. Swagger UI:

```text
http://localhost:8080/swagger-ui/index.html
```

OpenAPI-файл лежит в `docs/openapi.yaml`.

## Тесты

```bash
./gradlew test
```

## Основные endpoint'ы

- `POST /auth/register` - регистрация пользователя
- `POST /auth/login` - получение JWT
- `GET /admin/users` - список пользователей
- `POST /admin/users` - создание пользователя администратором
- `POST /admin/users/{id}/block` - блокировка пользователя
- `DELETE /admin/users/{id}` - удаление пользователя
- `GET /admin/accounts/pending` - счета на подтверждение
- `POST /cards/admin` - создание карты администратором
- `GET /cards/admin` - список всех карт с фильтрацией и пагинацией
- `POST /cards/admin/{id}/block` - блокировка карты
- `POST /cards/admin/{id}/activate` - активация карты
- `DELETE /cards/admin/{id}` - удаление карты
- `GET /cards/my` - список своих карт с поиском и пагинацией
- `POST /cards/my/{id}/block-request` - запрос блокировки карты
- `GET /cards/my/{id}/balance` - баланс карты
- `POST /cards/my/transfer` - перевод между своими картами
- `GET /user/me` - текущий пользователь
- `GET /accounts/me` - текущий счет пользователя
- `POST /accounts` - запрос на создание счета

## Тестовый администратор

Администратор создается миграцией:

```text
admin@bank.com
```

Пароль зависит от bcrypt-хеша в Liquibase seed-миграции.
