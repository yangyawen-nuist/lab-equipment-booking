FROM gradle:8.10.2-jdk17 AS build
WORKDIR /workspace
COPY . .
RUN ./gradlew installDist --no-daemon

FROM eclipse-temurin:17.0.13_11-jre
WORKDIR /app
COPY --from=build /workspace/build/install/lab-equipment-booking /app
ENTRYPOINT ["/app/bin/lab-equipment-booking"]
