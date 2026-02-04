FROM maven:3.8.7-eclipse-temurin-19-alpine AS builder

COPY ./src /root/src
COPY ./pom.xml /root/
WORKDIR /root
RUN mvn package
RUN java -Djarmode=layertools -jar /root/target/Mon_Comm_Microservice-0.0.1-SNAPSHOT.jar list
RUN java -Djarmode=layertools -jar /root/target/Mon_Comm_Microservice-0.0.1-SNAPSHOT.jar extract
RUN ls -l /root

FROM openjdk:19-jdk-slim-buster

COPY --from=builder /root/dependencies/ ./
COPY --from=builder /root/snapshot-dependencies/ ./

RUN sleep 10
COPY --from=builder /root/spring-boot-loader/ ./
COPY --from=builder /root/application/ ./

COPY --from=builder /root/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]