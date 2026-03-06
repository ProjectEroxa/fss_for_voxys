# File Storage Service (FSS)

Простой сервис для загрузки и управления файлами с хранением метаданных в PostgreSQL.

## Технологии
- Java 17
- Spring Boot 3.x
- PostgreSQL 15
- Docker / Docker Compose

## Быстрый старт

### Предварительные требования
- Docker и Docker Compose
- Git (опционально)

### Запуск приложения

1. **Клонируйте репозиторий** (или создайте файлы вручную)
```bash
git clone <url-репозитория>
cd file-storage-service
```

2. **Создайте необходимые директории**
```bash
mkdir uploads
mkdir logs
```

3. **Запустите приложение одной командой**
```bash
docker-compose up
```

4. **Проверьте статус контейнеров**
```bash
docker-compose ps
```

5. **Откройте приложение в браузере**
```
http://localhost:8080
```

### Полезные команды

**Просмотр логов:**
```bash
# Все логи
docker-compose logs -f

# Логи только приложения
docker-compose logs -f app

# Логи БД
docker-compose logs -f db
```

**Перезапуск приложения:**
```bash
# Перезапуск с пересборкой
docker-compose up -d --build app

# Простой перезапуск
docker-compose restart app
```

**Остановка приложения:**
```bash
# Остановка без удаления данных
docker-compose stop

# Полная остановка и удаление контейнеров
docker-compose down

# Полная очистка (включая тома с данными)
docker-compose down -v
```

**Доступ к БД:**
```bash
# Подключение к PostgreSQL
docker exec -it fss-db psql -U postgres -d filedb
```

### Проверка работы

После запуска приложения проверьте:

1. **API endpoint** (должен вернуть пустой массив):
```bash
curl http://localhost:8080/api/files
```

2. **Веб-интерфейс**:
   Откройте http://localhost:8080 в браузере


### Структура томов Docker

- `./uploads` - загруженные файлы (на хосте)
- `postgres_data` - данные PostgreSQL (в Docker)
- `logs/` - логи приложения (на хосте)

### Переменные окружения

Основные переменные для настройки:

| Переменная | Описание | Значение по умолчанию |
|------------|----------|----------------------|
| DB_URL | URL подключения к БД | jdbc:postgresql://db:5432/filedb |
| DB_USER | Пользователь БД | postgres |
| DB_PASSWORD | Пароль БД | postgres |
| FILE_STORAGE | Директория для файлов | /app/uploads |

### Возможные проблемы и решения

**Порт 8080 уже занят:**
```bash
# Измените порт в docker-compose.yml
ports:
  - "8081:8080"  # вместо 8080
```

**Ошибка подключения к БД:**
```bash
# Проверьте, что БД запущена
docker-compose ps db

# Посмотрите логи БД
docker-compose logs db
```

**Файлы не сохраняются после перезапуска:**
Убедитесь, что директория `./uploads` существует и имеет права на запись:
```bash
chmod 777 ./uploads
```