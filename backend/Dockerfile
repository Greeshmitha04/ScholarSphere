# Shared by every backend service; pick one with --build-arg SERVICE=<folder>.
FROM maven:3.9-eclipse-temurin-17 AS build
ARG SERVICE
WORKDIR /app
COPY ${SERVICE}/pom.xml .
COPY ${SERVICE}/src ./src
RUN --mount=type=cache,target=/root/.m2,sharing=locked mvn -q -B -DskipTests package \
    && mv target/*-SNAPSHOT.jar app.jar

FROM eclipse-temurin:17-jre-alpine
RUN addgroup -S app && adduser -S app -G app
WORKDIR /app
COPY --from=build /app/app.jar app.jar
USER app
ENV JAVA_TOOL_OPTIONS="-Xmx384m"
HEALTHCHECK --interval=10s --timeout=5s --start-period=180s --retries=6 \
  CMD wget -qO- "http://127.0.0.1:${SERVER_PORT}/actuator/health" | grep -q UP
ENTRYPOINT ["java", "-jar", "app.jar"]
