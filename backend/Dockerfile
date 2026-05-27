# --- 阶段1: Maven 构建 ---
FROM maven:3.9-eclipse-temurin-11 AS builder
WORKDIR /build
COPY settings.xml /root/.m2/settings.xml
COPY pom.xml .
RUN mvn dependency:go-offline -B || true
COPY src ./src
RUN mvn package -DskipTests -B

# --- 阶段2: 运行 ---
FROM eclipse-temurin:11-jre
WORKDIR /app
COPY --from=builder /build/target/*.jar app.jar
EXPOSE 8088
ENTRYPOINT ["java", "-jar", "app.jar", "--spring.profiles.active=docker"]
