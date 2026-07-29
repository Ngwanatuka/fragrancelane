FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY ./target/*.jar /app/app.jar

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
