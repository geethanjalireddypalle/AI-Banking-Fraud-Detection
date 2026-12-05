# IntelliGuard

IntelliGuard is a Java console demo of bank transfers, fraud checks, saved
transaction history, and saved account balances. It uses sample accounts and
does not connect to a real bank.

## Requirements

- Java 8 or later

## Compile and run

Run these commands from the repository root:

```cmd
javac -d java-backend\out java-backend\src\main\java\com\intelliguard\model\Account.java java-backend\src\main\java\com\intelliguard\model\Transaction.java java-backend\src\main\java\com\intelliguard\service\AccountStore.java java-backend\src\main\java\com\intelliguard\service\TransactionService.java java-backend\src\main\java\com\intelliguard\service\FraudDetectionService.java java-backend\src\main\java\com\intelliguard\IntelliGuardApplication.java