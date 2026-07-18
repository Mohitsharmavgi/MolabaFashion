# --- Build stage ---
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace

COPY pom.xml .
RUN mvn -q -B dependency:go-offline

COPY src ./src
RUN mvn -q -B clean package -DskipTests

# --- Runtime stage ---
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

RUN groupadd --system suvastra && useradd --system --gid suvastra suvastra \
    && mkdir -p /app/uploads /app/logs \
    && chown -R suvastra:suvastra /app

COPY --from=build /workspace/target/ecommerce-1.0.0.jar app.jar

USER suvastra
EXPOSE 8080

ENV JAVA_OPTS=""
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
