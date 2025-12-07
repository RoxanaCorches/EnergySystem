FROM maven:3.9 AS build

ENV TZ=UTC
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone
ENV CATALINA_OPTS="-Duser.timezone=UTC"

COPY ./pom.xml /chat-service/pom.xml
WORKDIR /chat-service
RUN mvn dependency:go-offline
COPY ./src/ /chat-service/src
WORKDIR /chat-service
RUN mvn clean install -DskipTests

FROM eclipse-temurin:21-jdk
WORKDIR /chat-service
COPY --from=build /chat-service/target/chat-service-1.0.0.jar /chat-service/chat-service.jar
EXPOSE 8086
CMD ["java", "-jar", "chat-service.jar"]
