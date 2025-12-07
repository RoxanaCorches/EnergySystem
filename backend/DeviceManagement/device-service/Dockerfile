FROM maven:3.9 AS build

ENV TZ=UTC
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone
ENV CATALINA_OPTS="-Duser.timezone=UTC"

COPY ./pom.xml /device-service/pom.xml
WORKDIR /device-service
RUN mvn dependency:go-offline
COPY ./src/ /device-service/src
WORKDIR /device-service
RUN mvn clean install -DskipTests

FROM eclipse-temurin:21-jdk
WORKDIR /device-service
COPY --from=build /device-service/target/*.jar device-service.jar
EXPOSE 8081
CMD ["java", "-jar", "device-service.jar"]
