# Digital Wallet Transaction Log System

A Spring Boot MVC application that logs wallet transactions and displays running balance.

## Tech Stack
- Spring Boot (MVC)
- Hibernate / Spring Data JPA
- H2 Database (in-memory)
- Thymeleaf

## Project Structure

```
src/main/java/com/wallet/
├── model/
│   └── Transaction.java
├── repository/
│   └── TransactionRepository.java
├── service/
│   └── TransactionService.java
├── controller/
│   └── TransactionController.java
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
- App: http://localhost:8080/
- H2 Console: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:walletdb`
  - User: `sa`
  - Password: (empty)
