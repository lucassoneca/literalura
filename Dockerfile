# 1. Compila o frontend
FROM node:22-alpine AS frontend
WORKDIR /frontend
COPY frontend/package*.json ./
RUN npm ci --no-audit --no-fund
COPY frontend/ ./
RUN npm run build

# 2. Compila o backend, já com o frontend dentro
FROM maven:3.9-eclipse-temurin-21-alpine AS backend
WORKDIR /app
COPY pom.xml ./
RUN mvn -q -B dependency:go-offline
COPY src ./src
COPY --from=frontend /frontend/dist ./src/main/resources/static
RUN mvn -q -B -DskipTests package

# 3. Imagem final, só com o necessário para rodar
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN adduser -D app
USER app
COPY --from=backend /app/target/app.jar app.jar
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=70 -XX:+UseSerialGC"
EXPOSE 8082
CMD ["java", "-jar", "app.jar"]
