FROM maven:3.10.2-eclipse-temurin-17@sha256:57ea536092d3bfaa7c1889c544e2428f39b7b115cddecfe4fe2b401bded0fd58 AS build-base
COPY .ci/patch-ubuntu-image.sh /tmp/patch-ubuntu-image.sh
RUN sh /tmp/patch-ubuntu-image.sh && rm /tmp/patch-ubuntu-image.sh

FROM build-base AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn --version && mvn -B -ntp clean package -DskipTests

FROM eclipse-temurin:17-jre@sha256:d5ba8a33c5ed157816c148ec3010926438430d197cd435324c9ef17fd86df75f
COPY .ci/patch-ubuntu-image.sh /tmp/patch-ubuntu-image.sh
RUN sh /tmp/patch-ubuntu-image.sh && rm /tmp/patch-ubuntu-image.sh
WORKDIR /app
COPY --from=build --chown=10001:10001 /app/target/*.jar app.jar
USER 10001:10001
ENV TECHMANAGE_BIND_ADDRESS=0.0.0.0
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
