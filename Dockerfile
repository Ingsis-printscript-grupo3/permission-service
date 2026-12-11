# compila con el JDK completo
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# Agente de New Relic con checksum fijado a esta versión
ARG NEW_RELIC_AGENT_VERSION=9.5.0
ADD --checksum=sha256:5f32e34216b5f23b41973d098e61ae49ee4a05dd79394c0235b26e9203b57317 https://download.newrelic.com/newrelic/java-agent/newrelic-agent/${NEW_RELIC_AGENT_VERSION}/newrelic-java.zip /tmp/newrelic.zip
# jar xf: ya viene con el JDK, evita instalar unzip
RUN cd /tmp && jar xf newrelic.zip

# las dependencias primero y el codigo despues: si solo cambia el codigo, Docker reusa esta capa
COPY gradle gradle
COPY gradlew settings.gradle.kts build.gradle.kts ./
# gradlew llega sin permiso de ejecucion desde Windows
RUN chmod +x gradlew && ./gradlew dependencies --no-daemon --quiet

COPY src src
RUN ./gradlew bootJar --no-daemon --quiet

# la imagen final arranca solo con el JRE y el jar
FROM eclipse-temurin:21-jre
WORKDIR /app

RUN useradd --system --uid 1001 permission
USER permission

COPY --from=build /app/build/libs/*.jar app.jar

# solo el jar y su config: el zip trae ademas javadocs y sources que no van a produccion
COPY --from=build /tmp/newrelic/newrelic.jar /tmp/newrelic/newrelic.yml /app/newrelic/
# el agente loguea a stdout y no a un archivo: el usuario no root no puede escribir en /app
ENV NEW_RELIC_LOG_FILE_NAME=STDOUT

EXPOSE 8081

# Healthcheck contra liveness; start-period=120s da margen para Tomcat y Flyway en Swarm
HEALTHCHECK --interval=10s --timeout=3s --start-period=120s --retries=3 \
    CMD curl -fsS http://localhost:8081/actuator/health/liveness || exit 1

# Limita el heap al 60% dejando margen para el agente de New Relic y metaspace
ENTRYPOINT ["java", "-javaagent:/app/newrelic/newrelic.jar", "-XX:MaxRAMPercentage=60", "-jar", "/app/app.jar"]
