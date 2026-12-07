package dao;

import database.DBConnection;
import model.Budget;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BudgetDAO {

  
    public boolean saveBudget(Budget budget) throws SQLException {
        String sql = "INSERT INTO budgets (user_id, category, amount, month, year) VALUES (?,?,?,?,?) "
                   + "ON DUPLICATE KEY UPDATE amount=VALUES(amount)";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, budget.getUserId());
            ps.setString(2, budget.getCategory());
            ps.setDouble(3, budget.getAmount());
            ps.setInt(4, budget.getMonth());
            ps.setInt(5, budget.getYear());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) budget.setBudgetId(keys.getInt(1));
                return true;
            }
        }
        return false;
    }

   
    public List<Budget> getBudgetsByMonth(int userId, int month, int year) throws SQLException {
        String sql = "SELECT * FROM budgets WHERE user_id=? AND month=? AND year=?";
        List<Budget> list = new ArrayList<>();
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, month);
            ps.setInt(3, year);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

   
    public List<Budget> getAllBudgets(int userId) throws SQLException {
        String sql = "SELECT * FROM budgets WHERE user_id=? ORDER BY year DESC, month DESC, category";
        List<Budget> list = new ArrayList<>();
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    
    public boolean updateBudget(Budget budget) throws SQLException {
        String sql = "UPDATE budgets SET amount=? WHERE budget_id=? AND user_id=?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, budget.getAmount());
            ps.setInt(2, budget.getBudgetId());
            ps.setInt(3, budget.getUserId());
            return ps.executeUpdate() > 0;
        }
    }

   
    public boolean deleteBudget(int budgetId, int userId) throws SQLException {
        String sql = "DELETE FROM budgets WHERE budget_id=? AND user_id=?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, budgetId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

   

    private Budget mapRow(ResultSet rs) throws SQLException {
        Budget b = new Budget();
        b.setBudgetId(rs.getInt("budget_id"));
        b.setUserId(rs.getInt("user_id"));
        b.setCategory(rs.getString("category"));
        b.setAmount(rs.getDouble("amount"));
        b.setMonth(rs.getInt("month"));
        b.setYear(rs.getInt("year"));
        return b;
    }
}
