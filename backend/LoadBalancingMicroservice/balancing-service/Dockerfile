FROM maven:3.9 AS build

ENV TZ=UTC
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone
ENV CATALINA_OPTS="-Duser.timezone=UTC"

COPY ./pom.xml /balancing-service/pom.xml
WORKDIR /balancing-service
RUN mvn dependency:go-offline
COPY ./src/ /balancing-service/src
WORKDIR /balancing-service
RUN mvn clean install -DskipTests

FROM eclipse-temurin:21-jdk
WORKDIR /balancing-service
COPY --from=build /balancing-service/target/balancing-service-1.0.0.jar /balancing-service/balancing-service.jar
EXPOSE 8088
CMD ["java", "-jar", "balancing-service.jar"]
