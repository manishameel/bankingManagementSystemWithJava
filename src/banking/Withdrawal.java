package banking;

import java.sql.*;

public class Withdrawal {
    public void withdrawMoney(int accountNumber, double amount) throws SQLException {
        validateAmount(amount);
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                Account account = Deposit.findActiveAccount(con, accountNumber);
                if (account.getBalance() < amount) throw new SQLException("Insufficient balance.");
                Deposit.updateBalance(con, accountNumber, account.getBalance() - amount);
                Deposit.addTransaction(con, accountNumber, "WITHDRAWAL", amount, "Cash withdrawal");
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

    public boolean checkSufficientBalance(double balance, double amount) {
        return balance >= amount;
    }
}
