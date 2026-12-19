FROM node:22-alpine AS frontend
WORKDIR /src
RUN npm install -g pnpm
COPY frontend/package.json frontend/pnpm-lock.yaml frontend/pnpm-workspace.yaml frontend/.npmrc ./
RUN pnpm install --frozen-lockfile
COPY frontend/ ./
RUN pnpm run build

FROM eclipse-temurin:21-jdk AS backend
WORKDIR /src
COPY backend/gradlew backend/settings.gradle.kts backend/build.gradle.kts backend/gradle.properties ./
COPY backend/gradle ./gradle
RUN ./gradlew --no-daemon dependencies
COPY backend/src ./src
RUN ./gradlew --no-daemon buildFatJar

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=backend /src/build/libs/*-all.jar /app/app.jar
COPY --from=frontend /src/build /app/frontend
RUN mkdir -p /app/data
ENV FRONTEND_DIR=/app/frontend
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]