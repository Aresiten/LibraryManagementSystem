FROM maven:3.9.9-eclipse-temurin-11 AS build
WORKDIR /workspace

COPY pom.xml ./
COPY library-common/pom.xml library-common/pom.xml
COPY service-registry/pom.xml service-registry/pom.xml
COPY api-gateway/pom.xml api-gateway/pom.xml
COPY book-service/pom.xml book-service/pom.xml
COPY loan-service/pom.xml loan-service/pom.xml
COPY member-service/pom.xml member-service/pom.xml
COPY user-service/pom.xml user-service/pom.xml
COPY notification-service/pom.xml notification-service/pom.xml
COPY export-service/pom.xml export-service/pom.xml
COPY frontend-service/pom.xml frontend-service/pom.xml

COPY library-common/src library-common/src
COPY service-registry/src service-registry/src
COPY api-gateway/src api-gateway/src
COPY book-service/src book-service/src
COPY loan-service/src loan-service/src
COPY member-service/src member-service/src
COPY user-service/src user-service/src
COPY notification-service/src notification-service/src
COPY export-service/src export-service/src
COPY frontend-service/src frontend-service/src

RUN mvn -q -pl notification-service -am package -DskipTests

FROM eclipse-temurin:11-jre
WORKDIR /app
COPY --from=build /workspace/notification-service/target/notification-service-2.0-SNAPSHOT.jar /app/app.jar
EXPOSE 8085
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
