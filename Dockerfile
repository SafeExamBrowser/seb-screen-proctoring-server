# The image of the SEB screen proctoring server, built from source: `docker build .` is the whole
# build, the same on a laptop and in the pipeline (image.yml, the shared build). The old tag build
# still uses docker/Dockerfile, which takes a jar built outside.
#
# This is the release line's own file: it keeps the JDK the line was cut with (21, as in
# .java-version) and the runtime of its docker/Dockerfile. development has its own.

# Build the jar
FROM maven:3.9.16-eclipse-temurin-21 AS builder
WORKDIR /build

COPY pom.xml .
COPY src ./src

# The version the server reports (startup log, node id). The pipeline passes <branch>-<sha>;
# without it it's the pom's own value.
ARG VERSION

# No tests: they run on the PR (pr.yml). build-version only names the jar, so the name doesn't
# depend on the version. The cache mount keeps the downloaded dependencies between local builds;
# a fresh builder, like the one on GitHub, downloads them every time.
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B --no-transfer-progress package -Dmaven.test.skip=true -Dbuild-version=image \
        ${VERSION:+"-Dseb-sps-version=$VERSION"}

# Create final image
FROM eclipse-temurin:21-jre

# remove all eMudhra trusts until the JDK vendor ships a fix
RUN keytool -delete -noprompt -trustcacerts -cacerts -alias "cn_emsign_root_ca__g1,o_emudhra_technologies_limited,ou_emsign_pki,c_in [jdk]" -storepass changeit

ENV SERVER_PORT="8090"
ENV JMX_PORT="9091"
ENV JAVA_HEAP_MIN=
ENV JAVA_HEAP_MAX=

RUN groupadd --system spring && useradd --system --gid spring spring && mkdir /sebsps && chown spring:spring /sebsps
USER spring:spring

COPY --from=builder /build/target/seb-screen-proctoring-service-image.jar /sebsps/seb-sps.jar

WORKDIR /sebsps

# JAVA_HEAP_MIN and JAVA_HEAP_MAX have to be set when the container starts.
CMD exec java \
        -Xms${JAVA_HEAP_MIN} \
        -Xmx${JAVA_HEAP_MAX} \
        -XX:-UseBASE64Intrinsics \
        -jar "seb-sps.jar" \
        --spring.config.location=classpath:/config/,optional:file:/sebsps/config/spring/

EXPOSE $SERVER_PORT $JMX_PORT
