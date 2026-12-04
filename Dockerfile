# Used by hosts such as Render. Not needed to run the project locally.
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B -ntp package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/eurogrip-connect-*.jar app.jar
# Sales are dated in Indian time.
ENV TZ=Asia/Kolkata
USER 1001
# Render passes the port in PORT. The heap limit suits a 512 MB instance.
ENTRYPOINT ["sh", "-c", "exec java -XX:MaxRAMPercentage=60 -Dserver.port=${PORT:-${SERVER_PORT:-8080}} -jar app.jar"]
