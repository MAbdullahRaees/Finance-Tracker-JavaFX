package controller;

import dao.ExpenseDAO;
import dao.IncomeDAO;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.*;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import model.User;
import utility.AlertUtil;
import utility.NavigationUtil;
import utility.SessionManager;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.*;


public class DashboardController implements Initializable {

  
    @FXML private Label lblWelcome, lblBalance, lblTotalIncome,
                        lblTotalExpense, lblMonthlySavings, lblSavingsMonth;

    
    @FXML private PieChart pieChart;
    @FXML private BarChart<String, Number> barChart;
    @FXML private LineChart<String, Number> lineChart;

    private final IncomeDAO  incomeDAO  = new IncomeDAO();
    private final ExpenseDAO expenseDAO = new ExpenseDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        User user = SessionManager.getInstance().getCurrentUser();
        lblWelcome.setText("Hello, " + user.getFullName() + " 👋");
        loadSummary(user.getUserId());
        loadPieChart(user.getUserId());
        loadBarChart(user.getUserId());
        loadLineChart(user.getUserId());
    }

   

    private void loadSummary(int userId) {
        try {
            double totalIncome  = incomeDAO.getTotalIncome(userId);
            double totalExpense = expenseDAO.getTotalExpense(userId);
            double balance      = totalIncome - totalExpense;

            LocalDate now = LocalDate.now();
            double monthIncome  = incomeDAO.getTotalIncomeForMonth(userId,  now.getMonthValue(), now.getYear());
            double monthExpense = expenseDAO.getTotalExpenseForMonth(userId, now.getMonthValue(), now.getYear());
            double savings      = monthIncome - monthExpense;

            String cur = SessionManager.getInstance().getCurrentUser().getCurrency();

            lblTotalIncome.setText(cur + " " + String.format("%.2f", totalIncome));
            lblTotalExpense.setText(cur + " " + String.format("%.2f", totalExpense));
            lblBalance.setText(cur + " " + String.format("%.2f", balance));
            lblMonthlySavings.setText(cur + " " + String.format("%.2f", savings));
            lblSavingsMonth.setText(now.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + now.getYear());

        } catch (SQLException e) {
            AlertUtil.showError("Dashboard Error", "Failed to load summary: " + e.getMessage());
        }
    }

    private void loadPieChart(int userId) {
        try {
            LocalDate now = LocalDate.now();
            Map<String, Double> data = expenseDAO.getExpenseByCategory(
                    userId, now.getMonthValue(), now.getYear());
            List<PieChart.Data> slices = new ArrayList<>();
            data.forEach((cat, total) -> {
                if (total > 0) slices.add(new PieChart.Data(cat, total));
            });
            if (slices.isEmpty()) slices.add(new PieChart.Data("No Data", 1));
            pieChart.setData(FXCollections.observableArrayList(slices));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadBarChart(int userId) {
        try {
            XYChart.Series<String, Number> incomeSeries  = new XYChart.Series<>();
            XYChart.Series<String, Number> expenseSeries = new XYChart.Series<>();
            incomeSeries.setName("Income");
            expenseSeries.setName("Expense");

            LocalDate now = LocalDate.now();
            for (int i = 5; i >= 0; i--) {
                LocalDate d = now.minusMonths(i);
                int m = d.getMonthValue(), y = d.getYear();
                String label = Month.of(m).getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " " + y;
                incomeSeries.getData().add(new XYChart.Data<>(label,
                        incomeDAO.getTotalIncomeForMonth(userId, m, y)));
                expenseSeries.getData().add(new XYChart.Data<>(label,
                        expenseDAO.getTotalExpenseForMonth(userId, m, y)));
            }
            barChart.getData().setAll(incomeSeries, expenseSeries);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadLineChart(int userId) {
        try {
            XYChart.Series<String, Number> incomeSeries  = new XYChart.Series<>();
            XYChart.Series<String, Number> expenseSeries = new XYChart.Series<>();
            incomeSeries.setName("Income");
            expenseSeries.setName("Expense");

            LocalDate now = LocalDate.now();
            for (int i = 11; i >= 0; i--) {
                LocalDate d = now.minusMonths(i);
                int m = d.getMonthValue(), y = d.getYear();
                String label = Month.of(m).getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
                incomeSeries.getData().add(new XYChart.Data<>(label,
                        incomeDAO.getTotalIncomeForMonth(userId, m, y)));
                expenseSeries.getData().add(new XYChart.Data<>(label,
                        expenseDAO.getTotalExpenseForMonth(userId, m, y)));
            }
            lineChart.getData().setAll(incomeSeries, expenseSeries);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ── Navigation ───────────────────────────────────────────────────

    private Stage getStage() { return (Stage) lblBalance.getScene().getWindow(); }

    @FXML private void showDashboard() { NavigationUtil.navigateTo(getStage(), "/view/Dashboard.fxml", "Dashboard"); }
    @FXML private void showIncome()    { NavigationUtil.navigateTo(getStage(), "/view/Income.fxml",    "Income Management"); }
    @FXML private void showExpenses()  { NavigationUtil.navigateTo(getStage(), "/view/Expense.fxml",   "Expense Management"); }
    @FXML private void showBudget()    { NavigationUtil.navigateTo(getStage(), "/view/Budget.fxml",    "Budget Management"); }
    @FXML private void showReports()   { NavigationUtil.navigateTo(getStage(), "/view/Reports.fxml",   "Reports"); }
    @FXML private void showProfile()   { NavigationUtil.navigateTo(getStage(), "/view/Profile.fxml",   "My Profile"); }

    @FXML
    private void handleLogout() {
        if (AlertUtil.showConfirm("Logout", "Are you sure you want to logout?")) {
            SessionManager.getInstance().logout();
            NavigationUtil.navigateTo(getStage(), "/view/Login.fxml", "Finance Tracker – Login");
        }
    }
}
