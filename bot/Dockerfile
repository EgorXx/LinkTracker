FROM container-registry.oracle.com/java/openjdk:25
WORKDIR /app
COPY target/bot-0.0.1.jar bot.jar
ENTRYPOINT ["java", "-jar", "bot.jar"]
