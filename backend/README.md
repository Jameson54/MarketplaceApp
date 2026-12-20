# Marketplace Backend

REST API для мобильного приложения MarketplaceApp (игровой маркетплейс).

- Kotlin 2.3.21, Spring Boot 4.1.1 (Web MVC, Data JPA, Validation)
- PostgreSQL 17, `ddl-auto: none`
- Порт `8080`

## Настройка подключения к БД

Параметры подключения не хранятся в репозитории. Backend читает переменные окружения `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` (см. `src/main/resources/application.yml`).

1. Скопируйте `.env.example` в `.env` и укажите свои значения:

   ```powershell
   Copy-Item .env.example .env
   ```

   ```dotenv
   DB_URL=jdbc:postgresql://<адрес_БД>:5432/marketplace_db
   DB_USERNAME=<пользователь_БД>
   DB_PASSWORD=<пароль_БД>
   ```

   Файл `.env` добавлен в `.gitignore` — не коммитьте его. Вместо `.env` можно задать эти переменные окружения вручную.

2. Подготовьте базу данных (PostgreSQL должен быть запущен):
   - Создайте базу `marketplace_db` и отдельную роль для приложения с правами только на эту базу.
   - Чистая установка схемы (от владельца БД):

     ```powershell
     psql -h <адрес_БД> -U <владелец_БД> -d marketplace_db -f db/schema.sql
     ```

     Затем выдайте роли приложения права (замените `app_user` на имя своей роли):

     ```sql
     GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO app_user;
     GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO app_user;
     ```

   - Перевод старой базы на логин/пароль (один раз, от владельца БД):

     ```powershell
     psql -h <адрес_БД> -U <владелец_БД> -d marketplace_db -f db/migration_login.sql
     ```

## Запуск

### Быстрый запуск без PostgreSQL (локальный профиль `local` на H2)
- Из **Android Studio**: выберите конфигурацию **`Backend (Local H2)`** или **`MarketplaceApp + Backend (All-in-One)`** и нажмите **Run (▶)**.
- Из терминала:
  - macOS / Linux: `./start_backend.sh --local` (или `./gradlew bootRunLocal`)
  - Windows: `.\gradlew.bat bootRunLocal`

### Запуск с PostgreSQL
Запустите `start_backend.bat` (Windows) или `./start_backend.sh` (macOS/Linux) — скрипт подхватит `.env`, освободит порт 8080, соберёт JAR и запустит сервер. Либо вручную:

```powershell
.\gradlew.bat bootJar
java -jar build\libs\backend-0.0.1-SNAPSHOT.jar
```

При ручном запуске переменные `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` должны быть заданы в окружении.

Сервер готов, когда в логе появится `Started BackendApplicationKt`; он слушает порт `8080`.

## Основные эндпоинты

- `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/auth/change-password/{userId}`
- `GET|PUT /api/users/{userId}`, `POST /api/users/{userId}/avatar`
- `POST /api/listings`, `GET /api/listings/user/{userId}`, `GET /api/listings/server`, `POST /api/listings/{id}/view`, `DELETE /api/listings/{id}`
- `GET|POST /api/chat/messages` (сообщения сохраняются в таблице `chat_messages` в БД)
- `POST /api/media/upload`, раздача файлов `/uploads/**`

## Безопасность

- Не публикуйте `.env`, `uploads/` и содержимое `.idea/` — они добавлены в `.gitignore`.
- Пароли пользователей хранятся в виде SHA-256-хеша.
- В API нет токенов авторизации: это учебный проект. Не выставляйте сервер в открытый интернет без добавления аутентификации и ограничения прав на изменение данных.

Подробное описание приложения и инструкция по запуску — в `README.md` Android-проекта.
