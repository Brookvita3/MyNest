# ---------- Build stage ----------
FROM maven:3.9.9-eclipse-temurin-21 AS build

# Set working dir
WORKDIR /app

# Copy pom.xml first (for dependency caching)
COPY pom.xml .

# Download dependencies (better cache performance)
RUN mvn dependency:go-offline -B

# Copy the rest of the source code
COPY src ./src

# Build the application (skip tests in CI/CD builds)
RUN mvn clean package -DskipTests


# ---------- Runtime stage ----------
FROM eclipse-temurin:21-jdk AS runtime
LABEL authors="danh"

# --- Build arguments from pipeline (only safe ones promoted to ENV) ---
ARG VERSION
ARG DOC_URL

ENV VERSION=$VERSION
ENV DOC_URL=$DOC_URL

# Secrets (DB_URL, DB_USER, DB_PASS, SECRET_KEY, REDIS_URL, etc.)
# must be passed at runtime with `docker run -e ...` or in Azure DevOps pipeline

# Set working directory
WORKDIR /apartment_app

# Copy only the final JAR from the build stage
COPY --from=build /app/target/*.jar apartment_app_v1.jar

# Expose application port
EXPOSE 8080

# Run the application
ENTRYPOINT ["java", "-jar", "apartment_app_v1.jar"]
