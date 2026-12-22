FROM tomcat:9.0-jre17

MAINTAINER Richard Chesterwood "contact@virtualpairprogrammers.com"

RUN rm -rf ./webapps/*

EXPOSE 8080

ENV JAVA_OPTS="-Dspring.profiles.active=docker-demo"

ADD target/fleetman-0.0.1-SNAPSHOT.war /usr/local/tomcat/webapps/ROOT.war

CMD ["catalina.sh", "run"]