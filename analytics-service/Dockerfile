# syntax=docker/dockerfile:1
# ---------- Étape 1 : build Maven ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
# Le cache ~/.m2 est conservé entre deux builds (BuildKit) : les dépendances ne sont téléchargées qu'une fois
RUN --mount=type=cache,target=/root/.m2 mvn -B -q package -DskipTests \
    && cp target/*-SNAPSHOT.jar app.jar

# ---------- Étape 2 : image d'exécution légère ----------
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
# Kafka Streams stocke ses fenêtres dans RocksDB (bibliothèque native C++) : l'image Alpine n'a pas libstdc++
RUN apk add --no-cache libstdc++ \
    && addgroup -S spring && adduser -S spring -G spring
USER spring
COPY --from=build /app/app.jar app.jar
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0"
# Enregistrement dans Eureka avec l'IP réelle du conteneur (hostname -i) : la gateway n'utilise
# pas le DNS, dont le cache garderait l'ancienne IP quand un conteneur est recréé
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -Deureka.instance.ip-address=$(hostname -i) -jar app.jar"]
