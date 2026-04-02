FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
COPY pom.xml .
COPY scrapper/pom.xml scrapper/
COPY bot/pom.xml bot/
COPY ai-agent/pom.xml ai-agent/
COPY build-report-aggregate/pom.xml build-report-aggregate/
RUN mvn dependency:go-offline
COPY scrapper/src scrapper/src
RUN mvn package -pl scrapper -am -DskipTests

FROM container-registry.oracle.com/java/openjdk:25
WORKDIR /app
COPY --from=build /app/scrapper/target/scrapper-0.0.1.jar scrapper.jar
ENTRYPOINT ["java", "-jar", "scrapper.jar"]
