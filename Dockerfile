# ---------- Etapa 1: compilación ----------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# Copia primero el wrapper y la configuración de Gradle para aprovechar la caché de capas
COPY gradlew settings.gradle build.gradle ./
COPY gradle ./gradle
# Quita los finales de línea de Windows (CRLF) y da permisos de ejecución
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew && ./gradlew --no-daemon dependencies > /dev/null || true

# Copia el código fuente y genera el JAR ejecutable (sin correr tests)
COPY src ./src
RUN ./gradlew --no-daemon clean bootJar -x test

# ---------- Etapa 2: ejecución ----------
FROM eclipse-temurin:21-jre
WORKDIR /app

# Usuario sin privilegios
RUN groupadd --system spring && useradd --system --gid spring spring
USER spring:spring

COPY --from=build /app/build/libs/*.jar platzi_play.jar

# Perfil de producción; el puerto lo inyecta la nube mediante la variable PORT
ENV SPRING_PROFILES_ACTIVE=prod \
    PORT=8080 \
    JAVA_OPTS="-XX:MaxRAMPercentage=75.0"

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar platzi_play.jar"]
