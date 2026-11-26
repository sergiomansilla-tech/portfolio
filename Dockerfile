# Stage 1: Compilacion y pruebas con Maven y Java 17
FROM maven:3.9.9-eclipse-temurin-17-alpine AS builder

WORKDIR /workspace

# Copiar POM primero para aprovechar cache de dependencias
COPY backend/pom.xml backend/pom.xml
RUN mvn -f backend/pom.xml -B dependency:go-offline

# Copiar codigo fuente backend y recursos web (sin secretos gracias a .dockerignore)
COPY backend/src backend/src
COPY index.html proyectos.html proyecto-kiosco.html proyecto-farmacia.html ./
COPY frontend frontend
COPY config config

# Compilar, ejecutar pruebas unitarias y empaquetar WAR
RUN mvn -f backend/pom.xml -B clean package

# Stage 2: Runtime liviano con Apache Tomcat 10.1 (Jakarta Servlet 6) y Java 17
FROM tomcat:10.1-jdk17-temurin-jammy AS runtime

# Limpiar aplicaciones de ejemplo de Tomcat y desplegar en raiz (/)
RUN rm -rf /usr/local/tomcat/webapps/*

COPY --from=builder /workspace/backend/target/portfolio.war /usr/local/tomcat/webapps/ROOT.war
COPY docker/server.xml /usr/local/tomcat/conf/server.xml
COPY docker/entrypoint.sh /usr/local/bin/entrypoint.sh

# Normalizar saltos de linea LF, dar permisos de ejecucion y ejecutar sin root
RUN sed -i 's/\r$//' /usr/local/bin/entrypoint.sh \
    && chmod +x /usr/local/bin/entrypoint.sh \
    && groupadd -r tomcat \
    && useradd -r -g tomcat -d /usr/local/tomcat -s /sbin/nologin tomcat \
    && chown -R tomcat:tomcat /usr/local/tomcat

USER tomcat

ENV PORT=8080
EXPOSE 8080

ENTRYPOINT ["/usr/local/bin/entrypoint.sh"]
