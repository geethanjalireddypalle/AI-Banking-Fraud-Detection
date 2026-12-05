\# IntelliGuard



IntelliGuard is a Java console demonstration of basic banking transfers and

transaction checks. It uses sample accounts and writes transaction history

to a CSV file.



\## Requirements



\- Java 8 or later



\## Compile



Open Command Prompt in the `java-backend` folder and run:



```cmd

javac -d out src\\main\\java\\com\\intelliguard\\model\\Account.java src\\main\\java\\com\\intelliguard\\model\\Transaction.java src\\main\\java\\com\\intelliguard\\service\\TransactionService.java src\\main\\java\\com\\intelliguard\\service\\FraudDetectionService.java src\\main\\java\\com\\intelliguard\\IntelliGuardApplication.java

