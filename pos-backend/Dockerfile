# ===========================================
# STAGE 1: BUILD (Maven + Java 21)
# ===========================================
FROM maven:3.9.6-eclipse-temurin-21 AS builder

WORKDIR /app

# Copiar solo pom.xml primero para cache de dependencias
COPY pom.xml .
COPY .mvn .mvn
COPY mvnw .
COPY mvnw.cmd .

RUN chmod +x mvnw

# Descargar dependencias (cache layer)
RUN ./mvnw dependency:go-offline -B

# Copiar código fuente
COPY src ./src

# Build sin tests (tests corren en CI)
RUN ./mvnw clean package -DskipTests -Pprod

# ===========================================
# STAGE 2: RUNTIME (JRE 21 Alpine)
# ===========================================
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Usuario no-root para seguridad
RUN addgroup -g 1001 -S appgroup && \
    adduser -u 1001 -S appuser -G appgroup

# Copiar JAR del builder
COPY --from=builder /app/target/pos-backend-*.jar app.jar

# Directorio logs
RUN mkdir -p logs && chown -R appuser:appgroup /app

USER appuser

# Puerto expuesto
EXPOSE 8081

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:8081/api/actuator/health || exit 1

# JVM optimizada para contenedores
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -XX:+UseG1GC -XX:+UseStringDeduplication"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
