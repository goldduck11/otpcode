# OTP Code Service

Сервис генерации и валидации OTP-кодов с ролями `ADMIN`/`USER`, JWT и каналами доставки:
- `FILE`
- `EMAIL`
- `SMS`
- `TELEGRAM`

## Основная функция

1. Пользователь вызывает `/api/user/otp/generate`.
2. Сервис генерирует OTP, сохраняет в БД и ставит время жизни.
3. Код отправляется в выбранный канал.
4. Пользователь подтверждает код через `/api/user/otp/validate`.

---

## Запуск одной командой

```bash
docker compose up --build
```

После запуска:
- API: `http://localhost:8080`
- PostgreSQL: `localhost:5432`

Остановка:

```bash
docker compose down
```

С удалением volume БД:

```bash
docker compose down -v
```

---

## Два режима работы

### 1) Симуляция (по умолчанию)

Работает сразу после `docker compose up --build`:
- `otp.notification.email.emulate=true`
- `otp.notification.sms.emulate=true`
- `otp.notification.telegram.enabled=false`

Результат:
- `EMAIL` и `SMS` пишутся в логи `otpcode-app`;
- `TELEGRAM` тоже уходит в лог как эмуляция;
- `FILE` пишет код в `otp-codes.txt` внутри `otpcode-app`.

### 2) Реальные интеграции (без симуляции)

В `docker-compose.yml` для сервиса `app` задайте:
- `OTP_NOTIFICATION_EMAIL_EMULATE=false`
- `OTP_NOTIFICATION_SMS_EMULATE=false`
- `OTP_NOTIFICATION_TELEGRAM_ENABLED=true`
- `OTP_NOTIFICATION_TELEGRAM_BOT_TOKEN=<your_bot_token>`

Также заполните:
- `src/main/resources/email.properties`
- `src/main/resources/sms.properties`

Перезапуск:

```bash
docker compose up --build
```

## Curl-запросы для теста API

### 1) Регистрация ADMIN (один раз)

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d "{\"login\":\"admin\",\"password\":\"admin123\",\"role\":\"ADMIN\",\"email\":\"admin@test.com\"}"
```

### 2) Регистрация USER

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d "{\"login\":\"user1\",\"password\":\"user12345\",\"role\":\"USER\",\"email\":\"user@test.com\",\"phone\":\"79000000000\",\"telegramChatId\":\"123456789\"}"
```

### 3) Логин ADMIN

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"login\":\"admin\",\"password\":\"admin123\"}"
```

Сохраните `token` как `ADMIN_TOKEN`.

### 4) Логин USER

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"login\":\"user1\",\"password\":\"user12345\"}"
```

Сохраните `token` как `USER_TOKEN`.

### 5) ADMIN: текущий OTP-конфиг

```bash
curl http://localhost:8080/api/admin/otp-config \
  -H "Authorization: Bearer <ADMIN_TOKEN>"
```

### 6) ADMIN: обновить OTP-конфиг

```bash
curl -X PUT http://localhost:8080/api/admin/otp-config \
  -H "Authorization: Bearer <ADMIN_TOKEN>" \
  -H "Content-Type: application/json" \
  -d "{\"codeLength\":6,\"expirySeconds\":120}"
```

---

## Curl для теста каналов в режиме симуляции

Используйте `USER_TOKEN`.

### FILE

```bash
curl -X POST http://localhost:8080/api/user/otp/generate \
  -H "Authorization: Bearer <USER_TOKEN>" \
  -H "Content-Type: application/json" \
  -d "{\"operationId\":\"sim-file-1\",\"channel\":\"FILE\"}"
```

Проверить файл:

```bash
docker exec -it otpcode-app sh -c "cat otp-codes.txt"
```

### EMAIL

```bash
curl -X POST http://localhost:8080/api/user/otp/generate \
  -H "Authorization: Bearer <USER_TOKEN>" \
  -H "Content-Type: application/json" \
  -d "{\"operationId\":\"sim-email-1\",\"channel\":\"EMAIL\"}"
```

### SMS (phone)

```bash
curl -X POST http://localhost:8080/api/user/otp/generate \
  -H "Authorization: Bearer <USER_TOKEN>" \
  -H "Content-Type: application/json" \
  -d "{\"operationId\":\"sim-sms-1\",\"channel\":\"SMS\"}"
```

### TELEGRAM

```bash
curl -X POST http://localhost:8080/api/user/otp/generate \
  -H "Authorization: Bearer <USER_TOKEN>" \
  -H "Content-Type: application/json" \
  -d "{\"operationId\":\"sim-telegram-1\",\"channel\":\"TELEGRAM\"}"
```

Логи для `EMAIL`/`SMS`/`TELEGRAM`:

```bash
docker logs -f otpcode-app
```

---

## Проверка OTP

```bash
curl -X POST http://localhost:8080/api/user/otp/validate \
  -H "Authorization: Bearer <USER_TOKEN>" \
  -H "Content-Type: application/json" \
  -d "{\"operationId\":\"sim-file-1\",\"code\":\"123456\"}"
```

---

## Проверка сборки

```bash
./mvnw test
```

Windows:

```powershell
.\mvnw.cmd test
```
