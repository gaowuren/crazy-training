FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY crazy-common crazy-common
COPY crazy-gateway crazy-gateway
COPY crazy-auth crazy-auth
COPY crazy-exercise crazy-exercise
COPY crazy-workout crazy-workout
COPY crazy-nutrition crazy-nutrition
RUN mvn -q -pl crazy-nutrition -am -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/crazy-nutrition/target/*.jar app.jar
EXPOSE 8084
ENTRYPOINT ["java","-jar","app.jar"]
