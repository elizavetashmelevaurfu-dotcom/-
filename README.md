# ПЕНАТЫ — бэкенд + фронтенд

## Запуск
**1. Бэкенд** (папка `backend`, нужен Docker):
```
cd backend
docker compose up --build        # Postgres + Spring Boot на http://localhost:8080
```
Swagger: http://localhost:8080/swagger-ui/index.html

**2. Фронтенд** (папка `frontend`, нужен Node 18+):
```
cd frontend
npm install
npm start                        # http://localhost:3000
```
Адрес бэкенда задаётся в `frontend/.env` (`REACT_APP_API_URL`). Разрешённые для CORS адреса фронта —
`application.cors.allowed-origins` в `backend/src/main/resources/application.yml` или переменная `CORS_ALLOWED_ORIGINS`.

## Какой экран с каким API связан
| Экран | Эндпоинты |
|---|---|
| Вход / регистрация | `POST /api/auth/login` (логин или email), `POST /api/auth/register` |
| «Я ищу ПЕНАТЫ» → анкета | `GET /api/questionnaire/my`, `POST` / `PUT /api/questionnaire[/{id}]` |
| «Предложения от застройщиков» | `GET /api/promotions`, `GET /api/complexes/{id}/render` |
| «Я застройщик» → ЖК | `POST /api/complexes`, `POST /api/complexes/{id}/render` и `/presentation`, `POST /api/promotions` |
| Мои ЖК | `GET /api/complexes/my` |
| Анкеты (лента застройщика) | `GET /api/questionnaire` |

## Что не хранится на сервере (осознанно)
- «Понравился/просмотрен» у ЖК и «предложение отправлено» у анкеты — в `localStorage` (эндпоинтов на бэке нет).
- Блок «Есть вся сумма целиком?» в анкете клиента.
- На бэке одна отделка в анкете, один город и один год сдачи у ЖК — берётся первое выбранное значение.
