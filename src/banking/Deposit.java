package banking;

import java.sql.*;

public class Deposit {
    public void depositMoney(int accountNumber, double amount) throws SQLException {
        validateAmount(amount);
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                Account account = findActiveAccount(con, accountNumber);
                updateBalance(con, accountNumber, account.getBalance() + amount);
                addTransaction(con, accountNumber, "DEPOSIT", amount, "Cash deposit");
                con.commit();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public boolean validateAmount(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be greater than zero.");
        return true;
    }

    public String generateReceipt(int accountNumber, double amount) {
        return "Deposit of " + amount + " completed for account " + accountNumber + ".";
    }

    static Account findActiveAccount(Connection con, int accountNumber) throws SQLException {
        String sql = "SELECT * FROM accounts WHERE account_number=? FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Account not found.");
                Account account = new Account(rs.getInt("account_number"), rs.getInt("customer_id"),
                        rs.getString("account_type"), rs.getDouble("balance"), rs.getString("account_status"));
                if (!"ACTIVE".equalsIgnoreCase(account.getAccountStatus()))
                    throw new SQLException("Account is not active.");
                return account;
            }
        }
    }

    static void updateBalance(Connection con, int accountNumber, double balance) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("UPDATE accounts SET balance=? WHERE account_number=?")) {
            ps.setDouble(1, balance);
            ps.setInt(2, accountNumber);
            ps.executeUpdate();
        }
    }

    static void addTransaction(Connection con, int accountNumber, String type,
                               double amount, String description) throws SQLException {
        String sql = "INSERT INTO transactions(account_number, transaction_type, amount, description) VALUES(?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, accountNumber);
            ps.setString(2, type);
            ps.setDouble(3, amount);
            ps.setString(4, description);
            ps.executeUpdate();
        }
    }
}
