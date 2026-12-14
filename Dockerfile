FROM node:24-alpine AS web
WORKDIR /ui
COPY web/package*.json ./
RUN npm ci
COPY web/ .
RUN npm run build

FROM maven:3.9-eclipse-temurin-21 AS api
WORKDIR /src
COPY pom.xml .
COPY src src
COPY --from=web /ui/dist/app.js src/main/resources/static/app.js
COPY web/index.html src/main/resources/static/index.html
RUN mvn -B -ntp -DskipTests package

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=api /src/target/eventos-folha-1.0.0.jar app.jar
USER 10001
ENTRYPOINT ["java","-jar","app.jar"]
