FROM eclipse-temurin:21-jdk AS build
WORKDIR /src
COPY gradlew build.gradle settings.gradle ./
COPY gradle gradle
# Downloads the libraries in a layer of their own, so that code changes build quickly
RUN ./gradlew --no-daemon dependencies > /dev/null
COPY src src
RUN ./gradlew --no-daemon bootJar

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /src/build/libs/tig.jar .
# Keep this folder between deployments: it holds the latest content and photos from Contentful
RUN install -d -o 10001 content-cache
VOLUME /app/content-cache
USER 10001
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=60", "-jar", "tig.jar"]
