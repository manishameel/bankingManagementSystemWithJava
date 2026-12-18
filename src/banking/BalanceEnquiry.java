package banking;

import java.sql.*;

public class BalanceEnquiry {
    public Account checkBalance(int accountNumber) throws SQLException {
        return new Bank().searchAccount(accountNumber);
    }

    public String displayBalance(int accountNumber) throws SQLException {
        Account account = checkBalance(accountNumber);
        if (account == null) throw new SQLException("Account not found.");
        return "Available balance: " + String.format("%.2f", account.getBalance());
    }

    public String displayAccountSummary(int accountNumber) throws SQLException {
        Account account = checkBalance(accountNumber);
        if (account == null) throw new SQLException("Account not found.");
        return "Account: " + account.getAccountNumber() + "\nType: " + account.getAccountType()
                + "\nStatus: " + account.getAccountStatus() + "\nBalance: "
                + String.format("%.2f", account.getBalance());
    }
}
