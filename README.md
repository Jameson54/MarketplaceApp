# MarketplaceApp — игровой маркетплейс (Android)

Мобильное приложение для игрового маркетплейса: игроки размещают объявления о покупке и продаже игрового имущества (дома, огороды, квартиры, гаражи, бизнес) на одном из 21 игровых серверов, общаются в чате сервера и ведут профиль.

Проект состоит из двух частей:

| Часть | Расположение | Назначение |
|---|---|---|
| Android-приложение | этот проект (`MarketplaceApp`) | клиент для пользователя: вход, объявления, чат, профиль, настройки |
| Backend | папка `backend` в этом репозитории | REST API на Spring Boot + PostgreSQL |

Приложение работает только через мобильный клиент: вход и регистрация выполняются по логину и паролю, без сторонних сервисов и кодов подтверждения.

---

## Возможности

- **Аккаунт**
  - регистрация: логин, пароль с подтверждением, игровой ник, телефон, серверы, при желании ВКонтакте и Discord;
  - вход по логину и паролю; после успешного входа профиль и хеш пароля сохраняются в локальную БД, поэтому повторный вход работает и без сети;
  - выход из аккаунта.
- **Профиль**
  - просмотр логина, игрового ID, ника, контактов и серверов;
  - загрузка и смена аватарки;
  - редактирование профиля (ник, телефон, ВКонтакте, Discord, серверы);
  - ограничение на изменение профиля — не чаще одного раза в 14 дней (проверяется на сервере и в приложении).
- **Объявления**
  - создание объявления: категория (дом, огород, квартира, гараж, бизнес), сервер (01–21), название, описание, цена, фото/видео;
  - просмотр объявлений по серверу и категории;
  - список «Мои объявления» на главном экране и удаление своих объявлений;
  - счётчик просмотров.
- **Чат по серверам**
  - у каждого игрового сервера свой чат;
  - сообщения кешируются в Room и доступны офлайн, при наличии сети синхронизируются с сервером;
  - собственные сообщения визуально отличаются.
- **Настройки**
  - смена пароля с проверкой текущего пароля (требует подключения к сети, чтобы не расходиться с сервером);
  - смена пароля доступна не чаще одного раза в 14 дней.
- **Офлайн-first**
  - профиль, объявления, сообщения чата, настройки и метаданные TTL хранятся в Room (v4);
  - при отсутствии сети показываются сохранённые данные, а созданные офлайн объявления и сообщения чата автоматически доотправляются при появлении сети.
- **Оформление**
  - тёмная игровая тема Obsidian Gold (вдохновлённая Hassle Online), собственный набор векторных иконок `AppIcons` без эмодзи, Bento-карточки статистики.

---

## Технологии

**Android**
- Kotlin 2.0.21, Jetpack Compose (Material 3), Navigation Compose
- MVVM: `UiState` + `StateFlow` + события `onEvent(...)`, Repository
- Retrofit 2 + Gson + OkHttp Logging
- Room 2.6.1 (KSP) — локальная БД
- DataStore Preferences — хранение сессии
- Kotlin Coroutines / Flow
- Coil — загрузка изображений
- minSdk 24, compileSdk 35, targetSdk 34, JDK 17

**Backend**
- Kotlin 2.3.21, Spring Boot 4.1.1 (Web MVC, Data JPA, Validation)
- PostgreSQL 17, Hibernate (`ddl-auto: none`)
- Порт `8080`

---

## Структура проекта

```
MarketplaceApp/
├── app/src/main/java/com/example/marketplaceapp/
│   ├── MainActivity.kt          — точка входа, проверка сессии, NavHost, нижняя навигация
│   ├── MarketplaceApplication.kt
│   ├── auth/                    — вход и регистрация (LoginScreen, AuthViewModel)
│   ├── home/                    — главный экран
│   ├── listings/                — каталог объявлений по серверу и категории
│   ├── create/                  — создание объявления
│   ├── profile/                 — профиль и редактирование профиля
│   ├── chat/                    — чат по серверам
│   ├── settings/                — настройки и смена пароля
│   ├── session/                 — SessionViewModel (сессия пользователя)
│   ├── navigation/              — маршруты Screen
│   ├── ui/                      — тема, общие компоненты (включая ListingCard), новогодние эффекты
│   ├── data/
│   │   ├── api/                 — RetrofitClient, ApiService
│   │   ├── model/               — DTO и категории
│   │   ├── local/               — Room v3: Entities, DAO, MarketplaceDatabase, CacheMeta (TTL)
│   │   ├── repository/          — Session/Auth/User/Listing/Chat/SettingsRepository
│   │   ├── SessionManager.kt    — сессия в DataStore
│   │   └── Result.kt, NetworkError.kt
│   ├── di/AppContainer.kt       — ручной DI
│   └── util/                    — PriceFormatter, HashUtils, DateUtils, GameServers, MediaFileHelper
├── app/build.gradle.kts
├── build.gradle.kts
└── ЗАПУСК_BACKEND.bat           — запуск backend одним кликом
```

Backend:

```
backend/
├── src/main/kotlin/com/marketplace/backend/
│   ├── controller/  — AuthController, UserController, ListingController, ChatController, MediaController
│   ├── service/     — AuthService, UserService, ListingService
│   ├── repository/  — JPA-репозитории
│   ├── entity/      — User, Listing, ListingView
│   └── dto/         — DTO запросов и ответов
├── .env.example              — шаблон переменных окружения для подключения к БД
├── src/main/resources/application.yml
├── db/
│   ├── schema.sql            — схема для чистой установки
│   └── migration_login.sql   — миграция старой БД на логин/пароль
├── start_backend.bat         — сборка JAR и запуск сервера
└── build.gradle.kts
```

---

## Запуск

### Быстрый запуск в 1 клик из Android Studio (рекомендуется)

В папке `.run/` настроены готовые конфигурации запуска для Android Studio (работают на Windows и macOS без установки PostgreSQL):
1. Откройте папку `MarketplaceApp` в Android Studio и дождитесь Gradle Sync.
2. В верхнем списке конфигураций выберите **`MarketplaceApp + Backend (All-in-One)`** и нажмите **Run (▶)** — одновременно запустятся backend (на встроенной БД H2, порт `8080`) и Android-приложение на эмуляторе.
3. Для запуска всех 17 unit-тестов выберите **`Unit Tests (17)`** и нажмите **Run (▶)**.

### 1. Требования (для ручного запуска с PostgreSQL)

- Android Studio (JDK 17) и Android SDK 34; эмулятор или реальное устройство (Android 7.0+).
- JDK 17 для backend.
- PostgreSQL 17 (порт `5432`).

### 2. База данных и доступы

Backend не хранит логин и пароль БД в репозитории: он читает переменные окружения `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` (см. `backend/src/main/resources/application.yml`).

1. Создайте файл `backend/.env` на основе `backend/.env.example`:

   ```dotenv
   DB_URL=jdbc:postgresql://<адрес_БД>:5432/marketplace_db
   DB_USERNAME=<пользователь_БД>
   DB_PASSWORD=<пароль_БД>
   ```

   Файл `.env` добавлен в `.gitignore` — не коммитьте его. Вместо `.env` можно задать переменные окружения вручную.

2. Подготовьте PostgreSQL:
   - Создайте БД `marketplace_db` и отдельную роль для приложения с правами только на эту БД (не используйте суперпользователя `postgres`).
   - Чистая установка схемы от владельца БД:

     ```powershell
     psql -h <адрес_БД> -U <владелец_БД> -d marketplace_db -f backend/db/schema.sql
     ```

     Затем выдайте роли приложения права (замените `app_user` на имя своей роли):

     ```sql
     GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO app_user;
     GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO app_user;
     ```

   - Если у вас осталась старая база с устаревшими колонками, один раз примените миграцию от владельца БД:

     ```powershell
     psql -h <адрес_БД> -U <владелец_БД> -d marketplace_db -f backend/db/migration_login.sql
     ```

     Миграция переносит логины в колонку `login`, связывает старые объявления с пользователями и удаляет неиспользуемые таблицы.

### 3. Backend

Самый простой способ на Windows — запустить `ЗАПУСК_BACKEND.bat` в корне Android-проекта (он вызывает `backend\start_backend.bat`). На macOS/Linux — запустить `./backend/start_backend.sh`. Скрипт подхватит `backend/.env`, соберёт JAR и запустит сервер.

Вручную (переменные `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` должны быть заданы в окружении):

```powershell
cd backend
.\gradlew.bat bootJar
java -jar build\libs\backend-0.0.1-SNAPSHOT.jar
```

Признак успешного запуска в консоли: `Started BackendApplicationKt`. Сервер слушает порт `8080`.

Окно с backend должно оставаться открытым, пока вы пользуетесь приложением. Закрытие окна останавливает сервер.

### 4. Android-приложение

1. Откройте папку `MarketplaceApp` в Android Studio и дождитесь синхронизации Gradle.
2. Запустите эмулятор (или подключите устройство).
3. Нажмите **Run**.

Адрес backend задан в `app/src/main/java/com/example/marketplaceapp/data/api/RetrofitClient.kt`:

```kotlin
const val BASE_URL = "http://10.0.2.2:8080/"
```

- `10.0.2.2` — это адрес компьютера из Android-эмулятора.
- Для реального устройства замените его на IP компьютера в локальной сети (например, `http://<IP_компьютера>:8080/`), телефон и ПК должны быть в одной сети, а порт 8080 — разрешён в брандмауэре Windows.

Сборка APK из командной строки:

```powershell
.\gradlew.bat assembleDebug
```

Готовый файл: `app/build/outputs/apk/debug/app-debug.apk`.

> После обновления приложения с прежней версии локальная БД Room пересоздаётся (версия схемы 4, `fallbackToDestructiveMigration`), поэтому старый локальный кеш будет очищен.

---

## API backend

| Метод | Путь | Назначение |
|---|---|---|
| POST | `/api/auth/register` | регистрация: `login`, `password`, `nickname`, `phone`, `vkLink?`, `discord?`, `servers` |
| POST | `/api/auth/login` | вход по `login` и `password` |
| POST | `/api/auth/change-password/{userId}` | смена пароля (`oldPassword`, `newPassword`) |
| GET | `/api/users/{userId}` | профиль пользователя |
| PUT | `/api/users/{userId}` | обновление профиля |
| POST | `/api/users/{userId}/avatar` | загрузка аватарки (multipart, поле `file`) |
| POST | `/api/listings` | создание объявления |
| GET | `/api/listings/user/{userId}` | объявления пользователя |
| GET | `/api/listings/server?server=01&category=дом` | объявления сервера и категории |
| POST | `/api/listings/{id}/view?userId={userId}` | регистрация уникального просмотра объявления |
| DELETE | `/api/listings/{id}` | удаление объявления |
| GET | `/api/chat/messages?server=01&userId={userId}` | сообщения чата сервера |
| POST | `/api/chat/messages` | отправка сообщения |
| POST | `/api/media/upload` | загрузка фото/видео для объявления |

Аутентификация упрощённая (без токенов): сервер проверяет логин и пароль и возвращает профиль пользователя с его `userId`. Пароли хранятся в виде SHA-256-хеша (офлайн-вход по локальному хешу — осознанное учебное упрощение; не выставляйте backend в открытый интернет без полноценной авторизации и BCrypt).

История чата сохраняется в БД (`chat_messages` в PostgreSQL / локальной H2) и кэшируется в Room на клиенте. Загруженные файлы сохраняются в `backend/uploads`.

---

## Архитектура и соответствие критериям оценки

```text
Compose UI (Screens + Components)
        │  collectAsStateWithLifecycle() / onEvent(Event)
        ▼
ViewModel (UiState data class + StateFlow + viewModelScope)
        │  только репозитории (Single Source of Truth)
        ▼
Repository (cache-first + TTL 2 мин + syncPending + Result<T>)
     ├── Room (users, listings, chat_messages, app_settings, cache_meta)
     ├── DataStore Preferences (SessionManager)
     └── Retrofit 2 + OkHttp (ApiService → Spring Boot REST API)
```

| Критерий | Где смотреть в коде |
|---|---|
| **1. MVVM, UiState, Event, Repository** | `create/CreateViewModel.kt`, `profile/EditProfileViewModel.kt`, `listings/ListingsViewModel.kt`, `data/repository/*Repository.kt`, `di/AppContainer.kt` |
| **2. Retrofit, Coroutines, Result, ошибки/загрузка** | `data/api/ApiService.kt`, `data/api/RetrofitClient.kt`, `data/Result.kt`, `data/NetworkError.kt`, проброс `CancellationException` во всех репозиториях |
| **3. StateFlow, поворот экрана, Navigation** | `collectAsStateWithLifecycle()` во всех экранах; `ViewModel` + `rememberSaveable`; `navigation/Screen.kt` (аргументы типизированы через `navArgument`/`NavType.LongType` и `NavType.StringType`), `MainActivity.kt` (`saveState`/`restoreState`) |
| **4. Кэш, офлайн-режим, TTL и синхронизация** | `data/local/MarketplaceDatabase.kt` (v4), `Daos.kt` (`replaceSynced*`, `CacheMetaDao`), `ListingRepository.kt` (`refreshServerListings`, `syncPendingListings`), `ChatRepository.kt`, `data/SessionManager.kt` |
| **5. Качество UI/UX, компоненты, тесты** | `ui/components/Common.kt`, `ListingCard.kt`, `ui/icons/AppIcons.kt`, `ui/theme/*`, 17 unit-тестов в `app/src/test/...` (`./gradlew :app:testDebugUnitTest`) |

### Сценарий демонстрации на защите (3–4 минуты)
1. Запустить backend (`./backend/start_backend.sh --local` или с PostgreSQL) и открыть приложение.
2. Зарегистрироваться (или войти), показать главный экран с Bento-статистикой и каталог по серверам/категориям.
3. Создать объявление с фото (показать превью и форму через `CreateUiState`), повернуть экран — данные формы и раскрытые карточки сохраняются.
4. Остановить backend: перезапустить приложение → профиль, каталог и чат открываются из Room с офлайн-плашкой; создать объявление без сети → оно сохраняется в Room (`isSynced = false`).
5. Снова запустить backend и нажать «Обновить» → офлайн-объявление автоматически синхронизируется с сервером (`syncPendingListings`), а чат подгружает историю из БД.

---

## Как пользоваться

1. Запустите backend.
2. Запустите приложение на эмуляторе.
3. На экране входа нажмите «Нет аккаунта? Зарегистрироваться», придумайте логин и пароль (минимум 6 символов), заполните ник, телефон и выберите серверы.
4. После регистрации откроется главный экран. Создавайте объявления, просматривайте объявления других игроков, общайтесь в чате серверов, редактируйте профиль и настройки.

---

## Возможные проблемы

- **«Нет соединения с сервером»** — проверьте, что backend запущен и слушает порт 8080; для эмулятора используется `10.0.2.2`, для реального устройства — IP компьютера.
- **Backend пишет `DB_URL is not set` / `DB_USERNAME is not set` / `DB_PASSWORD is not set`** — если PostgreSQL не настроен, `start_backend.bat` / `start_backend.sh` автоматически запускают backend на встроенной H2. Для PostgreSQL создайте `backend/.env` по образцу `backend/.env.example` (или задайте переменные окружения) и запустите снова.
- **Ошибка регистрации «Этот логин уже занят»** — выберите другой логин.
- **Порт 8080 занят** — `start_backend.bat` сам останавливает процесс на этом порту; также можно закрыть старый экземпляр backend.
- **Не удаётся войти после переустановки приложения** — локальный кеш пуст, но вход выполняется через сервер по логину и паролю.
