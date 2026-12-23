## Как запустить проект (Пошагово)

Шаг 1. Установите Docker
Убедитесь, что у вас запущен Docker Desktop.

Шаг 2. Клонируйте репозиторий

Шаг 3. Запустите Backend
Выполните следующую команду в корневой папке проекта (там, где лежит файл compose.yaml):

docker compose up --build

Тесты:

docker compose --profile test run --rm --build tests


## Запуск тестов в Docker

Тесты запускаются в отдельном контейнере (сервис `tests`, профиль `test`).
Они используют H2, поэтому PostgreSQL для тестов не требуется:

```
docker compose --profile test run --rm --build tests
```

Команда собирает target `test` из `Dockerfile` и прогоняет все тесты через Maven.
Контейнер возвращает код 0 при успехе и ненулевой код при падении.
Обычный `docker compose up` тесты не запускает.


## Роли пользователей

- `BUYER` — покупатель: создаёт и ведёт свои анкеты, смотрит предложения застройщиков.
- `DEVELOPER` — застройщик: управляет своими ЖК и акциями, смотрит ленту анкет покупателей.

При регистрации (`POST /api/auth/register`) роль не указывается и остаётся `NULL`.
Назначение роли — отдельный запрос (после входа):

Роль назначается один раз; повторный запрос с той же ролью безопасен, смена роли запрещена (409).
Текущий пользователь вместе с ролью: `GET /api/users/me`.

Пока роль не назначена, ролевые эндпоинты недоступны (403).

| Сервис / эндпоинты | Роль |
|---|---|
| `QuestionnaireService` — `POST/PUT/DELETE /api/questionnaire`, `GET /api/questionnaire/my`, `GET /api/questionnaire/{id}` | `BUYER` |
| `QuestionnaireFeedService` — `GET /api/questionnaire` (лента анкет) | `DEVELOPER` |
| `PromotionService` — `POST/PUT/DELETE /api/promotions`, активация/деактивация | `DEVELOPER` |
| `ResidentialComplexService` — `POST/PUT/DELETE /api/complexes`, `GET /api/complexes/my`, загрузка/удаление файлов | `DEVELOPER` |
| `PromotionCatalogService`, `ResidentialComplexCatalogService` — read-only просмотр акций, ЖК, рендера и презентации | `BUYER` или `DEVELOPER` |
| `ChatService` — `/api/chats/**` | `BUYER` или `DEVELOPER` |

## Чат между покупателем и застройщиком

Чат доступен пользователям с ролью `BUYER` или `DEVELOPER`.
На пару «покупатель — застройщик» создаётся один диалог; повторный запрос возвращает существующий.
Сообщения текстовые, до 2000 символов. REST + polling (без WebSocket).

Покупатель начинает диалог с застройщиком по ЖК (застройщик берётся из `owner` ЖК):

```http
POST /api/chats
{"complexId": "<uuid ЖК>"}
```

Либо напрямую с застройщиком:

```http
POST /api/chats
{"developerId": "<uuid застройщика>"}
```

Застройщик начинает диалог из активной анкеты покупателя:

```http
POST /api/chats
{"questionnaireId": 123}
```

Основные эндпоинты:

| Метод | Эндпоинт | Описание |
|---|---|---|
| `GET` | `/api/chats` | диалоги текущего пользователя |
| `POST` | `/api/chats` | создать или получить существующий диалог |
| `GET` | `/api/chats/{id}/messages?beforeId=&afterId=&limit=30` | история сообщений (пагинация) |
| `POST` | `/api/chats/{id}/messages` | отправить сообщение `{"text":"..."}` |
| `POST` | `/api/chats/{id}/read` | отметить диалог прочитанным |
| `GET` | `/api/chats/unread` | общее количество непрочитанных |

Читать и писать в диалог могут только его участники. Для polling новых сообщений используйте `afterId`.

Swagger http://localhost:8080/swagger-ui/index.html#/
