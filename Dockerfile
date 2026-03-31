FROM eclipse-temurin:21-jdk-alpine

WORKDIR /app

# copy gradle wrapper and build files first (layer caching)
COPY gradlew .
COPY gradle/ gradle/
COPY build.gradle .
COPY settings.gradle .

# make gradlew executable
RUN chmod +x gradlew

# download dependencies
RUN ./gradlew dependencies --no-daemon

# copy source
COPY src/ src/

# default command runs tests
CMD ["./gradlew", "test", "--no-daemon"]