# Bank Account Transaction System

**Mini Project 2: Multithreading and Synchronization in Java**

---

## Project Overview

The Bank Account Transaction System is a console-based Java application that simulates a bank account being accessed by multiple threads at the same time. A single shared account starts with a balance of **1000**, and four threads perform concurrent deposits and withdrawals on it:

- Thread 1 deposits **500**
- Thread 2 withdraws **200**
- Thread 3 deposits **300**
- Thread 4 withdraws **100**

Because all four threads operate on the same `BankAccount` object, the balance is a **shared resource**. Without protection, concurrent read-modify-write operations on that balance could interleave and produce lost updates or incorrect results. This project demonstrates how Java's `synchronized` keyword makes every balance operation atomic, so that regardless of the order in which the threads run, the program consistently finishes with the correct final balance of **1500**.

The application is intentionally small and beginner-friendly: three classes, no external libraries, and a clear separation between the shared resource (`BankAccount`), the concurrent task (`Transaction`), and the program entry point (`Main`).

---

## Project Objectives

- **Demonstrate concurrent execution** by running four transaction threads in parallel with the main thread.
- **Understand shared resources** by having every thread operate on the same `BankAccount` instance.
- **Implement synchronization** using the `synchronized` keyword on the account's deposit, withdrawal, and balance-read methods.
- **Prevent race conditions** by ensuring that each balance check and each read-modify-write sequence is executed atomically.

---

## Features

- Deposit money into a shared bank account.
- Withdraw money from the account when sufficient balance is available.
- Perform transactions from multiple threads running concurrently.
- Maintain one shared bank account instance across all threads.
- Protect all balance operations with `synchronized` methods.
- Validate transaction types (case-insensitive `deposit` / `withdraw`).
- Reject zero or negative transaction amounts.
- Reject withdrawals that exceed the available balance.
- Print the initial balance, per-transaction messages, and the final balance.
- Verify the final balance after all transaction threads have completed.

---

## Technologies and Tools

| Technology / Tool | Purpose |
| --- | --- |
| Java | Programming language used for the entire application |
| JDK | Compilation (`javac`) and execution (`java`) of the program |
| Visual Studio Code | Source code editing |
| Kiro AI Assistant | AI-assisted development of the project |
| Terminal | Compiling, running, and verifying the application |

---

## Core Java Concepts

### Multithreading

Multithreading is the ability of a program to execute multiple flows of control concurrently. In this project, the `main` method starts four worker threads, each of which performs one bank transaction. The Java virtual machine schedules these threads so that their operations interleave, which is precisely the situation in which shared data needs protection.

### The `Runnable` Interface

`Runnable` is a functional interface with a single method, `run()`. Implementing `Runnable` describes **what** work should be done, without saying which thread should do it. `Transaction` implements `Runnable`, so each transaction is a reusable task object that can be handed to any execution mechanism, such as a `Thread`.

```java
public class Transaction implements Runnable {

    private BankAccount account;
    private String transactionType;
    private double amount;

    @Override
    public void run() {
        if (transactionType.equalsIgnoreCase("deposit")) {
            account.deposit(amount);
        } else if (transactionType.equalsIgnoreCase("withdraw")) {
            account.withdraw(amount);
        } else {
            System.out.println("Invalid transaction type: " + transactionType);
        }
    }
}
```

### The `Thread` Class

`Thread` represents an actual thread of execution. In `Main`, each `Transaction` task is wrapped in its own `Thread`:

```java
Thread thread1 = new Thread(depositTask1);
Thread thread2 = new Thread(withdrawTask1);
Thread thread3 = new Thread(depositTask2);
Thread thread4 = new Thread(withdrawTask2);
```

Separating the task (`Runnable`) from the executor (`Thread`) keeps the transaction logic independent of how it is scheduled.

### The `start()` Method

Calling `start()` on a `Thread` asks the JVM to create a new thread of execution; that thread then invokes the object's `run()` method. `start()` returns immediately, so the main thread continues while the worker threads run in parallel. Calling `run()` directly instead of `start()` would execute each transaction sequentially on the main thread, and no concurrency would exist in the project.

### The `join()` Method

`join()` makes the calling thread wait until the target thread finishes. In `Main`, the main thread joins all four transaction threads before printing the final balance:

```java
try {
    thread1.join();
    thread2.join();
    thread3.join();
    thread4.join();
} catch (InterruptedException e) {
    System.out.println("Main thread was interrupted while waiting for transactions.");
    Thread.currentThread().interrupt();
}
```

Without these joins, the main thread could read and print the balance before all transactions had completed, producing a partial result.

### Synchronization

Every Java object has an intrinsic lock (monitor). When an instance method is declared `synchronized`, a thread must hold the object's lock to execute that method, and only one thread can hold the lock at a time. In this project, all account operations are synchronized on the single shared `BankAccount` instance, so deposits, withdrawals, and balance reads never overlap.

### Race Conditions

A race condition occurs when the correctness of a program depends on the timing or interleaving of threads. For example, two threads could both read the same balance value, each compute an updated balance, and both write back, so that one update overwrites the other (a lost update). A withdrawal could also pass its sufficient-balance check just before another withdrawal drains the account. Synchronization removes both hazards in this project by serializing the operations.

### Shared Resources

A shared resource is data that more than one thread can access. Here the shared resource is the `balance` field inside the one `BankAccount` object passed to all four `Transaction` tasks. Because the field is `private` and every path that touches it is a `synchronized` method, all access to the shared state is controlled.

---

## Synchronization in This Project

The shared `balance` field is protected by declaring every method that reads or writes it as `synchronized`:

```java
public synchronized void deposit(double amount) {
    if (amount <= 0) {
        System.out.println("Deposit rejected: amount must be greater than zero.");
        return;
    }

    balance = balance + amount;
    System.out.println("Deposit successful: +" + amount + " | New balance: " + balance);
}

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

public synchronized double getBalance() {
    return balance;
}
```

Each method works as follows:

- **`deposit(double amount)`** rejects zero or negative amounts, then reads the balance, adds the deposit, and writes the result back. Because the method is synchronized, that read-modify-write sequence is atomic: no other thread can interleave a deposit or withdrawal in the middle of it, so no deposit can be lost.
- **`withdraw(double amount)`** rejects zero or negative amounts, checks `amount > balance`, and only then subtracts the amount. The check and the subtraction happen inside the same synchronized method, so a withdrawal can never overdraw the account even when another thread's withdrawal is queued right behind it.
- **`getBalance()`** is synchronized so that even a simple read observes a fully completed transaction rather than a partially applied one.

All three methods lock the same object, the single `BankAccount` instance, so a thread that is executing a deposit blocks every other thread attempting a withdrawal or a balance read until the method returns. The initial constructor write happens before the threads are started, so it is safely published to the worker threads through the `start()` happens-before guarantee. The net effect is that the interleaving order of the four transactions may vary from run to run, but the final balance is always **1500**.

---

## Project Structure

```text
BankAccountMultithreading/
├── src/
│   ├── BankAccount.java
│   ├── Transaction.java
│   └── Main.java
├── README.md
├── .gitignore
└── out/
```

### Class Responsibilities

**`src/BankAccount.java`** — the shared resource. Holds the private `balance` field and exposes `synchronized` methods `deposit(double)`, `withdraw(double)`, and `getBalance()`. The constructor accepts the initial balance (1000 in `Main`). This class owns all validation of amounts and of the sufficient-balance rule.

**`src/Transaction.java`** — the concurrent task. Implements `Runnable`, stores a `BankAccount` reference, a transaction type, and an amount. Its `run()` method compares the type case-insensitively against `"deposit"` and `"withdraw"` and dispatches to the matching account method, printing a message for an invalid type. The class contains no thread logic itself, which keeps the task separate from the executor.

**`src/Main.java`** — the entry point. Creates the single shared account with an initial balance of 1000, prints the initial balance, builds the four `Transaction` tasks and wraps each in a `Thread`, starts all four threads with `start()`, waits for all of them with `join()` while handling `InterruptedException`, and prints the final balance once every transaction has completed.

**`README.md`** — this documentation file.

**`.gitignore`** — excludes compiled `*.class` files and the generated `out/` directory from version control.

**`out/`** — generated output directory that receives the `.class` files produced by `javac -d out src/*.java`. It is created at compile time, contains only build artifacts, is listed in `.gitignore`, and is not part of the source code.

---

## How to Run the Project

### Prerequisites

- A Java Development Kit (JDK) installed, with `javac` and `java` available on the terminal.
- A terminal or command prompt (VS Code's integrated terminal works).

### Steps

From the project root (`BankAccountMultithreading/`), compile and then run:

```bash
javac -d out src/*.java
java -cp out Main
```

The first command compiles all three source files and places the resulting `.class` files in the `out/` directory. The second command runs the `Main` class using `out/` as the classpath. No additional dependencies or build tools are required.

### Sample Output

The transaction lines may appear in a different order on each run, because the thread scheduler decides the interleaving:

```text
Initial balance: 1000.0
Deposit successful: +500.0 | New balance: 1500.0
Deposit successful: +300.0 | New balance: 1800.0
Withdrawal successful: -100.0 | New balance: 1700.0
Withdrawal successful: -200.0 | New balance: 1500.0
Final balance: 1500.0
```

---

## Transaction Demonstration

Starting balance: **1000**

| Thread | Operation | Amount |
| --- | --- | --- |
| Thread 1 | Deposit | 500 |
| Thread 2 | Withdraw | 200 |
| Thread 3 | Deposit | 300 |
| Thread 4 | Withdraw | 100 |

- Total deposits: 500 + 300 = **800**
- Total withdrawals: 200 + 100 = **300**
- Expected final balance: 1000 + 800 − 300 = **1500**

Every run may print the four transaction messages in a different order, but because each operation is synchronized, the final printed balance is always **1500**.

---

## Testing and Verification

The project was verified as follows:

1. **Compilation.** All three source files (`BankAccount.java`, `Transaction.java`, and `Main.java`) were compiled together with `javac -d out src/*.java`. Compilation completed successfully with no errors or warnings, producing `BankAccount.class`, `Transaction.class`, and `Main.class` in `out/`.
2. **Repeated execution.** The application was run five consecutive times using `java -cp out Main`.
3. **Result consistency.** All five runs printed `Final balance: 1500.0`, matching the expected final balance computed above. Across runs, the individual transaction messages appeared in varying orders, demonstrating genuine concurrent execution, while the synchronized operations kept the final result stable.

---

## Limitations

- The application is console-based; there is no graphical or web interface.
- The account balance exists only in memory for the duration of the program and is discarded when the application exits.
- There is no database or persistent storage of accounts or transaction history.
- Monetary amounts use the `double` type for demonstration purposes; production financial code would use `BigDecimal` or integer cents to avoid floating-point rounding artifacts.
- The transaction set is fixed in `Main` and is not read from user input or a file.

---

## Learning Outcomes

Building this project teaches the following:

- How to create a task by implementing the `Runnable` interface and how to execute it with the `Thread` class.
- The difference between calling `start()` (which creates a genuinely concurrent thread) and calling `run()` directly (which executes sequentially on the current thread).
- How to coordinate threads using `join()` so that a main thread waits for worker threads before reading shared results.
- Why shared mutable state is dangerous, and how a race condition such as a lost update or an overdraw arises when read-modify-write sequences interleave.
- How Java's intrinsic object locks work, and how the `synchronized` keyword makes methods atomic with respect to each other on the same object.
- How to handle `InterruptedException` correctly by reporting the event and restoring the interrupt flag with `Thread.currentThread().interrupt()`.
- How to verify concurrent correctness empirically by compiling, running the program repeatedly, and checking that the final balance remains stable despite varying thread interleavings.
- How to organize a small Java project into clearly separated responsibilities: resource, task, and entry point.

---

## Author

**Usama Awol**
