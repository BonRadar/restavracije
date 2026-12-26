# 1. stopnja: gradnja
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /src
COPY . .
RUN --mount=type=cache,target=/root/.m2 mvn -B package -DskipTests
# 2. stopnja: izvajanje
FROM eclipse-temurin:25-jre AS runtime
WORKDIR /app
COPY --from=build /src/api/target/quarkus-app/lib/ lib/
COPY --from=build /src/api/target/quarkus-app/*.jar ./
COPY --from=build /src/api/target/quarkus-app/app/ app/
COPY --from=build /src/api/target/quarkus-app/quarkus/ quarkus/
EXPOSE 8080
USER 1001
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "quarkus-run.jar"]