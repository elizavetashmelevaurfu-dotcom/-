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

Swagger http://localhost:8080/swagger-ui/index.html#/
