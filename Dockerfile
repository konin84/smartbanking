FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# Cache dependencies separately from source so code changes don't force a re-download
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x mvnw && ./mvnw -B dependency:go-offline

COPY src src
RUN ./mvnw -B clean package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/smartbanking.jar app.jar

EXPOSE 2027
ENTRYPOINT ["java", "-jar", "app.jar"]
