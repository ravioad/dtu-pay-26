FROM eclipse-temurin:21 as jre-build
WORKDIR /usr/src
COPY target /usr/src
CMD java -Xmx64m \
    -jar payment-service-1.0.0-SNAPSHOT.jar
