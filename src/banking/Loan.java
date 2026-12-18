package banking;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Loan {
    private int loanId;
    private int customerId;
    private double loanAmount;
    private double interestRate;
    private int loanDuration;
    private String loanStatus;

    public Loan() { }

    public Loan(int loanId, int customerId, double loanAmount,
                double interestRate, int loanDuration, String loanStatus) {
        this.loanId = loanId;
        this.customerId = customerId;
        this.loanAmount = loanAmount;
        this.interestRate = interestRate;
        this.loanDuration = loanDuration;
        this.loanStatus = loanStatus;
    }

    public int getLoanId() { return loanId; }
    public int getCustomerId() { return customerId; }
    public double getLoanAmount() { return loanAmount; }
    public double getInterestRate() { return interestRate; }
    public int getLoanDuration() { return loanDuration; }
    public String getLoanStatus() { return loanStatus; }

    public int applyLoan(int customerId, double amount, double annualRate, int months) throws SQLException {
        if (amount <= 0 || annualRate < 0 || months <= 0)
            throw new IllegalArgumentException("Enter a positive loan amount and duration; rate cannot be negative.");
        String sql = "INSERT INTO loans(customer_id, loan_amount, interest_rate, loan_duration, loan_status) VALUES(?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, customerId);
            ps.setDouble(2, amount);
            ps.setDouble(3, annualRate);
            ps.setInt(4, months);
            ps.setString(5, "PENDING");
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        throw new SQLException("Loan ID was not generated.");
    }

    public double calculateEMI(double principal, double annualRate, int months) {
        if (principal <= 0 || months <= 0 || annualRate < 0)
            throw new IllegalArgumentException("Invalid loan values.");
        double monthlyRate = annualRate / 12.0 / 100.0;
        if (monthlyRate == 0) return principal / months;
        double factor = Math.pow(1 + monthlyRate, months);
        return principal * monthlyRate * factor / (factor - 1);
    }

    public void updateLoanStatus(int loanId, String status) throws SQLException {
        if (!"APPROVED".equals(status) && !"REJECTED".equals(status) && !"PENDING".equals(status))
            throw new IllegalArgumentException("Status must be PENDING, APPROVED or REJECTED.");
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE loans SET loan_status=? WHERE loan_id=?")) {
            ps.setString(1, status);
            ps.setInt(2, loanId);
            if (ps.executeUpdate() == 0) throw new SQLException("Loan not found.");
        }
    }

    public List<String[]> getAllLoans() throws SQLException {
        List<String[]> list = new ArrayList<String[]>();
        String sql = "SELECT * FROM loans ORDER BY loan_id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new String[] { String.valueOf(rs.getInt("loan_id")),
                        String.valueOf(rs.getInt("customer_id")),
                        String.valueOf(rs.getDouble("loan_amount")),
                        String.valueOf(rs.getDouble("interest_rate")),
                        String.valueOf(rs.getInt("loan_duration")), rs.getString("loan_status") });
            }
        }
        return list;
    }
}
