# SMS App (Java 21 + Spring Boot + MySQL)
- **Java 21 set in pom.xml** (maven-compiler release 21)
- REST API + Flyway + simple static pages
- Providers are stubs (logs only); swap for Twilio/SMTP later

## Quick start (macOS Apple Silicon)
```bash
# Ensure Java 21 & Maven exist
java -version
mvn -v

# Create DB
mysql -u root -p -e 'CREATE DATABASE IF NOT EXISTS sms_app CHARACTER SET utf8mb4;'
# If using Docker: docker compose -f infra/docker-compose.yml up -d
```

Edit `src/main/resources/application.yml` with your DB user/password, then:
```bash
mvn spring-boot:run
```

- UI: http://localhost:8080
- Postman: import `postman/SMS App.postman_collection.json`
