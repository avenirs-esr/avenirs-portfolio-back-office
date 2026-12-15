# syntax=docker/dockerfile:1
# Image avenirs-portfolio-back-office publiée sur ghcr.io/avenirs-esr/avenirs-portfolio-back-office (voir .github/workflows/docker-image.yaml).
# La configuration n'est pas embarquée : elle arrive par variables d'environnement
# (Spring lit les noms pointés, ex. un env_file au format env.properties).
#
# La compilation tourne sur l'architecture du runner ($BUILDPLATFORM) : le jar est
# identique pour amd64 et arm64, seule l'image finale (JRE) change d'architecture.
FROM --platform=$BUILDPLATFORM eclipse-temurin:25-jdk-alpine AS build
WORKDIR /src
COPY .mvn .mvn
COPY mvnw pom.xml ./
COPY src src
# avenirs-portfolio-common comes from GitHub Packages, which requires a token even to read:
# Maven settings (server "github") passed as a BuildKit secret, never stored in the image.
#   docker build --secret id=maven_settings,src=$HOME/.m2/settings.xml .
RUN --mount=type=cache,target=/root/.m2/repository \
    --mount=type=secret,id=maven_settings,target=/root/.m2/settings.xml \
    ./mvnw -B -ntp -DskipTests package \
    && cp "$(find target -maxdepth 1 -name 'avenirs-portfolio-back-office-*.jar' ! -name '*-plain.jar' | head -n 1)" app.jar \
    && java -Djarmode=tools -jar app.jar extract --layers --launcher --destination extracted

FROM eclipse-temurin:25-jre-alpine
WORKDIR /workspace/app
COPY --from=build /src/extracted/dependencies/ ./
COPY --from=build /src/extracted/spring-boot-loader/ ./
COPY --from=build /src/extracted/snapshot-dependencies/ ./
COPY --from=build /src/extracted/application/ ./
RUN mkdir -p target/storage logs
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"
EXPOSE 10010
ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
