# Stage 1: build the jar with Maven.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY app/pom.xml app/
# Download dependencies in a separate layer so code changes do not re-download them.
RUN mvn -q -pl app -am dependency:go-offline
COPY app/src app/src
# Tests run with ./mvnw verify, not inside the image build.
RUN mvn -q -pl app -am package -DskipTests

# Stage 2: only the JRE and the jar go into the final image.
FROM eclipse-temurin:21-jre
WORKDIR /opt/snowaudit
RUN useradd --system --no-create-home snowaudit
COPY --from=build /build/app/target/snowaudit-app.jar app.jar
USER snowaudit
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
