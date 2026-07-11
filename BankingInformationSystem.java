import java.util.*;

interface AccountOperations {
    void deposit(double amount);
    void deposit(double amount, String description);
    boolean withdraw(double amount);
    boolean withdraw(double amount, String description);
    double getBalance();
}

interface ReportGenerator {
    void printMiniStatement();
}

interface AuthenticationService {
    boolean login(String username, String password);
}

// Abstract class with shared fields and partial implementation
abstract class BankAccount implements AccountOperations, ReportGenerator {
    protected String accountNumber;
    protected String accountHolderName;
    protected double balance;
    protected List<String> statement = new ArrayList<>();

    public BankAccount(String accountNumber, String accountHolderName, double openingBalance) {
        this.accountNumber = accountNumber;
        this.accountHolderName = accountHolderName;
        this.balance = openingBalance;
        statement.add("Account opened with balance: " + openingBalance);
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getAccountHolderName() {
        return accountHolderName;
    }

    // Method overloading: deposit with and without description
    @Override
    public void deposit(double amount) {
        deposit(amount, "Cash deposit");
    }

    @Override
    public void deposit(double amount, String description) {
        if (amount <= 0) {
            System.out.println("Invalid deposit amount");
            return;
        }
        balance += amount;
        String entry = "Deposited " + amount + " : " + description + ". New balance: " + balance;
        statement.add(entry);
        System.out.println(entry);
    }

    // Method overloading: withdraw with and without description
    @Override
    public boolean withdraw(double amount) {
        return withdraw(amount, "Cash withdrawal");
    }

    @Override
    public boolean withdraw(double amount, String description) {
        if (amount <= 0) {
            System.out.println("Invalid withdrawal amount");
            return false;
        }
        if (!canWithdraw(amount)) {
            System.out.println("Insufficient balance or limit exceeded");
            return false;
        }
        balance -= amount;
        String entry = "Withdrew " + amount + " : " + description + ". New balance: " + balance;
        statement.add(entry);
        System.out.println(entry);
        return true;
    }

    // Each account type decides its own withdrawal rule
    protected abstract boolean canWithdraw(double amount);

    @Override
    public double getBalance() {
        return balance;
    }

    @Override
    public void printMiniStatement() {
        System.out.println("--- Mini Statement for Account: " + accountNumber + " ---");
        for (String entry : statement) {
            System.out.println(entry);
        }
        System.out.println("Current balance: " + balance);
    }
}

// Savings account with minimum balance rule
class SavingsAccount extends BankAccount {
    private double minimumBalance;

    public SavingsAccount(String accountNumber, String accountHolderName, double openingBalance, double minimumBalance) {
        super(accountNumber, accountHolderName, openingBalance);
        this.minimumBalance = minimumBalance;
    }

    @Override
    protected boolean canWithdraw(double amount) {
        return (balance - amount) >= minimumBalance;
    }
}

// Current account with overdraft limit
class CurrentAccount extends BankAccount {
    private double overdraftLimit;

    public CurrentAccount(String accountNumber, String accountHolderName, double openingBalance, double overdraftLimit) {
        super(accountNumber, accountHolderName, openingBalance);
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    protected boolean canWithdraw(double amount) {
        return (balance - amount) >= -overdraftLimit;
    }
}

// Simple in-memory authentication service
class SimpleAuthenticationService implements AuthenticationService {
    private Map<String, String> userStore = new HashMap<>();

    public SimpleAuthenticationService() {
        // demo users
        userStore.put("user1", "pass1");
        userStore.put("admin", "admin123");
    }

    @Override
    public boolean login(String username, String password) {
        String stored = userStore.get(username);
        return stored != null && stored.equals(password);
    }
}

// Main banking system: menu + user interaction
class BankingSystem {
    private Map<String, BankAccount> accounts = new HashMap<>();
    private AuthenticationService authService = new SimpleAuthenticationService();
    private Scanner scanner = new Scanner(System.in);

    public void start() {
        System.out.println("===== Welcome to Core Java Banking Information System =====");
        if (!handleLogin()) {
            System.out.println("Exiting system due to failed authentication.");
            return;
        }
        int choice;
        do {
            printMenu();
            choice = readInt("Enter your choice: ");
            switch (choice) {
                case 1:
                    createAccount();
                    break;
                case 2:
                    performDeposit();
                    break;
                case 3:
                    performWithdrawal();
                    break;
                case 4:
                    checkBalance();
                    break;
                case 5:
                    printStatement();
                    break;
                case 0:
                    System.out.println("Thank you for using the system.");
                    break;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        } while (choice != 0);
    }

    private boolean handleLogin() {
        System.out.println("Please login to continue.");
        int attempts = 3;
        while (attempts > 0) {
            System.out.print("Username: ");
            String username = scanner.nextLine();
            System.out.print("Password: ");
            String password = scanner.nextLine();
            if (authService.login(username, password)) {
                System.out.println("Login successful.\n");
                return true;
            } else {
                attempts--;
                System.out.println("Invalid credentials. Attempts left: " + attempts);
            }
        }
        return false;
    }

    private void printMenu() {
        System.out.println("\n----- Main Menu -----");
        System.out.println("1. Create Account");
        System.out.println("2. Deposit");
        System.out.println("3. Withdraw");
        System.out.println("4. Check Balance");
        System.out.println("5. Mini Statement");
        System.out.println("0. Exit");
    }

    private void createAccount() {
        System.out.println("\n--- Create Account ---");
        System.out.print("Enter account holder name: ");
        String name = scanner.nextLine();
        String accNo = "ACC" + (accounts.size() + 1);
        System.out.println("Select account type: 1. Savings  2. Current");
        int type = readInt("Enter type: ");
        double openingBalance = readDouble("Enter opening balance: ");

        BankAccount account;
        if (type == 1) {
            double minBalance = readDouble("Enter minimum balance for Savings Account: ");
            account = new SavingsAccount(accNo, name, openingBalance, minBalance);
        } else {
            double overdraft = readDouble("Enter overdraft limit for Current Account: ");
            account = new CurrentAccount(accNo, name, openingBalance, overdraft);
        }
        accounts.put(accNo, account);
        System.out.println("Account created successfully. Account Number: " + accNo);
    }

    private BankAccount findAccount() {
        System.out.print("Enter account number: ");
        String accNo = scanner.nextLine();
        BankAccount account = accounts.get(accNo);
        if (account == null) {
            System.out.println("Account not found.");
        }
        return account;
    }

    private void performDeposit() {
        System.out.println("\n--- Deposit ---");
        BankAccount account = findAccount();
        if (account == null) return;
        double amount = readDouble("Enter amount to deposit: ");
        System.out.print("Enter description (optional, press Enter to skip): ");
        String desc = scanner.nextLine();
        if (desc.isEmpty()) {
            account.deposit(amount);
        } else {
            account.deposit(amount, desc);
        }
    }

    private void performWithdrawal() {
        System.out.println("\n--- Withdraw ---");
        BankAccount account = findAccount();
        if (account == null) return;
        double amount = readDouble("Enter amount to withdraw: ");
        System.out.print("Enter description (optional, press Enter to skip): ");
        String desc = scanner.nextLine();
        if (desc.isEmpty()) {
            account.withdraw(amount);
        } else {
            account.withdraw(amount, desc);
        }
    }

    private void checkBalance() {
        System.out.println("\n--- Check Balance ---");
        BankAccount account = findAccount();
        if (account == null) return;
        System.out.println("Current balance: " + account.getBalance());
    }

    private void printStatement() {
        System.out.println("\n--- Mini Statement ---");
        BankAccount account = findAccount();
        if (account == null) return;
        account.printMiniStatement();
    }

    private int readInt(String message) {
        while (true) {
            try {
                System.out.print(message);
                String input = scanner.nextLine();
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number, try again.");
            }
        }
    }

    private double readDouble(String message) {
        while (true) {
            try {
                System.out.print(message);
                String input = scanner.nextLine();
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid amount, try again.");
            }
        }
    }
}

public class BankingInformationSystem {
    public static void main(String[] args) {
        BankingSystem system = new BankingSystem();
        system.start();
    }
}
