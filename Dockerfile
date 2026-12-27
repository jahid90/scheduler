FROM docker.io/library/maven:3.10-eclipse-temurin-17 AS builder

WORKDIR /workspace

COPY pom.xml ./
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -DskipTests package

FROM docker.io/library/eclipse-temurin:21-jre-alpine

RUN addgroup -S app && adduser -S app -G app

WORKDIR /app
COPY --from=builder --chown=app:app /workspace/target/*.jar /app/scheduler.jar

USER app
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/scheduler.jar"]
