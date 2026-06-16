FROM maven:3.9.9-eclipse-temurin-21-alpine AS build
WORKDIR /app
ENV MAVEN_OPTS="-XX:MaxRAMPercentage=60 -XX:+UseSerialGC"
COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S splitsmart && adduser -S splitsmart -G splitsmart
COPY --from=build /app/target/backend-0.0.1-SNAPSHOT.jar app.jar
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=65 -XX:InitialRAMPercentage=20 -XX:+UseSerialGC -XX:+ExitOnOutOfMemoryError"
USER splitsmart
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=5 \
  CMD wget -qO- http://localhost:8080/actuator/health | grep -q '"status":"UP"'
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
