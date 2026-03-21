FROM container-registry.oracle.com/java/openjdk:25
WORKDIR /app
COPY target/scrapper-0.0.1.jar scrapper.jar
ENTRYPOINT ["java", "-jar", "scrapper.jar"]
