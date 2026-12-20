FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY . .
RUN chmod +x mvnw
RUN ./mvnw -DskipTests package
EXPOSE 8080
CMD ["java", "-jar", "target/cloudwatch-lite-backend-1.0.0.jar"]
