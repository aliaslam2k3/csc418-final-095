# Java 17 runtime only (no JDK, no Maven): the JAR is built and tested before this step.
FROM eclipse-temurin:17-jre

# Lets Jenkins remove only this project's old images.
LABEL app=shopcalc-95

WORKDIR /app
COPY target/shopcalc.jar app.jar

# Run as an unprivileged user instead of root.
USER 10001

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
