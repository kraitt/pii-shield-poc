FROM eclipse-temurin:25-jdk

WORKDIR /app
USER root

COPY --chmod=755 pii-shield-service/target/pii-shield-service.jar pii-shield-service.jar
ENTRYPOINT ["java"]
CMD ["-jar", "/app/pii-shield-service.jar"]
