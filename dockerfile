
# Java 17 JDK em Alpine Linux (imagem leve ~100MB)
FROM eclipse-temurin:17-jdk-alpine
# Ponto de montagem para arquivos temporários do Java
VOLUME /tmp
# Copia o JAR compilado para dentro do container
COPY target/*.jar app.jar
# Comando executado quando o container inicia
ENTRYPOINT ["java", "-jar", "/app.jar"]