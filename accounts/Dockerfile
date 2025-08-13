FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /src
COPY pom.xml .
RUN --mount=type=cache,target=/root/.m2 mvn -q -DskipTests dependency:go-offline
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -q -DskipTests package \
 && JAR=$(ls target/*.jar | grep -v '\.original$' | head -n 1) \
 && echo "Boot JAR => $JAR" \
 && mkdir -p /app && cp "$JAR" /app/app.jar

FROM eclipse-temurin:17-jre
ENV TZ=UTC
WORKDIR /app
COPY --from=build /app/app.jar /app/app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar","--spring.profiles.active=docker"]