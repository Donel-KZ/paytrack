FROM gradle:9.8.2-jdk17 AS build

WORKDIR /app

COPY --chown=gradle:gradle . .

RUN gradle clean bootJar --no-daemon

FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=build /app/build/libs/paytrack-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java -XX:MaxRAMPercentage=65.0 -Dserver.port=${PORT:-8080} -jar app.jar"]
