FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /build
COPY pom.xml .
COPY src/ src/
RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp clean verify

FROM eclipse-temurin:17-jre AS runtime
WORKDIR /app
COPY --from=builder /build/target/study-timer.jar .
USER 10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "study-timer.jar"]
CMD ["serve"]
