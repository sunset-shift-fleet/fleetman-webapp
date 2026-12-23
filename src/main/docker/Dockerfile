FROM eclipse-temurin:17-jre

MAINTAINER Richard Chesterwood "contact@virtualpairprogrammers.com"

ADD maven/fleetman-0.0.1-SNAPSHOT.war webapp.war

EXPOSE 8080

CMD ["java","-Dspring.profiles.active=docker","-Djava.security.egd=file:/dev/./urandom","-jar","webapp.war"]
