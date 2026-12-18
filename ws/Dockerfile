FROM maven:3.9.8-eclipse-temurin-21 AS builder
WORKDIR /app
COPY target/ws-bloodcheck-1.0.jar /app/bloodcheck.jar
# Firebase anahtari imaja KOPYALANMAZ (imaj public). Sunucuda volume ile verilir, bkz. docker-compose.yml
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "bloodcheck.jar"]

# mvn clean install -DskipTests; docker build -t ahmeteminsaglik/ws-bloodcheck:1.0 .; docker push ahmeteminsaglik/ws-bloodcheck:1.0