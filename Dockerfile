FROM eclipse-temurin:17-jdk-jammy AS build
WORKDIR /src
COPY .mvn .mvn
COPY mvnw pom.xml ./
COPY src src
RUN ./mvnw -q -B -DskipTests package

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=build /src/target/banking-0.0.1-SNAPSHOT.jar app.jar
USER nobody
ENTRYPOINT ["java", "-jar", "app.jar"]
