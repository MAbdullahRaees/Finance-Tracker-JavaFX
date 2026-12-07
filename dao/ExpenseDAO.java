package dao;

import database.DBConnection;
import model.Expense;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Date;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.LinkedHashMap;

public class ExpenseDAO {

  

    public boolean addExpense(Expense expense) throws SQLException {
        String sql = "INSERT INTO expenses (user_id, amount, category, expense_date, description) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, expense.getUserId());
            ps.setDouble(2, expense.getAmount());
            ps.setString(3, expense.getCategory());
            ps.setDate(4, Date.valueOf(expense.getExpenseDate()));
            ps.setString(5, expense.getDescription());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) expense.setExpenseId(keys.getInt(1));
                return true;
            }
        }
        return false;
    }

 

    public List<Expense> getAllExpenses(int userId) throws SQLException {
        String sql = "SELECT * FROM expenses WHERE user_id=? ORDER BY expense_date DESC";
        return query(sql, userId);
    }

    public List<Expense> getExpensesByDateRange(int userId, LocalDate from, LocalDate to) throws SQLException {
        String sql = "SELECT * FROM expenses WHERE user_id=? AND expense_date BETWEEN ? AND ? "
                   + "ORDER BY expense_date DESC";
        List<Expense> list = new ArrayList<>();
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

    public double getTotalExpenseForMonth(int userId, int month, int year) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount),0) FROM expenses "
                   + "WHERE user_id=? AND MONTH(expense_date)=? AND YEAR(expense_date)=?";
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

    public double getTotalExpense(int userId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount),0) FROM expenses WHERE user_id=?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        }
        return 0.0;
    }

   
    public Map<String, Double> getExpenseByCategory(int userId, int month, int year) throws SQLException {
        String sql = "SELECT category, COALESCE(SUM(amount),0) AS total FROM expenses "
                   + "WHERE user_id=? AND MONTH(expense_date)=? AND YEAR(expense_date)=? "
                   + "GROUP BY category";
        Map<String, Double> map = new LinkedHashMap<>();
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, month);
            ps.setInt(3, year);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) map.put(rs.getString("category"), rs.getDouble("total"));
        }
        return map;
    }

    /** Returns spending for a specific category in a month/year. */
    public double getSpentByCategory(int userId, String category, int month, int year) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount),0) FROM expenses "
                   + "WHERE user_id=? AND category=? AND MONTH(expense_date)=? AND YEAR(expense_date)=?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, category);
            ps.setInt(3, month);
            ps.setInt(4, year);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        }
        return 0.0;
    }

   

    public boolean updateExpense(Expense expense) throws SQLException {
        String sql = "UPDATE expenses SET amount=?, category=?, expense_date=?, description=? "
                   + "WHERE expense_id=? AND user_id=?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, expense.getAmount());
            ps.setString(2, expense.getCategory());
            ps.setDate(3, Date.valueOf(expense.getExpenseDate()));
            ps.setString(4, expense.getDescription());
            ps.setInt(5, expense.getExpenseId());
            ps.setInt(6, expense.getUserId());
            return ps.executeUpdate() > 0;
        }
    }

   

    public boolean deleteExpense(int expenseId, int userId) throws SQLException {
        String sql = "DELETE FROM expenses WHERE expense_id=? AND user_id=?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, expenseId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    
    private List<Expense> query(String sql, int userId) throws SQLException {
        List<Expense> list = new ArrayList<>();
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    private Expense mapRow(ResultSet rs) throws SQLException {
        Expense e = new Expense();
        e.setExpenseId(rs.getInt("expense_id"));
        e.setUserId(rs.getInt("user_id"));
        e.setAmount(rs.getDouble("amount"));
        e.setCategory(rs.getString("category"));
        e.setExpenseDate(rs.getDate("expense_date").toLocalDate());
        e.setDescription(rs.getString("description"));
        return e;
    }
}
