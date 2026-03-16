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
