package banking;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionHistory {
    public List<Transaction> viewTransactionHistory(int accountNumber) throws SQLException {
        List<Transaction> list = new ArrayList<Transaction>();
        String sql = "SELECT * FROM transactions WHERE account_number=? ORDER BY transaction_date DESC";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Transaction(rs.getInt("transaction_id"), rs.getInt("account_number"),
                            rs.getString("transaction_type"), rs.getDouble("amount"),
                            rs.getTimestamp("transaction_date").toLocalDateTime(), rs.getString("description")));
                }
            }
        }
        return list;
    }

    public Transaction searchTransaction(int transactionId) throws SQLException {
        String sql = "SELECT * FROM transactions WHERE transaction_id=?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, transactionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return new Transaction(rs.getInt("transaction_id"), rs.getInt("account_number"),
                        rs.getString("transaction_type"), rs.getDouble("amount"),
                        rs.getTimestamp("transaction_date").toLocalDateTime(), rs.getString("description"));
            }
        }
        return null;
    }
}
