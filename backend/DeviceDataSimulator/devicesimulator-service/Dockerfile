FROM maven:3.9 AS build

ENV TZ=UTC
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone
ENV CATALINA_OPTS="-Duser.timezone=UTC"

COPY ./pom.xml /devicesimulator-service/pom.xml
WORKDIR /devicesimulator-service
RUN mvn dependency:go-offline
COPY ./src/ /devicesimulator-service/src
WORKDIR /devicesimulator-service
RUN mvn clean install -DskipTests

FROM eclipse-temurin:21-jdk
WORKDIR /devicesimulator-service
COPY --from=build /devicesimulator-service/target/devicesimulator-service-1.0.0.jar /devicesimulator-service/devicesimulator-service.jar

EXPOSE 8085
CMD ["java", "-jar", "devicesimulator-service.jar"]
