/**
 * Represents a shared bank account that can be accessed
 * safely by multiple threads at the same time.
 */
public class BankAccount {

    // Shared balance protected by synchronization.
    private double balance;

    /**
     * Creates a bank account with the given starting balance.
     */
    public BankAccount(double initialBalance) {
        this.balance = initialBalance;
    }

    /**
     * Adds money to the account.
     */
    public synchronized void deposit(double amount) {
        if (amount <= 0) {
            System.out.println("Deposit rejected: amount must be greater than zero.");
            return;
        }

        balance = balance + amount;
        System.out.println("Deposit successful: +" + amount + " | New balance: " + balance);
    }

    /**
     * Removes money from the account if enough balance is available.
     */
    public synchronized void withdraw(double amount) {
        if (amount <= 0) {
            System.out.println("Withdrawal rejected: amount must be greater than zero.");
            return;
        }

        if (amount > balance) {
            System.out.println("Withdrawal failed: insufficient balance. Current balance: " + balance);
            return;
        }

        balance = balance - amount;
        System.out.println("Withdrawal successful: -" + amount + " | New balance: " + balance);
    }

    /**
     * Returns the current balance.
     */
    public synchronized double getBalance() {
        return balance;
    }
}
