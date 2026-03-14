# ── Etapa 1: compilar ──────────────────────────────────────────
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copiar pom.xml primero — Docker cachea las dependencias
# si el código cambia pero el pom.xml no
COPY pom.xml .
RUN mvn dependency:go-offline -q

# Copiar el código y compilar
COPY src ./src
RUN mvn package -DskipTests -q

# ── Etapa 2: imagen final (mucho más liviana) ──────────────────
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Copiar solo el JAR generado
COPY --from=build /app/target/biblioteca-api-1.0.0.jar app.jar

# Puerto que expone la app
EXPOSE 8080

# Forzar UTC para evitar el problema de timezone
ENTRYPOINT ["java", "-Duser.timezone=UTC", "-jar", "app.jar"]