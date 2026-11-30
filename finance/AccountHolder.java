package finance;

import exception.InsufficientFundsException;

public interface AccountHolder {
    Account getAccount();

    default void receiveMoney(long amount) throws InsufficientFundsException {
        getAccount().deposit(amount);
    }

    default void takeMoney(long amount) throws InsufficientFundsException {
        getAccount().withdraw(amount);
    }

    default void transferMoney(AccountHolder receiver, long amount) throws InsufficientFundsException {
        this.takeMoney(amount);
        receiver.receiveMoney(amount);
    }
}
