/**
 * Starts the Bank Account Transaction System.
 *
 * Creates one shared bank account and four threads that
 * perform deposits and withdrawals on it at the same time.
 */
public class Main {

    public static void main(String[] args) {
        // One shared account used by every thread.
        BankAccount account = new BankAccount(1000);

        System.out.println("Initial balance: " + account.getBalance());

        // Create a transaction task for each thread.
        Transaction depositTask1 = new Transaction(account, "deposit", 500);
        Transaction withdrawTask1 = new Transaction(account, "withdraw", 200);
        Transaction depositTask2 = new Transaction(account, "deposit", 300);
        Transaction withdrawTask2 = new Transaction(account, "withdraw", 100);

        // Wrap each task in its own thread.
        Thread thread1 = new Thread(depositTask1);
        Thread thread2 = new Thread(withdrawTask1);
        Thread thread3 = new Thread(depositTask2);
        Thread thread4 = new Thread(withdrawTask2);

        // Start all four threads.
        thread1.start();
        thread2.start();
        thread3.start();
        thread4.start();

        // Wait until every transaction thread has finished.
        try {
            thread1.join();
            thread2.join();
            thread3.join();
            thread4.join();
        } catch (InterruptedException e) {
            System.out.println("Main thread was interrupted while waiting for transactions.");
            Thread.currentThread().interrupt();
        }

        // All transactions are done, so the balance is safe to read.
        System.out.println("Final balance: " + account.getBalance());
    }
}
