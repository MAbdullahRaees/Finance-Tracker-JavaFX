package dao;

import database.DBConnection;
import model.Income;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class IncomeDAO {

    // ── CREATE ───────────────────────────────────────────────────────

    public boolean addIncome(Income income) throws SQLException {
        String sql = "INSERT INTO income (user_id, amount, source, income_date, description) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, income.getUserId());
            ps.setDouble(2, income.getAmount());
            ps.setString(3, income.getSource());
            ps.setDate(4, Date.valueOf(income.getIncomeDate()));
            ps.setString(5, income.getDescription());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) income.setIncomeId(keys.getInt(1));
                return true;
            }
        }
        return false;
    }

    
    public List<Income> getAllIncome(int userId) throws SQLException {
        String sql = "SELECT * FROM income WHERE user_id=? ORDER BY income_date DESC";
        return query(sql, userId);
    }

    
    public List<Income> getIncomeByDateRange(int userId, LocalDate from, LocalDate to) throws SQLException {
        String sql = "SELECT * FROM income WHERE user_id=? AND income_date BETWEEN ? AND ? "
                   + "ORDER BY income_date DESC";
        List<Income> list = new ArrayList<>();
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setDate(2, Date.valueOf(from));
            ps.setDate(3, Date.valueOf(to));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

   
    public double getTotalIncomeForMonth(int userId, int month, int year) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount),0) FROM income "
                   + "WHERE user_id=? AND MONTH(income_date)=? AND YEAR(income_date)=?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, month);
            ps.setInt(3, year);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        }
        return 0.0;
    }

    
    public double getTotalIncome(int userId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount),0) FROM income WHERE user_id=?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        }
        return 0.0;
    }

   

    public boolean updateIncome(Income income) throws SQLException {
        String sql = "UPDATE income SET amount=?, source=?, income_date=?, description=? "
                   + "WHERE income_id=? AND user_id=?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, income.getAmount());
            ps.setString(2, income.getSource());
            ps.setDate(3, Date.valueOf(income.getIncomeDate()));
            ps.setString(4, income.getDescription());
            ps.setInt(5, income.getIncomeId());
            ps.setInt(6, income.getUserId());
            return ps.executeUpdate() > 0;
        }
    }

    
    public boolean deleteIncome(int incomeId, int userId) throws SQLException {
        String sql = "DELETE FROM income WHERE income_id=? AND user_id=?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, incomeId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

   

    private List<Income> query(String sql, int userId) throws SQLException {
        List<Income> list = new ArrayList<>();
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    private Income mapRow(ResultSet rs) throws SQLException {
        Income income = new Income();
        income.setIncomeId(rs.getInt("income_id"));
        income.setUserId(rs.getInt("user_id"));
        income.setAmount(rs.getDouble("amount"));
        income.setSource(rs.getString("source"));
        income.setIncomeDate(rs.getDate("income_date").toLocalDate());
        income.setDescription(rs.getString("description"));
        return income;
    }
}
