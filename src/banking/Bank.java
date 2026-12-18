package banking;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Bank {
    private String bankName;
    private String branchName;

    public Bank() { this("Banking Management System", "Main Branch"); }

    public Bank(String bankName, String branchName) {
        this.bankName = bankName;
        this.branchName = branchName;
    }

    public String getBankName() { return bankName; }
    public String getBranchName() { return branchName; }

    public int addCustomer(Customer customer) throws SQLException {
        String sql = "INSERT INTO customers(name, age, phone_number, address, email) VALUES(?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, customer.getName());
            ps.setInt(2, customer.getAge());
            ps.setString(3, customer.getPhoneNumber());
            ps.setString(4, customer.getAddress());
            ps.setString(5, customer.getEmail());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        throw new SQLException("Customer ID was not generated.");
    }

    public void updateCustomerPhone(int customerId, String phone) throws SQLException {
        updateCustomerField(customerId, "phone_number", phone);
    }

    public void updateCustomerAddress(int customerId, String address) throws SQLException {
        updateCustomerField(customerId, "address", address);
    }

    private void updateCustomerField(int customerId, String column, String value) throws SQLException {
        String sql = "UPDATE customers SET " + column + "=? WHERE customer_id=?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, value);
            ps.setInt(2, customerId);
            if (ps.executeUpdate() == 0) throw new SQLException("Customer not found.");
        }
    }

    public Customer searchCustomer(int customerId) throws SQLException {
        String sql = "SELECT * FROM customers WHERE customer_id=?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return readCustomer(rs);
            }
        }
        return null;
    }

    public List<Customer> getAllCustomers() throws SQLException {
        List<Customer> list = new ArrayList<Customer>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM customers ORDER BY customer_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(readCustomer(rs));
        }
        return list;
    }

    private Customer readCustomer(ResultSet rs) throws SQLException {
        return new Customer(rs.getInt("customer_id"), rs.getString("name"), rs.getInt("age"),
                rs.getString("phone_number"), rs.getString("address"), rs.getString("email"));
    }

    public int addAccount(Account account) throws SQLException {
        String sql = "INSERT INTO accounts(customer_id, account_type, balance, account_status) VALUES(?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, account.getCustomerId());
            ps.setString(2, account.getAccountType());
            ps.setDouble(3, account.getBalance());
            ps.setString(4, account.getAccountStatus());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        throw new SQLException("Account number was not generated.");
    }

    public Account searchAccount(int accountNumber) throws SQLException {
        String sql = "SELECT * FROM accounts WHERE account_number=?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return readAccount(rs);
            }
        }
        return null;
    }

    public List<Account> getAllAccounts() throws SQLException {
        List<Account> list = new ArrayList<Account>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM accounts ORDER BY account_number");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(readAccount(rs));
        }
        return list;
    }

    private Account readAccount(ResultSet rs) throws SQLException {
        return new Account(rs.getInt("account_number"), rs.getInt("customer_id"),
                rs.getString("account_type"), rs.getDouble("balance"), rs.getString("account_status"));
    }

    public void setAccountStatus(int accountNumber, String status) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE accounts SET account_status=? WHERE account_number=?")) {
            ps.setString(1, status);
            ps.setInt(2, accountNumber);
            if (ps.executeUpdate() == 0) throw new SQLException("Account not found.");
        }
    }
}
