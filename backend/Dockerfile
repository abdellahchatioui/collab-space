# Build the WAR with Java 21 and Maven inside Docker.
FROM maven:3.9.12-eclipse-temurin-21 AS build
WORKDIR /workspace

COPY pom.xml ./
COPY src ./src
RUN mvn --batch-mode --no-transfer-progress clean package -DskipTests

# Run the application on Open Liberty with Java 21.
FROM icr.io/appcafe/open-liberty:full-java21-openj9-ubi-minimal

COPY --chown=1001:0 src/main/liberty/config /config/

COPY --chown=1001:0 --from=build \
    /workspace/target/collab-space.war /config/apps/

COPY --chown=1001:0 --from=build \
    /workspace/target/jdbc/ \
    /opt/ol/wlp/usr/servers/defaultServer/jdbc/

RUN configure.sh