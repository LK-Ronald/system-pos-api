FROM maven:3.10.2-eclipse-temurin-21-noble AS build
WORKDIR /build

COPY pom.xml ./
COPY src/main/ ./src/main/
RUN mvn --batch-mode --no-transfer-progress -Dmaven.test.skip=true package \
    && mv target/*.jar /app.jar

FROM eclipse-temurin:21-jre-noble
WORKDIR /app

COPY --from=build /app.jar ./app.jar
USER 10001:10001

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
