FROM maven:3.9-eclipse-temurin-17

WORKDIR /apps/qa

# Зависимости отдельным слоем (кэш не сбрасывается при правке кода)
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# Исходники и конфиг TestNG
COPY src ./src
COPY testNG.xml .
RUN mvn -B -q test-compile

# Entrypoint: ждёт Grid, затем запускает тесты
COPY docker-entrypoint.sh /usr/local/bin/docker-entrypoint.sh
RUN sed -i 's/\r$//' /usr/local/bin/docker-entrypoint.sh \
    && chmod +x /usr/local/bin/docker-entrypoint.sh

ENV HUB_URL=http://selenium-hub:4444 \
    EXPECTED_NODES=3

ENTRYPOINT ["docker-entrypoint.sh"]