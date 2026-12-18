package banking;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class BankingManagementSystem extends JFrame {
    private final Bank bank = new Bank();
    private final Deposit deposit = new Deposit();
    private final Withdrawal withdrawal = new Withdrawal();
    private final BalanceEnquiry balanceEnquiry = new BalanceEnquiry();
    private final FundTransfer fundTransfer = new FundTransfer();
    private final TransactionHistory transactionHistory = new TransactionHistory();
    private final Loan loan = new Loan();

    private final JTextArea output = new JTextArea(8, 30);

    public BankingManagementSystem() {
        setTitle("Banking Management System");
        setSize(1000, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(16, 16, 16, 16));
        root.setBackground(new Color(242, 246, 250));
        setContentPane(root);

        JLabel heading = new JLabel("BANKING MANAGEMENT SYSTEM");
        heading.setFont(new Font("SansSerif", Font.BOLD, 25));
        heading.setForeground(new Color(25, 55, 90));
        root.add(heading, BorderLayout.NORTH);

        JPanel actions = new JPanel(new GridLayout(0, 3, 10, 10));
        actions.setBackground(root.getBackground());
        addButton(actions, "Add Customer", this::addCustomer);
        addButton(actions, "View Customers", this::viewCustomers);
        addButton(actions, "Update Customer", this::updateCustomer);
        addButton(actions, "Create Account", this::createAccount);
        addButton(actions, "View Accounts", this::viewAccounts);
        addButton(actions, "Activate / Close Account", this::changeAccountStatus);
        addButton(actions, "Deposit Money", this::depositMoney);
        addButton(actions, "Withdraw Money", this::withdrawMoney);
        addButton(actions, "Balance Enquiry", this::balanceEnquiry);
        addButton(actions, "Fund Transfer", this::transferMoney);
        addButton(actions, "Transaction History", this::viewTransactions);
        addButton(actions, "Apply for Loan", this::applyLoan);
        addButton(actions, "View / Update Loans", this::manageLoans);

        root.add(actions, BorderLayout.CENTER);

        output.setEditable(false);
        output.setFont(new Font("Monospaced", Font.PLAIN, 13));
        output.setLineWrap(true);
        output.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(output);
        scroll.setBorder(BorderFactory.createTitledBorder("Activity / Results"));
        root.add(scroll, BorderLayout.SOUTH);

        log("Welcome. Configure MySQL connection in DBConnection.java and run database/schema.sql first.");
    }

    private interface Task { void run() throws Exception; }

    private void addButton(JPanel panel, String text, Task task) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setBackground(new Color(35, 91, 145));
        button.setForeground(Color.WHITE);
        button.addActionListener(e -> {
            try { task.run(); }
            catch (Exception ex) { showError(ex); }
        });
        panel.add(button);
    }

    private String ask(String message) {
        return JOptionPane.showInputDialog(this, message);
    }

    private int askInt(String message) {
        return Integer.parseInt(required(ask(message)));
    }

    private double askDouble(String message) {
        return Double.parseDouble(required(ask(message)));
    }

    private String required(String value) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException("Input cannot be empty.");
        return value.trim();
    }

    private void log(String message) {
        output.append(message + "\n");
        output.setCaretPosition(output.getDocument().getLength());
    }

    private void showError(Exception ex) {
        String message = ex.getMessage() == null ? ex.toString() : ex.getMessage();
        JOptionPane.showMessageDialog(this, message, "Operation failed", JOptionPane.ERROR_MESSAGE);
        log("ERROR: " + message);
    }

    private void addCustomer() throws SQLException {
        String name = required(ask("Customer name:"));
        int age = askInt("Age:");
        String phone = required(ask("Phone number:"));
        String address = required(ask("Address:"));
        String email = required(ask("Email:"));
        int id = bank.addCustomer(new Customer(0, name, age, phone, address, email));
        log("Customer created successfully. Customer ID: " + id);
        JOptionPane.showMessageDialog(this, "Customer ID: " + id);
    }

    private void viewCustomers() throws SQLException {
        List<Customer> customers = bank.getAllCustomers();
        String[] columns = {"ID", "Name", "Age", "Phone", "Address", "Email"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        for (Customer c : customers) model.addRow(new Object[]{c.getCustomerId(), c.getName(),
                c.getAge(), c.getPhoneNumber(), c.getAddress(), c.getEmail()});
        showTable("Customers", model);
    }

    private void updateCustomer() throws SQLException {
        int id = askInt("Customer ID:");
        String choice = JOptionPane.showInputDialog(this, "Enter P to update phone or A to update address:");
        if (choice == null) return;
        if ("P".equalsIgnoreCase(choice.trim()))
            bank.updateCustomerPhone(id, required(ask("New phone number:")));
        else if ("A".equalsIgnoreCase(choice.trim()))
            bank.updateCustomerAddress(id, required(ask("New address:")));
        else throw new IllegalArgumentException("Choose P or A.");
        log("Customer details updated.");
    }

    private void createAccount() throws SQLException {
        int customerId = askInt("Customer ID:");
        String type = (String) JOptionPane.showInputDialog(this, "Account type:", "Create Account",
                JOptionPane.QUESTION_MESSAGE, null, new String[]{"SAVINGS", "CURRENT"}, "SAVINGS");
        if (type == null) return;
        int accountNo = bank.addAccount(new Account(0, customerId, type, 0.0, "ACTIVE"));
        log("Account created. Account number: " + accountNo);
        JOptionPane.showMessageDialog(this, "Account number: " + accountNo);
    }

    private void viewAccounts() throws SQLException {
        List<Account> accounts = bank.getAllAccounts();
        String[] columns = {"Account No.", "Customer ID", "Type", "Balance", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        for (Account a : accounts) model.addRow(new Object[]{a.getAccountNumber(), a.getCustomerId(),
                a.getAccountType(), String.format("%.2f", a.getBalance()), a.getAccountStatus()});
        showTable("Accounts", model);
    }

    private void changeAccountStatus() throws SQLException {
        int accountNo = askInt("Account number:");
        String status = (String) JOptionPane.showInputDialog(this, "Select status:", "Account Status",
                JOptionPane.QUESTION_MESSAGE, null, new String[]{"ACTIVE", "CLOSED"}, "ACTIVE");
        if (status == null) return;
        bank.setAccountStatus(accountNo, status);
        log("Account " + accountNo + " status changed to " + status + ".");
    }

    private void depositMoney() throws SQLException {
        int account = askInt("Account number:");
        double amount = askDouble("Deposit amount:");
        deposit.depositMoney(account, amount);
        log(deposit.generateReceipt(account, amount));
    }

    private void withdrawMoney() throws SQLException {
        int account = askInt("Account number:");
        double amount = askDouble("Withdrawal amount:");
        withdrawal.withdrawMoney(account, amount);
        log("Withdrawal of " + amount + " completed for account " + account + ".");
    }

    private void balanceEnquiry() throws SQLException {
        int account = askInt("Account number:");
        log(balanceEnquiry.displayAccountSummary(account));
        JOptionPane.showMessageDialog(this, balanceEnquiry.displayAccountSummary(account), "Balance Enquiry",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void transferMoney() throws SQLException {
        int sender = askInt("Sender account number:");
        int receiver = askInt("Receiver account number:");
        double amount = askDouble("Transfer amount:");
        fundTransfer.transferMoney(sender, receiver, amount);
        log("Transferred " + amount + " from " + sender + " to " + receiver + ".");
    }

    private void viewTransactions() throws SQLException {
        int account = askInt("Account number:");
        List<Transaction> transactions = transactionHistory.viewTransactionHistory(account);
        String[] columns = {"Transaction ID", "Account", "Type", "Amount", "Date", "Description"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        for (Transaction t : transactions) model.addRow(new Object[]{t.getTransactionId(), t.getAccountNumber(),
                t.getTransactionType(), String.format("%.2f", t.getAmount()), t.getTransactionDate(), t.getDescription()});
        showTable("Transaction History", model);
    }

    private void applyLoan() throws SQLException {
        int customerId = askInt("Customer ID:");
        double amount = askDouble("Loan amount:");
        double rate = askDouble("Annual interest rate (%):");
        int months = askInt("Duration in months:");
        int id = loan.applyLoan(customerId, amount, rate, months);
        double emi = loan.calculateEMI(amount, rate, months);
        log("Loan application submitted. Loan ID: " + id + " | Monthly EMI: " + String.format("%.2f", emi));
        JOptionPane.showMessageDialog(this, "Loan ID: " + id + "\nEstimated monthly EMI: " + String.format("%.2f", emi));
    }

    private void manageLoans() throws SQLException {
        List<String[]> loans = loan.getAllLoans();
        String[] columns = {"Loan ID", "Customer ID", "Amount", "Annual Rate", "Months", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        for (String[] row : loans) model.addRow(row);
        showTable("Loan Applications", model);
        String idText = ask("Optional: enter Loan ID to update status (Cancel to skip):");
        if (idText == null || idText.trim().isEmpty()) return;
        int id = Integer.parseInt(idText.trim());
        String status = (String) JOptionPane.showInputDialog(this, "New status:", "Update Loan",
                JOptionPane.QUESTION_MESSAGE, null, new String[]{"PENDING", "APPROVED", "REJECTED"}, "PENDING");
        if (status != null) {
            loan.updateLoanStatus(id, status);
            log("Loan " + id + " status updated to " + status + ".");
        }
    }

    private void showTable(String title, DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        JScrollPane pane = new JScrollPane(table);
        pane.setPreferredSize(new Dimension(850, 400));
        JOptionPane.showMessageDialog(this, pane, title, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BankingManagementSystem().setVisible(true));
    }
}
