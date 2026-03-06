# ===== ЭТАП 1: СБОРКА (BUILDER) =====
# Используем образ с JDK и Maven для компиляции
FROM maven:3.9.5-eclipse-temurin-17 AS builder
WORKDIR /build

# Копируем файлы проекта
COPY pom.xml .
COPY src ./src

# Собираем приложение (создаем jar файл)
RUN mvn clean package -DskipTests

# ===== ЭТАП 2: ФИНАЛЬНЫЙ ОБРАЗ =====
# Используем легковесный образ только с JRE (без JDK и Maven)
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

# Создаем непривилегированного пользователя для безопасности
RUN addgroup --system --gid 1000 appuser && \
    adduser --system --uid 1000 --gid 1000 appuser

# Создаем директорию для загрузок
RUN mkdir -p /app/uploads && \
    chown -R appuser:appuser /app

# Копируем ТОЛЬКО готовый jar из первого этапа
# (Maven и исходники не копируются!)
COPY --from=builder --chown=appuser:appuser /build/target/*.jar app.jar

# Копируем статические файлы (фронтенд) если нужно
COPY --from=builder --chown=appuser:appuser /build/src/main/resources/static /app/static

# Переключаемся на непривилегированного пользователя
USER appuser

# Открываем порт
EXPOSE 8080

# Запускаем приложение
CMD ["java", "-jar", "app.jar"]