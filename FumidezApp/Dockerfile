FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace
COPY gradlew gradlew.bat settings.gradle.kts ./
COPY gradle ./gradle
COPY FumidezApp/build.gradle.kts ./FumidezApp/build.gradle.kts
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew
COPY FumidezApp/src ./FumidezApp/src
RUN ./gradlew :FumidezApp:bootJar --no-daemon

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/FumidezApp/build/libs/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-XX:MaxRAMPercentage=70.0","-jar","/app/app.jar"]
