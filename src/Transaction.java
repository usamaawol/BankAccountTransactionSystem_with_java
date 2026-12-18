/**
 * Represents a single transaction task (deposit or withdrawal)
 * that can be executed by a thread.
 */
public class Transaction implements Runnable {

    // The shared bank account the transaction works on.
    private BankAccount account;

    // The type of transaction: "deposit" or "withdraw".
    private String transactionType;

    // The amount of money for this transaction.
    private double amount;

    /**
     * Creates a transaction for the given account.
     */
    public Transaction(BankAccount account, String transactionType, double amount) {
        this.account = account;
        this.transactionType = transactionType;
        this.amount = amount;
    }

    /**
     * Runs the transaction when a thread executes this task.
     */
    @Override
    public void run() {
        // Check the transaction type and perform the matching operation.
        if (transactionType.equalsIgnoreCase("deposit")) {
            account.deposit(amount);
        } else if (transactionType.equalsIgnoreCase("withdraw")) {
            account.withdraw(amount);
        } else {
            System.out.println("Invalid transaction type: " + transactionType);
        }
    }
}
