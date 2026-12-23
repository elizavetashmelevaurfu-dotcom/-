# Отчёт: почему не запускался backend

Дата проверки: 23.12.2026
Статус: причина найдена, запуск восстановлен.

## Краткий вывод

Код backend и база данных исправны. Падал контейнер приложения `app-spring-boot`: он не был подключён к docker-сети проекта `backend_default` и поэтому не мог обратиться к PostgreSQL по имени `db`. Docker Desktop перезапускался в момент, когда контейнер уже существовал, и его сетевое подключение потерялось. `docker compose up` переиспользовал существующий контейнер, поэтому ошибка повторялась.

Восстановлено пересозданием контейнера (`docker compose up -d --force-recreate`), затем образ пересобран из актуальных исходников (`docker compose up -d --build`). Сейчас backend запущен и отвечает на `http://localhost:8080`.

## Что наблюдалось

1. Контейнер backend завершался с кодом 1, контейнер БД при этом был здоров:

   ```
   app-spring-boot   Exited (1)
   app-postgres      Up ... (healthy)   0.0.0.0:5432->5432/tcp
   ```

2. В логах `docker logs app-spring-boot` — ошибка подключения к БД:

   ```
   Caused by: java.net.UnknownHostException: db
   Caused by: org.postgresql.util.PSQLException: The connection attempt failed.
   ... Unable to determine Dialect without JDBC metadata
   ... Error starting ApplicationContext. ... Application run failed
   ```

3. Проверка сетей контейнеров:

   - у `app-spring-boot`: `HostConfig.NetworkMode = backend_default`, но `NetworkSettings.Networks` пуст — контейнер не находился ни в одной сети;
   - у `app-postgres`: сеть `backend_default`, IP `172.18.0.2`, DNS-алиас `db`.

   Сеть `backend_default` при этом существовала (создана ещё 02.11.2026). То есть БД в сети была, а приложение — нет.

4. По логам Docker Desktop видно, что демон/VM перезапускались примерно в 04:19 и 04:31–04:32 (локальное время). Контейнер `app-spring-boot` был создан в 04:18, до этого перезапуска. После рестарта PostgreSQL заново подключился к сети (23:32:27Z в логе), а контейнер приложения — нет.

5. Повторный `docker compose up -d --no-build` писал `Started`, но контейнер снова оставался без сети и падал с той же ошибкой. `docker compose up` не пересоздаёт существующий контейнер, поэтому «починка» не срабатывала.

## Причина

- Приложение в контейнере ходит в БД по адресу `jdbc:postgresql://db:5432/appdb` (задано в `compose.yaml` через `SPRING_DATASOURCE_URL`).
- Имя `db` резолвится только внутри compose-сети `backend_default`. Контейнер приложения в ней отсутствовал → `UnknownHostException: db` → Hibernate не смог определить диалект и поднять `EntityManagerFactory` → приложение завершилось с кодом 1.
- Непосредственная причина потери сети — перезапуск Docker Desktop / его VM при уже созданном контейнере: сетевое подключение контейнера не восстановилось.

Это не ошибка Java-кода, не проблема PostgreSQL (БД здорова, таблицы на месте) и не проблема сборки.

## Что было сделано

1. Проверено, что без Docker backend поднимается на JDK 23 и подключается к `localhost:5432` — код рабочий.
2. Выполнено:

   ```powershell
   docker compose up -d --force-recreate --no-build app
   ```

   Контейнер пересоздался, получил сеть `backend_default` (IP `172.18.0.3`), подключился к БД, в логе:

   ```
   Started BackendApplication in 8.189 seconds
   ```

3. Обнаружено, что Docker-образ был старее исходников (образ собран в 04:18, а `application.properties`/`application.yml` менялись в 04:42–04:43). Поэтому выполнена штатная команда из README:

   ```powershell
   cd backend
   docker compose up -d --build
   ```

   Образ пересобран, контейнер пересоздан.

4. Итоговая проверка:

   - `docker compose ps`: `app-spring-boot` — `Up`, порт `8080`;
   - контейнер в сети `backend_default`;
   - `GET http://localhost:8080/swagger-ui/index.html` → `200`;
   - `GET http://localhost:8080/v3/api-docs` → `200`;
   - `GET http://localhost:8080/api/promotions` → `401` (ожидаемо без токена).

## Как запускать

```powershell
cd backend
docker compose up -d --build
docker compose logs -f app      # смотреть логи
```

Swagger: http://localhost:8080/swagger-ui/index.html

Если после перезапуска/падения Docker Desktop снова появится `UnknownHostException: db`, нужно не просто стартовать контейнер, а пересоздать его:

```powershell
docker compose up -d --force-recreate app
# или полностью:
docker compose down
docker compose up --build -d
```

## Дополнительные замечания (не причина этого сбоя)

### 1. Локальный запуск требует JDK 23

В `pom.xml` указан `<java.version>23</java.version>`, и классы собраны с major-версией 67 (Java 23). При этом `java` в PATH — **21.0.4**, поэтому:

```powershell
java -jar target\backend-0.0.1-SNAPSHOT.jar
```

падает с:

```
UnsupportedClassVersionError: ... class file version 67.0, this version of the Java Runtime
only recognizes class file versions up to 65.0
```

JDK 23 установлен в `C:\Users\alexa\.jdks\openjdk-23`. С ним локальный запуск проверен и работает (подключение к `localhost:5432`, старт за ~9.5 с). В IntelliJ SDK с именем `openjdk-22` фактически указывает на `openjdk-23`, поэтому из IDE запускается. Для запуска из терминала нужно задать `JAVA_HOME`:

```powershell
$env:JAVA_HOME = 'C:\Users\alexa\.jdks\openjdk-23'
.\mvnw.cmd spring-boot:run
```

### 2. Настройки `spring-boot-docker-compose`

В `pom.xml` подключён `spring-boot-docker-compose`, а в `application.properties` и `application.yml` продублировано:

```
spring.docker.compose.file=backend/compose.yaml
```

Путь относительный:

- при запуске из `backend` файл `backend/compose.yaml` не находится (Spring Boot молча отключает интеграцию) — то есть настройка не работает как задумано;
- при запуске из корня проекта файл находится, и Spring Boot может автоматически поднять **все** сервисы из `compose.yaml`, включая само приложение `app` — это создаёт риск дублирования backend и конфликта по порту 8080.

Если Docker Compose запускается вручную (как в README), надёжнее убрать зависимость `spring-boot-docker-compose` или явно отключить интеграцию (`spring.docker.compose.enabled=false`), а настройку оставить в одном месте. Это не причина текущего сбоя, но потенциальный источник путаницы при локальных запусках.
