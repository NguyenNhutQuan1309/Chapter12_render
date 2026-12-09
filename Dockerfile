# Build WAR bằng Maven và JDK 17.
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace

COPY pom.xml .
RUN mvn -B -ntp dependency:go-offline

COPY src ./src
RUN mvn -B -ntp clean package -DskipTests

# H2 cần nằm trong Tomcat/lib vì DataSource được Tomcat tạo qua JNDI.
RUN mvn -B -ntp org.apache.maven.plugins:maven-dependency-plugin:3.8.1:copy \
    -Dartifact=com.h2database:h2:2.5.252 \
    -DoutputDirectory=/tmp/tomcat-lib

# Runtime: Tomcat 10.1 + Java 17.
FROM tomcat:10.1-jdk17-temurin
RUN rm -rf /usr/local/tomcat/webapps/* \
    && sed -i 's/port="8080"/port="10000" address="0.0.0.0"/' /usr/local/tomcat/conf/server.xml

COPY --from=build /workspace/target/SQLGateway_Render_OneClick.war /usr/local/tomcat/webapps/ROOT.war
COPY --from=build /tmp/tomcat-lib/h2-2.5.252.jar /usr/local/tomcat/lib/h2-2.5.252.jar

EXPOSE 10000
CMD ["catalina.sh", "run"]
