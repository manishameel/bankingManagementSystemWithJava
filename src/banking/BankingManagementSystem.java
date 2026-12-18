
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

    private final JTextArea output = new JTextArea(5, 30);

    private final JLabel customersValue = new JLabel("0");
    private final JLabel accountsValue = new JLabel("0");
    private final JLabel balanceValue = new JLabel("₹ 0.00");

    private final Color sidebarBlue = new Color(91, 145, 245);
    private final Color deepBlue = new Color(75, 83, 235);
    private final Color pageBg = new Color(246, 247, 250);

    public BankingManagementSystem() {

        setTitle("Sky Bank Limited - Banking Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 760);
        setMinimumSize(new Dimension(980, 650));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(pageBg);
        setContentPane(root);

        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildMainPanel(), BorderLayout.CENTER);

        log("Welcome to Sky Bank Limited.");
        log("Configure DBConnection.java and execute database/schema.sql first.");

        refreshDashboard();
    }

    
    private JPanel buildSidebar() {

        JPanel sidebar = new JPanel();

        sidebar.setPreferredSize(new Dimension(225, 0));
        sidebar.setBackground(sidebarBlue);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        sidebar.setBorder(new EmptyBorder(18, 10, 15, 10));

        JLabel bankIcon = new JLabel("🏦");
        bankIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 60));
        bankIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(bankIcon);

        JLabel bankName = new JLabel("Sky Bank Limited");
        bankName.setFont(new Font("SansSerif", Font.BOLD, 19));
        bankName.setForeground(new Color(25, 35, 105));
        bankName.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(bankName);
        sidebar.add(Box.createVerticalStrut(22));

        addNav(sidebar, "☰   Menu List", null);
        addNav(sidebar, "⌂   Home", this::refreshDashboard);
        addNav(sidebar, "👥   Customer Queries", this::viewCustomers);
        addNav(sidebar, "▣   Accounts Queries", this::viewAccounts);
        addNav(sidebar, "💰   Balance Record", this::showAllBalances);
        addNav(sidebar, "↔   Fund Transfer", this::transferMoney);
        addNav(sidebar, "▤   Transaction History", this::viewTransactions);
        addNav(sidebar, "▱   Loan Queries", this::manageLoans);

        sidebar.add(Box.createVerticalGlue());

        addNav(sidebar, "⏻   Log Out", () -> {

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to exit?",
                    "Log Out",
                    JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {
                dispose();
            }
        });

        return sidebar;
    }

    
    private void addNav(JPanel sidebar, String text, Task task) {

        JButton button = new JButton(text);

        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        button.setPreferredSize(new Dimension(205, 46));

        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));

        button.setForeground(new Color(30, 45, 90));
        button.setBackground(sidebarBlue);

        button.setBorder(new EmptyBorder(8, 12, 8, 5));
        button.setFocusPainted(false);
        button.setOpaque(true);

        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        if (task != null) {
            button.addActionListener(e -> runTask(task));
        }

        sidebar.add(button);
    }

    
    private JPanel buildMainPanel() {

        JPanel main = new JPanel(new BorderLayout(12, 16));

        main.setBackground(pageBg);
        main.setBorder(new EmptyBorder(18, 18, 14, 18));

        
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel title = new JLabel("🏦  Banking Management System");

        title.setFont(new Font("SansSerif", Font.BOLD, 23));
        title.setForeground(new Color(35, 45, 90));

        top.add(title, BorderLayout.WEST);

        JLabel subTitle = new JLabel("DASHBOARD");

        subTitle.setFont(new Font("SansSerif", Font.BOLD, 13));
        subTitle.setForeground(new Color(80, 85, 120));

        top.add(subTitle, BorderLayout.SOUTH);

        main.add(top, BorderLayout.NORTH);

        
        JPanel center = new JPanel(new BorderLayout(12, 24));
        center.setOpaque(false);

        
        JPanel cards = new JPanel(new GridLayout(1, 3, 14, 12));
        cards.setOpaque(false);

        cards.add(makeSummaryCard(
                "👥",
                "Total Customers",
                customersValue,
                this::viewCustomers
        ));

        cards.add(makeSummaryCard(
                "🏦",
                "Total Accounts",
                accountsValue,
                this::viewAccounts
        ));

        cards.add(makeSummaryCard(
                "💰",
                "Total Balance",
                balanceValue,
                this::showAllBalances
        ));

        center.add(cards, BorderLayout.NORTH);

        
        JPanel actionArea = new JPanel(new BorderLayout());
        actionArea.setOpaque(false);

        JLabel actionTitle = new JLabel("  Banking Operations");

        actionTitle.setFont(new Font("SansSerif", Font.BOLD, 17));
        actionTitle.setForeground(new Color(45, 55, 90));

        actionArea.add(actionTitle, BorderLayout.NORTH);

        JPanel actions = new JPanel(new GridLayout(0, 3, 12, 12));

        actions.setOpaque(false);
        actions.setBorder(new EmptyBorder(12, 0, 0, 0));

        addAction(actions, "Add Customer", this::addCustomer);
        addAction(actions, "View Customers", this::viewCustomers);
        addAction(actions, "Update Customer", this::updateCustomer);

        addAction(actions, "Create Account", this::createAccount);
        addAction(actions, "View Accounts", this::viewAccounts);
        addAction(actions, "Activate / Close Account", this::changeAccountStatus);

        addAction(actions, "Deposit Money", this::depositMoney);
        addAction(actions, "Withdraw Money", this::withdrawMoney);
        addAction(actions, "Balance Enquiry", this::balanceEnquiry);

        addAction(actions, "Fund Transfer", this::transferMoney);
        addAction(actions, "Transaction History", this::viewTransactions);
        addAction(actions, "Apply for Loan", this::applyLoan);

        addAction(actions, "View / Update Loans", this::manageLoans);

        actionArea.add(actions, BorderLayout.CENTER);

        center.add(actionArea, BorderLayout.CENTER);

        main.add(center, BorderLayout.CENTER);

        
        output.setEditable(false);
        output.setFont(new Font("Monospaced", Font.PLAIN, 12));
        output.setLineWrap(true);
        output.setWrapStyleWord(true);
        output.setBackground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(output);

        scroll.setPreferredSize(new Dimension(500, 125));
        scroll.setBorder(
                BorderFactory.createTitledBorder("Activity / Results")
        );

        main.add(scroll, BorderLayout.SOUTH);

        return main;
    }

    
    private JPanel makeSummaryCard(
            String icon,
            String heading,
            JLabel value,
            Task task) {

        JPanel card = new JPanel(new BorderLayout(6, 8));

        card.setBackground(deepBlue);

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(45, 55, 155)
                ),
                new EmptyBorder(12, 14, 8, 14)
        ));

        JLabel iconLabel = new JLabel(icon);

        iconLabel.setFont(
                new Font("Segoe UI Emoji", Font.PLAIN, 30)
        );

        value.setFont(new Font("SansSerif", Font.BOLD, 24));
        value.setForeground(Color.WHITE);

        JPanel upper = new JPanel(new BorderLayout());
        upper.setOpaque(false);

        upper.add(iconLabel, BorderLayout.WEST);
        upper.add(value, BorderLayout.EAST);

        JLabel label = new JLabel(heading, SwingConstants.LEFT);

        label.setForeground(Color.WHITE);
        label.setFont(new Font("SansSerif", Font.BOLD, 14));

        JButton details = new JButton("View Details  ⚙");

        details.setFont(new Font("SansSerif", Font.BOLD, 11));
        details.setBackground(new Color(245, 245, 245));
        details.setFocusPainted(false);

        details.addActionListener(e -> runTask(task));

        JPanel footer = new JPanel(new BorderLayout(5, 0));
        footer.setOpaque(false);

        footer.add(label, BorderLayout.CENTER);
        footer.add(details, BorderLayout.EAST);

        card.add(upper, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);

        return card;
    }

    
    private void addAction(JPanel panel, String text, Task task) {

        JButton button = new JButton(text);

        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(48, 105, 165));

        button.setFocusPainted(false);

        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(35, 80, 130)
                ),
                new EmptyBorder(13, 8, 13, 8)
        ));

        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        button.addActionListener(e -> runTask(task));

        panel.add(button);
    }

    private interface Task {
        void run() throws Exception;
    }

    private void runTask(Task task) {

        try {
            task.run();
        } catch (Exception ex) {
            showError(ex);
        }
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

        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Input cannot be empty.");
        }

        return value.trim();
    }

    
    private void log(String message) {

        output.append(message + "\n");

        output.setCaretPosition(
                output.getDocument().getLength()
        );
    }

    private void showError(Exception ex) {

        String message = ex.getMessage() == null
                ? ex.toString()
                : ex.getMessage();

        JOptionPane.showMessageDialog(
                this,
                message,
                "Operation failed",
                JOptionPane.ERROR_MESSAGE
        );

        log("ERROR: " + message);
    }

    
    private void refreshDashboard() {

        try {

            List<Customer> customers = bank.getAllCustomers();
            List<Account> accounts = bank.getAllAccounts();

            double total = 0;

            for (Account a : accounts) {
                total += a.getBalance();
            }

            customersValue.setText(String.valueOf(customers.size()));
            accountsValue.setText(String.valueOf(accounts.size()));

            balanceValue.setText(
                    String.format("₹ %.2f", total)
            );

        } catch (Exception ex) {

            customersValue.setText("--");
            accountsValue.setText("--");
            balanceValue.setText("--");

            log("Dashboard data unavailable: " + ex.getMessage());
        }
    }

    
    private void showAllBalances() throws SQLException {

        List<Account> accounts = bank.getAllAccounts();

        String[] columns = {
                "Account No.",
                "Customer ID",
                "Type",
                "Balance",
                "Status"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0);

        for (Account a : accounts) {

            model.addRow(new Object[]{
                    a.getAccountNumber(),
                    a.getCustomerId(),
                    a.getAccountType(),
                    String.format("%.2f", a.getBalance()),
                    a.getAccountStatus()
            });
        }

        showTable("Balance Record", model);
    }

    
    private void addCustomer() throws SQLException {

        String name = required(ask("Customer name:"));
        int age = askInt("Age:");

        String phone = required(ask("Phone number:"));
        String address = required(ask("Address:"));
        String email = required(ask("Email:"));

        int id = bank.addCustomer(
                new Customer(0, name, age, phone, address, email)
        );

        log("Customer created successfully. Customer ID: " + id);

        JOptionPane.showMessageDialog(this, "Customer ID: " + id);

        refreshDashboard();
    }

    
    private void viewCustomers() throws SQLException {

        List<Customer> customers = bank.getAllCustomers();

        String[] columns = {
                "ID", "Name", "Age", "Phone", "Address", "Email"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0);

        for (Customer c : customers) {

            model.addRow(new Object[]{
                    c.getCustomerId(),
                    c.getName(),
                    c.getAge(),
                    c.getPhoneNumber(),
                    c.getAddress(),
                    c.getEmail()
            });
        }

        showTable("Customers", model);
    }

   
    private void updateCustomer() throws SQLException {

        int id = askInt("Customer ID:");

        String choice = JOptionPane.showInputDialog(
                this,
                "Enter P to update phone or A to update address:"
        );

        if (choice == null) return;

        if ("P".equalsIgnoreCase(choice.trim())) {

            bank.updateCustomerPhone(
                    id,
                    required(ask("New phone number:"))
            );

        } else if ("A".equalsIgnoreCase(choice.trim())) {

            bank.updateCustomerAddress(
                    id,
                    required(ask("New address:"))
            );

        } else {

            throw new IllegalArgumentException("Choose P or A.");
        }

        log("Customer details updated.");
    }

   
    private void createAccount() throws SQLException {

        int customerId = askInt("Customer ID:");

        String type = (String) JOptionPane.showInputDialog(
                this,
                "Account type:",
                "Create Account",
                JOptionPane.QUESTION_MESSAGE,
                null,
                new String[]{"SAVINGS", "CURRENT"},
                "SAVINGS"
        );

        if (type == null) return;

        int accountNo = bank.addAccount(
                new Account(0, customerId, type, 0.0, "ACTIVE")
        );

        log("Account created. Account number: " + accountNo);

        JOptionPane.showMessageDialog(
                this,
                "Account number: " + accountNo
        );

        refreshDashboard();
    }

    
    private void viewAccounts() throws SQLException {

        List<Account> accounts = bank.getAllAccounts();

        String[] columns = {
                "Account No.", "Customer ID", "Type", "Balance", "Status"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0);

        for (Account a : accounts) {

            model.addRow(new Object[]{
                    a.getAccountNumber(),
                    a.getCustomerId(),
                    a.getAccountType(),
                    String.format("%.2f", a.getBalance()),
                    a.getAccountStatus()
            });
        }

        showTable("Accounts", model);
    }

    
    private void changeAccountStatus() throws SQLException {

        int accountNo = askInt("Account number:");

        String status = (String) JOptionPane.showInputDialog(
                this,
                "Select status:",
                "Account Status",
                JOptionPane.QUESTION_MESSAGE,
                null,
                new String[]{"ACTIVE", "CLOSED"},
                "ACTIVE"
        );

        if (status == null) return;

        bank.setAccountStatus(accountNo, status);

        log("Account " + accountNo + " status changed to " + status + ".");
    }

    
    private void depositMoney() throws SQLException {

        int account = askInt("Account number:");
        double amount = askDouble("Deposit amount:");

        deposit.depositMoney(account, amount);

        log(deposit.generateReceipt(account, amount));

        refreshDashboard();
    }

    
    private void withdrawMoney() throws SQLException {

        int account = askInt("Account number:");
        double amount = askDouble("Withdrawal amount:");

        withdrawal.withdrawMoney(account, amount);

        log("Withdrawal of " + amount +
                " completed for account " + account + ".");

        refreshDashboard();
    }

    
    private void balanceEnquiry() throws SQLException {

        int account = askInt("Account number:");

        String summary =
                balanceEnquiry.displayAccountSummary(account);

        log(summary);

        JOptionPane.showMessageDialog(
                this,
                summary,
                "Balance Enquiry",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    
    private void transferMoney() throws SQLException {

        int sender = askInt("Sender account number:");
        int receiver = askInt("Receiver account number:");

        double amount = askDouble("Transfer amount:");

        fundTransfer.transferMoney(sender, receiver, amount);

        log("Transferred " + amount +
                " from " + sender + " to " + receiver + ".");

        refreshDashboard();
    }

    private void viewTransactions() throws SQLException {

        int account = askInt("Account number:");

        List<Transaction> transactions =
                transactionHistory.viewTransactionHistory(account);

        String[] columns = {
                "Transaction ID",
                "Account",
                "Type",
                "Amount",
                "Date",
                "Description"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0);

        for (Transaction t : transactions) {

            model.addRow(new Object[]{
                    t.getTransactionId(),
                    t.getAccountNumber(),
                    t.getTransactionType(),
                    String.format("%.2f", t.getAmount()),
                    t.getTransactionDate(),
                    t.getDescription()
            });
        }

        showTable("Transaction History", model);
    }

   
    private void applyLoan() throws SQLException {

        int customerId = askInt("Customer ID:");

        double amount = askDouble("Loan amount:");
        double rate = askDouble("Annual interest rate (%):");

        int months = askInt("Duration in months:");

        int id = loan.applyLoan(
                customerId,
                amount,
                rate,
                months
        );

        double emi = loan.calculateEMI(amount, rate, months);

        log("Loan application submitted. Loan ID: " + id +
                " | Monthly EMI: " + String.format("%.2f", emi));

        JOptionPane.showMessageDialog(
                this,
                "Loan ID: " + id +
                        "\nEstimated monthly EMI: " +
                        String.format("%.2f", emi)
        );
    }

   
    private void manageLoans() throws SQLException {

        List<String[]> loans = loan.getAllLoans();

        String[] columns = {
                "Loan ID",
                "Customer ID",
                "Amount",
                "Annual Rate",
                "Months",
                "Status"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0);

        for (String[] row : loans) {
            model.addRow(row);
        }

        showTable("Loan Applications", model);

        String idText = ask(
                "Optional: enter Loan ID to update status (Cancel to skip):"
        );

        if (idText == null || idText.trim().isEmpty()) return;

        int id = Integer.parseInt(idText.trim());

        String status = (String) JOptionPane.showInputDialog(
                this,
                "New status:",
                "Update Loan",
                JOptionPane.QUESTION_MESSAGE,
                null,
                new String[]{"PENDING", "APPROVED", "REJECTED"},
                "PENDING"
        );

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

        JOptionPane.showMessageDialog(
                this,
                pane,
                title,
                JOptionPane.INFORMATION_MESSAGE
        );
    }

  
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            new BankingManagementSystem().setVisible(true);

        });
    }
}
