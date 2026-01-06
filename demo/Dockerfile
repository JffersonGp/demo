# Dockerfile para la aplicación Spring Boot
FROM eclipse-temurin:17-jdk-jammy

# Crear directorio de trabajo
WORKDIR /app

# Copiar el archivo JAR
COPY target/demo-0.0.1-SNAPSHOT.jar app.jar

# Exponer puerto
EXPOSE 8080

# Comando para ejecutar la aplicación
ENTRYPOINT ["java", "-jar", "app.jar"]
