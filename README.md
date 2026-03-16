# Digital Wallet Transaction Log System

A Spring Boot MVC application that logs wallet transactions and includes session-based login/register authentication.

## Tech Stack
- Spring Boot (MVC)
- Hibernate / Spring Data JPA
- H2 Database (in-memory)
- Thymeleaf

## Project Structure

```
src/main/java/com/wallet/
├── model/
│   ├── Transaction.java
│   └── User.java
├── repository/
│   ├── TransactionRepository.java
│   └── UserRepository.java
├── service/
│   └── TransactionService.java
├── controller/
│   ├── TransactionController.java
│   └── AuthController.java
```

## Run

```bash
mvn spring-boot:run
```

If Maven is not available on PATH, use:

```bash
.\.tools\apache-maven-3.9.6\bin\mvn.cmd spring-boot:run
```

If you want to use `mvn` in the same PowerShell session:

```powershell
$env:Path = "$PWD\.tools\apache-maven-3.9.6\bin;$env:Path"
mvn spring-boot:run
```

Open:
- Login: http://localhost:8080/login
- Register: http://localhost:8080/register
- Wallet Home: http://localhost:8080/home
- H2 Console: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:walletdb`
  - User: `sa`
  - Password: (empty)

## Auth Flow

- App start -> `/login`
- New user -> `/register` -> submit -> redirected to `/login`
- Login success -> `/home` (wallet page)
- Logout -> `/logout` -> redirected to `/login`

## Troubleshooting

### Port 8080 already in use

Error:

```text
Web server failed to start. Port 8080 was already in use.
```

Fix (PowerShell):

```powershell
netstat -ano | findstr :8080
taskkill /PID <PID> /F
mvn spring-boot:run
```

Alternative: run on another port (for example 8081):

```powershell
mvn --% -Dspring-boot.run.arguments=--server.port=8081 spring-boot:run
```

Note:
- Keep only one `mvn spring-boot:run` process active at a time.
