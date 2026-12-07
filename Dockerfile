FROM maven:3.10.0-eclipse-temurin-17-noble AS build
WORKDIR /app
ENV MAVEN_OPTS="-Xmx384m -XX:ActiveProcessorCount=2"
COPY pom.xml ./
COPY src ./src
RUN mvn -B -ntp -DskipTests package

FROM eclipse-temurin:17-jre-noble
WORKDIR /app
RUN install -d -o 10001 -g 10001 /app/uploads
COPY --from=build /app/target/*.jar /app/app.jar
USER 10001:10001
EXPOSE 8083
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
