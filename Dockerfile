# Étape 1 : compilation
FROM maven:3.9-eclipse-temurin-25 AS builder
WORKDIR /app

# Les dépendances sont mises en cache tant que pom.xml ne change pas
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
# Les tests demandent une base de données : ils sont lancés hors de l'image
RUN mvn -B -q package -DskipTests

# Étape 2 : exécution
FROM eclipse-temurin:25-jre
WORKDIR /app
RUN useradd --system spring
COPY --from=builder /app/target/*.jar app.jar
USER spring
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
