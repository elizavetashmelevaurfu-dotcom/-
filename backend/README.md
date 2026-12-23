## Как запустить проект (Пошагово)

Шаг 1. Установите Docker
Убедитесь, что у вас запущен Docker Desktop.

Шаг 2. Клонируйте репозиторий

Шаг 3. Запустите Backend
Выполните следующую команду в корневой папке проекта (там, где лежит файл compose.yaml):

docker compose up --build


## Роли пользователей

- `BUYER` — покупатель: создаёт и ведёт свои анкеты, смотрит предложения застройщиков.
- `DEVELOPER` — застройщик: управляет своими ЖК и акциями, смотрит ленту анкет покупателей.

При регистрации (`POST /api/auth/register`) роль не указывается и остаётся `NULL`.
Назначение роли — отдельный запрос (после входа):

```
PATCH /api/users/me/role
Authorization: Bearer <token>
Content-Type: application/json

{"role": "BUYER"}
```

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
