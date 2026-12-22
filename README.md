# CustomerCare AI — Stage 1 backend

This starter provides:
- Spring Boot 3.5 / Java 25
- MySQL + Flyway schema migration
- Business registration (creates first OWNER user)
- BCrypt password hashing
- Stateless JWT login
- Protected `/api/v1/users/me` endpoint
- Health endpoints

## Prerequisites
- JDK 25
- Maven 3.9+
- MySQL 8.0+
- VS Code with Extension Pack for Java and Spring Boot Extension Pack

## Local Windows PowerShell setup

1. Install JDK 25, Maven, and MySQL 8.
2. Create the database and application user (run in MySQL as an administrator):

```sql
CREATE DATABASE customer_care_ai CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE USER 'cca_app'@'localhost' IDENTIFIED BY 'replace-with-a-long-local-password';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES
ON customer_care_ai.* TO 'cca_app'@'localhost';
FLUSH PRIVILEGES;
```

3. In PowerShell, from the project root:

```powershell
$env:DB_HOST = "localhost"
$env:DB_PORT = "3306"
$env:DB_NAME = "customer_care_ai"
$env:DB_USERNAME = "cca_app"
$env:DB_PASSWORD = "replace-with-a-long-local-password"
$bytes = New-Object byte[] 32
[System.Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
$env:JWT_EXPIRATION_MS = "3600000"
mvn clean spring-boot:run
```

Flyway automatically applies V1 on startup. Hibernate validates the schema; it does not create tables.

## Linux / EC2 run

Use a private EC2 instance or a secured development host. Do not expose MySQL to the internet.
Set environment variables through a protected service environment or AWS Secrets Manager. Do not place secrets in Git, user-data scripts, or shell history.

```bash
export DB_HOST='your-rds-endpoint'
export DB_PORT='3306'
export DB_NAME='customer_care_ai'
export DB_USERNAME='cca_app'
export DB_PASSWORD='read-from-secrets-manager'
export JWT_SECRET='base64-encoded-32-byte-secret'
export JWT_EXPIRATION_MS='3600000'
mvn clean package
java -jar target/customer-care-ai-0.0.1-SNAPSHOT.jar
```

Local development defaults to `DB_SSL_MODE=DISABLED`. For RDS, set `DB_SSL_MODE=VERIFY_IDENTITY` and configure the AWS RDS CA certificate in the JVM trust store (or use a dedicated production JDBC URL and trust-store configuration). Never disable certificate verification in production.

## API examples

Register a business and its owner:

```http
POST /api/v1/auth/register
Content-Type: application/json

{
  "businessName": "Nagpur Auto Care",
  "businessType": "AUTOMOBILE",
  "fullName": "Asha Patil",
  "email": "asha@example.com",
  "password": "Use-A-Unique-Long-Password-123!"
}
```

Login:

```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "email": "asha@example.com",
  "password": "Use-A-Unique-Long-Password-123!"
}
```

Call the protected endpoint:

```http
GET /api/v1/users/me
Authorization: Bearer <accessToken>
```

Health:
- `GET /actuator/health`
- `GET /api/v1/status`

## Stage 1 limitations / next work
- Registration is public for development. Before a public launch, add email verification, abuse protection, CAPTCHA/rate limiting, and an onboarding approval or subscription policy.
- Access tokens last 60 minutes. Refresh-token rotation, token revocation, password reset, MFA and account lockout are not yet implemented.
- Add tenant-aware employee/branch administration before exposing business data endpoints.
- Add integration tests and production secrets configuration before deployment.
- Never log passwords, JWTs, call recordings, or raw sensitive transcripts.
