FROM maven:3.8-eclipse-temurin-8 AS build

WORKDIR /build

COPY pom.xml ./
RUN mvn -B -q dependency:go-offline || true

COPY src ./src
RUN mvn -B -q -DskipTests package

FROM eclipse-temurin:8-jre-jammy

WORKDIR /app

COPY --from=build /build/target/postback-intake-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENV JAVA_OPTS="-Xms256m -Xmx512m -Duser.timezone=UTC"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -Djava.security.egd=file:/dev/./urandom -jar app.jar --spring.profiles.active=docker"]
