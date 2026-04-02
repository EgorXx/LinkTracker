FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
COPY pom.xml .
COPY scrapper/pom.xml scrapper/
COPY bot/pom.xml bot/
COPY ai-agent/pom.xml ai-agent/
COPY build-report-aggregate/pom.xml build-report-aggregate/
RUN mvn dependency:go-offline
COPY bot/src bot/src
RUN mvn package -pl bot -am -DskipTests

FROM container-registry.oracle.com/java/openjdk:25
WORKDIR /app
COPY --from=build /app/bot/target/bot-0.0.1.jar bot.jar
ENTRYPOINT ["java", "-jar", "bot.jar"]
