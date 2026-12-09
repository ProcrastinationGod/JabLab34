package finance;

import exception.InsufficientFundsException;

public class Account {
    private long balance;

    public Account(long initialBalance) {
        this.balance = initialBalance;
    }

    public long getBalance() {
        return balance;
    }

    public void deposit(long amount) throws InsufficientFundsException {
        if (amount <= 0) {
            throw new InsufficientFundsException("Сумма пополнения должна быть больше 0");
        }
        balance += amount;
    }

    public void withdraw(long amount) throws InsufficientFundsException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сумма снятия должна быть больше нуля: " + amount);
        }
        if (balance < amount) {
            throw new InsufficientFundsException("Недостаточно средств: на счете " + balance + ", требуется " + amount);
        }
        balance -= amount;
    }


    @Override
    public String toString() {
        return balance + " монет";
    }
}
