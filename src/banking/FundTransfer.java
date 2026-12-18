package banking;

import java.sql.*;

public class FundTransfer {
    public void transferMoney(int senderAccount, int receiverAccount, double amount) throws SQLException {
        if (senderAccount == receiverAccount) throw new IllegalArgumentException("Sender and receiver must be different.");
        if (amount <= 0) throw new IllegalArgumentException("Amount must be greater than zero.");

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                // Lock in a consistent account-number order to reduce deadlock risk.
                int first = Math.min(senderAccount, receiverAccount);
                int second = Math.max(senderAccount, receiverAccount);
                Account firstAccount = Deposit.findActiveAccount(con, first);
                Account secondAccount = Deposit.findActiveAccount(con, second);
                Account sender = senderAccount == first ? firstAccount : secondAccount;
                Account receiver = receiverAccount == first ? firstAccount : secondAccount;

                if (sender.getBalance() < amount) throw new SQLException("Insufficient balance.");
                Deposit.updateBalance(con, senderAccount, sender.getBalance() - amount);
                Deposit.updateBalance(con, receiverAccount, receiver.getBalance() + amount);
                Deposit.addTransaction(con, senderAccount, "TRANSFER_SENT", amount,
                        "Transfer to account " + receiverAccount);
                Deposit.addTransaction(con, receiverAccount, "TRANSFER_RECEIVED", amount,
                        "Transfer from account " + senderAccount);
                con.commit();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }
}
