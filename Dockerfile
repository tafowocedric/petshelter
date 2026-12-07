FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system --create-home petshelter && mkdir -p /app/data && chown petshelter /app/data
COPY --from=build /build/target/petshelter.jar app.jar
USER petshelter
ENV SPRING_DATASOURCE_URL=jdbc:sqlite:/app/data/petshelter.db?foreign_keys=true
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
