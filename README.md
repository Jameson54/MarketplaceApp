# MarketplaceApp — игровой маркетплейс для Android

Это мой семестровый проект: мобильное приложение для игрового маркетплейса, где игроки выставляют на продажу дома, огороды, квартиры, гаражи и бизнесы на одном из 21 сервера, общаются в чате сервера и ведут профиль.

Проект состоит из двух частей:

| Часть | Где лежит | Что делает |
|---|---|---|
| Android-приложение | корень репозитория (`app/`) | клиент: вход, объявления, чат, профиль, настройки |
| Backend | папка `backend/` | REST API на Spring Boot + Kotlin |

Приложение работает только через мобильный клиент: вход и регистрация идут по логину и паролю, без сторонних сервисов и кодов подтверждения.

## Что умеет приложение

**Аккаунт**
- Регистрация: логин, пароль с подтверждением, игровой ник, телефон, серверы, по желанию ВКонтакте и Discord.
- Вход по логину и паролю. После успешного входа профиль и хеш пароля сохраняются в локальную БД, поэтому повторный вход работает и без сети.
- Выход из аккаунта.

**Профиль**
- Можно посмотреть логин, игровой ID, ник, контакты и серверы.
- Можно загрузить и сменить аватарку.
- Можно отредактировать ник, телефон, ВКонтакте, Discord и серверы.
- Профиль нельзя менять чаще одного раза в 14 дней — это проверяется и на сервере, и в приложении.

**Объявления**
- Создание объявления: категория (дом, огород, квартира, гараж, бизнес), сервер (01–21), название, описание, цена, фото или видео.
- Просмотр объявлений по серверу и категории.
- Список «Мои объявления» на главном экране и удаление своих объявлений.
- Счётчик просмотров.

**Чат по серверам**
- У каждого игрового сервера свой чат.
- Сообщения кешируются в Room и доступны офлайн, а при наличии сети синхронизируются с сервером.
- Свои сообщения визуально отличаются от чужих.

**Настройки**
- Смена пароля с проверкой текущего. Для этого нужна сеть, чтобы пароль не разошёлся с сервером.
- Пароль тоже можно менять не чаще одного раза в 14 дней.

**Офлайн-режим**
- Профиль, объявления, сообщения чата, настройки и метаданные TTL хранятся в Room (v4).
- Без сети показываются сохранённые данные, а созданные офлайн объявления и сообщения автоматически доотправляются, когда сеть появляется.

**Оформление**
- Тёмная игровая тема Obsidian Gold, вдохновлённая Hassle Online.
- Свой набор векторных иконок `AppIcons` без эмодзи.
- Bento-карточки статистики.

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
- PostgreSQL 17 для основного режима и встроенная H2 для локального запуска
- Порт `8080`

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
│   │   ├── local/               — Room v4: Entities, DAO, MarketplaceDatabase, CacheMeta (TTL)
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
├── src/main/resources/application-local.yml
├── db/
│   ├── schema.sql            — схема для чистой установки
│   └── migration_login.sql   — миграция старой БД на логин/пароль
├── start_backend.bat         — сборка JAR и запуск сервера
└── build.gradle.kts
```

## Как запустить

### Вариант 1 — в один клик из Android Studio (без PostgreSQL)

В папке `.run/` уже лежат готовые конфигурации запуска. Работают на Windows и macOS, PostgreSQL устанавливать не нужно.

1. Открываю папку `MarketplaceApp` в Android Studio и жду окончания Gradle Sync.
2. В списке конфигураций выбираю **`MarketplaceApp + Backend (All-in-One)`** и нажимаю **Run (▶)**. Одновременно стартуют backend на встроенной H2 (порт `8080`) и Android-приложение на эмуляторе.
3. Если нужно прогнать тесты — выбираю **`Unit Tests (17)`** и нажимаю **Run (▶)**.

Там же есть отдельная конфигурация **`Backend (Local H2)`** — удобно, если хочется запустить или остановить только сервер. Например, на защите можно нажать **Stop ■** и показать офлайн-режим.

### Вариант 2 — вручную через скрипт

На Windows достаточно запустить `ЗАПУСК_BACKEND.bat` в корне проекта — он вызывает `backend\start_backend.bat`.

Скрипт сам:
- остановит старый процесс на порту `8080`, если он остался;
- соберёт JAR;
- если в `backend\.env` нет настроек PostgreSQL, запустит backend на встроенной H2 (профиль `local`);
- если `.env` заполнен — подключится к PostgreSQL.

На macOS/Linux то же самое делает `./backend/start_backend.sh`. Для принудительного локального режима можно добавить `--local`.

После запуска в консоли должно появиться `Started BackendApplicationKt`. Сервер слушает порт `8080`. Окно с backend нужно оставить открытым, пока пользуешься приложением.

### Вариант 3 — вручную с PostgreSQL

1. Ставлю PostgreSQL 17 (порт `5432`).
2. Создаю базу `marketplace_db` и отдельную роль для приложения с правами только на эту БД. Суперпользователя `postgres` лучше не использовать.
3. Применяю схему от владельца БД:

   ```powershell
   psql -h <адрес_БД> -U <владелец_БД> -d marketplace_db -f backend/db/schema.sql
   ```

   Потом выдаю роли приложения права (замени `app_user` на своё имя роли):

   ```sql
   GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO app_user;
   GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO app_user;
   ```

   Если осталась старая база с устаревшими колонками, один раз применяю миграцию:

   ```powershell
   psql -h <адрес_БД> -U <владелец_БД> -d marketplace_db -f backend/db/migration_login.sql
   ```

   Миграция переносит логины в колонку `login`, связывает старые объявления с пользователями и удаляет неиспользуемые таблицы.

4. Создаю `backend\.env` по образцу `backend\.env.example`:

   ```dotenv
   DB_URL=jdbc:postgresql://<адрес_БД>:5432/marketplace_db
   DB_USERNAME=<пользователь_БД>
   DB_PASSWORD=<пароль_БД>
   ```

   Файл `.env` добавлен в `.gitignore`, коммитить его не нужно. Вместо `.env` можно задать переменные окружения вручную.

5. Запускаю backend:

   ```powershell
   cd backend
   .\gradlew.bat bootJar
   java -jar build\libs\backend-0.0.1-SNAPSHOT.jar
   ```

Backend читает `DB_URL`, `DB_USERNAME` и `DB_PASSWORD` из окружения (см. `backend/src/main/resources/application.yml`).

## Как запустить Android-приложение

1. Открываю папку `MarketplaceApp` в Android Studio и жду синхронизации Gradle.
2. Запускаю эмулятор или подключаю устройство.
3. Нажимаю **Run**.

Адрес backend задан в `app/src/main/java/com/example/marketplaceapp/data/api/RetrofitClient.kt`:

```kotlin
const val BASE_URL = "http://10.0.2.2:8080/"
```

`10.0.2.2` — это адрес компьютера из Android-эмулятора. Если запускаю на реальном телефоне, меняю его на IP компьютера в локальной сети, например `http://192.168.1.100:8080/`. Телефон и ПК должны быть в одной сети, а порт `8080` — открыт в брандмауэре Windows.

Собрать APK из консоли:

```powershell
.\gradlew.bat assembleDebug
```

Готовый файл появится здесь: `app/build/outputs/apk/debug/app-debug.apk`.

После обновления с прошлой версии локальная БД Room пересоздаётся (версия схемы 4, `fallbackToDestructiveMigration`), так что старый кеш на телефоне очистится.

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
| POST | `/api/media/upload` | загрузка фото или видео для объявления |

Аутентификация упрощённая, без токенов: сервер проверяет логин и пароль и возвращает профиль пользователя с его `userId`. Пароли хранятся как SHA-256-хеш. Офлайн-вход по локальному хешу — осознанное учебное упрощение, так что выставлять backend в открытый интернет без нормальной авторизации и BCrypt не стоит.

История чата сохраняется в БД (`chat_messages` в PostgreSQL или локальной H2) и кешируется в Room на клиенте. Загруженные файлы лежат в `backend/uploads`.

## Как всё устроено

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

Что где искать, если проверяешь по критериям:

| Критерий | Где смотреть в коде |
|---|---|
| **1. MVVM, UiState, Event, Repository** | `create/CreateViewModel.kt`, `profile/EditProfileViewModel.kt`, `listings/ListingsViewModel.kt`, `data/repository/*Repository.kt`, `di/AppContainer.kt` |
| **2. Retrofit, Coroutines, Result, ошибки/загрузка** | `data/api/ApiService.kt`, `data/api/RetrofitClient.kt`, `data/Result.kt`, `data/NetworkError.kt`, проброс `CancellationException` во всех репозиториях |
| **3. StateFlow, поворот экрана, Navigation** | `collectAsStateWithLifecycle()` во всех экранах; `ViewModel` + `rememberSaveable`; `navigation/Screen.kt` (аргументы типизированы через `navArgument`/`NavType.LongType` и `NavType.StringType`), `MainActivity.kt` (`saveState`/`restoreState`) |
| **4. Кэш, офлайн-режим, TTL и синхронизация** | `data/local/MarketplaceDatabase.kt` (v4), `Daos.kt` (`replaceSynced*`, `CacheMetaDao`), `ListingRepository.kt` (`refreshServerListings`, `syncPendingListings`), `ChatRepository.kt`, `data/SessionManager.kt` |
| **5. Качество UI/UX, компоненты, тесты** | `ui/components/Common.kt`, `ListingCard.kt`, `ui/icons/AppIcons.kt`, `ui/theme/*`, 17 unit-тестов в `app/src/test/...` (`./gradlew :app:testDebugUnitTest`) |

## Что показываю на защите (3–4 минуты)

1. Запускаю backend (`./backend/start_backend.sh --local` или `ЗАПУСК_BACKEND.bat`, либо с PostgreSQL) и открываю приложение.
2. Регистрируюсь или вхожу, показываю главный экран с Bento-статистикой и каталог по серверам и категориям.
3. Создаю объявление с фото: показываю превью и то, что форма не сбрасывается при повороте экрана. Раскрытые карточки тоже сохраняются.
4. Останавливаю backend и перезапускаю приложение. Профиль, каталог и чат открываются из Room с офлайн-плашкой. Создаю объявление без сети — оно сохраняется в Room (`isSynced = false`).
5. Снова запускаю backend и нажимаю «Обновить». Офлайн-объявление автоматически синхронизируется с сервером (`syncPendingListings`), а чат подгружает историю из БД.

## Если что-то не работает

- **«Нет соединения с сервером»** — проверь, что backend запущен и слушает порт `8080`. Для эмулятора нужен адрес `10.0.2.2`, для реального телефона — IP компьютера.
- **`DB_URL is not set` / `DB_USERNAME is not set` / `DB_PASSWORD is not set`** — если PostgreSQL не настроен, `start_backend.bat` и `start_backend.sh` сами запускают backend на встроенной H2. Если нужен PostgreSQL — создай `backend\.env` по образцу `backend\.env.example` или задай переменные окружения.
- **Порт `8080` занят** — скрипты запуска сами останавливают старый процесс на этом порту. Но если backend запускался вручную, старый экземпляр лучше закрыть.
- **Ошибка регистрации «Этот логин уже занят»** — выбери другой логин.
- **Не получается войти после переустановки приложения** — локальный кеш пуст, но вход идёт через сервер по логину и паролю.
