FROM maven:3.9-eclipse-temurin-21

RUN apt-get update && apt-get install -y --no-install-recommends \
    libgtk-3-0 libxtst6 libxrender1 libxi6 libgl1 \
    fontconfig fonts-noto-cjk xvfb xauth \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app

COPY pom.xml .
COPY . .

RUN mvn -B -DskipTests package dependency:go-offline

CMD ["mvn", "-o", "javafx:run"]
