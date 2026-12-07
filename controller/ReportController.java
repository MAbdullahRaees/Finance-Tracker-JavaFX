package controller;

import dao.ExpenseDAO;
import dao.IncomeDAO;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.Expense;
import model.Income;
import model.Report;
import utility.AlertUtil;
import utility.NavigationUtil;
import utility.SessionManager;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.*;

public class ReportController implements Initializable {

    @FXML private ComboBox<String> cbReportType;
    @FXML private DatePicker       dpFrom, dpTo;
    @FXML private Label            lblWelcome, lblSummary,
                                   lblRptIncome, lblRptExpense, lblRptSavings;

    @FXML private TableView<Report>           tableReport;
    @FXML private TableColumn<Report, String> colPeriod;
    @FXML private TableColumn<Report, Double> colIncome, colExpense, colSavings;

    private final IncomeDAO  incomeDAO  = new IncomeDAO();
    private final ExpenseDAO expenseDAO = new ExpenseDAO();
    private List<Report> currentReports = new ArrayList<>();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        lblWelcome.setText("Hello, " + SessionManager.getInstance().getCurrentUser().getFullName());
        cbReportType.getItems().addAll("Daily", "Weekly", "Monthly", "Yearly");
        cbReportType.setValue("Monthly");

        
        dpTo.setValue(LocalDate.now());
        dpFrom.setValue(LocalDate.now().minusMonths(1));

        setupTable();
    }

    

    private void setupTable() {
        colPeriod.setCellValueFactory(new PropertyValueFactory<>("label"));
        colIncome.setCellValueFactory(new PropertyValueFactory<>("totalIncome"));
        colExpense.setCellValueFactory(new PropertyValueFactory<>("totalExpense"));
        colSavings.setCellValueFactory(new PropertyValueFactory<>("netSavings"));

       
        colSavings.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setStyle(""); return; }
                setText(String.format("%.2f", v));
                setStyle(v >= 0 ? "-fx-text-fill:#16a34a;-fx-font-weight:bold;"
                                : "-fx-text-fill:#ef4444;-fx-font-weight:bold;");
            }
        });
    }

   
    @FXML
    private void handleGenerate() {
        LocalDate from = dpFrom.getValue();
        LocalDate to   = dpTo.getValue();
        if (from == null || to == null || from.isAfter(to)) {
            AlertUtil.showWarning("Date Error", "Please select a valid date range (From ≤ To).");
            return;
        }

        String type = cbReportType.getValue();
        int userId  = SessionManager.getInstance().getCurrentUserId();

        try {
            List<Income>  incomes  = incomeDAO.getIncomeByDateRange(userId, from, to);
            List<Expense> expenses = expenseDAO.getExpensesByDateRange(userId, from, to);

            currentReports = switch (type) {
                case "Daily"   -> buildDailyReports(incomes, expenses, from, to);
                case "Weekly"  -> buildWeeklyReports(incomes, expenses, from, to);
                case "Yearly"  -> buildYearlyReports(incomes, expenses, from, to);
                default        -> buildMonthlyReports(incomes, expenses, from, to);
            };

            tableReport.setItems(FXCollections.observableArrayList(currentReports));
            updateSummary(currentReports);
        } catch (SQLException e) {
            AlertUtil.showError("Report Error", e.getMessage());
        }
    }

    
    private List<Report> buildDailyReports(List<Income> incomes, List<Expense> expenses,
                                            LocalDate from, LocalDate to) {
        Map<LocalDate, double[]> map = new TreeMap<>();
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) map.put(d, new double[]{0, 0});
        incomes.forEach(i  -> map.computeIfAbsent(i.getIncomeDate(),  k -> new double[2])[0] += i.getAmount());
        expenses.forEach(e -> map.computeIfAbsent(e.getExpenseDate(), k -> new double[2])[1] += e.getAmount());
        List<Report> list = new ArrayList<>();
        map.forEach((d, v) -> list.add(new Report(d.toString(), v[0], v[1])));
        return list;
    }

    private List<Report> buildWeeklyReports(List<Income> incomes, List<Expense> expenses,
                                             LocalDate from, LocalDate to) {
        
        Map<String, double[]> map = new LinkedHashMap<>();
        incomes.forEach(i -> {
            String key = "Week " + i.getIncomeDate().get(java.time.temporal.IsoFields.WEEK_OF_WEEK_BASED_YEAR)
                    + " (" + i.getIncomeDate().getYear() + ")";
            map.computeIfAbsent(key, k -> new double[2])[0] += i.getAmount();
        });
        expenses.forEach(e -> {
            String key = "Week " + e.getExpenseDate().get(java.time.temporal.IsoFields.WEEK_OF_WEEK_BASED_YEAR)
                    + " (" + e.getExpenseDate().getYear() + ")";
            map.computeIfAbsent(key, k -> new double[2])[1] += e.getAmount();
        });
        List<Report> list = new ArrayList<>();
        map.forEach((k, v) -> list.add(new Report(k, v[0], v[1])));
        return list;
    }

    private List<Report> buildMonthlyReports(List<Income> incomes, List<Expense> expenses,
                                              LocalDate from, LocalDate to) {
        Map<String, double[]> map = new TreeMap<>();
        incomes.forEach(i -> {
            String key = Month.of(i.getIncomeDate().getMonthValue())
                    .getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + i.getIncomeDate().getYear();
            map.computeIfAbsent(key, k -> new double[2])[0] += i.getAmount();
        });
        expenses.forEach(e -> {
            String key = Month.of(e.getExpenseDate().getMonthValue())
                    .getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + e.getExpenseDate().getYear();
            map.computeIfAbsent(key, k -> new double[2])[1] += e.getAmount();
        });
        List<Report> list = new ArrayList<>();
        map.forEach((k, v) -> list.add(new Report(k, v[0], v[1])));
        return list;
    }

    private List<Report> buildYearlyReports(List<Income> incomes, List<Expense> expenses,
                                             LocalDate from, LocalDate to) {
        Map<String, double[]> map = new TreeMap<>();
        incomes.forEach(i -> map.computeIfAbsent(
                String.valueOf(i.getIncomeDate().getYear()), k -> new double[2])[0] += i.getAmount());
        expenses.forEach(e -> map.computeIfAbsent(
                String.valueOf(e.getExpenseDate().getYear()), k -> new double[2])[1] += e.getAmount());
        List<Report> list = new ArrayList<>();
        map.forEach((k, v) -> list.add(new Report(k, v[0], v[1])));
        return list;
    }

   

    @FXML
    private void handleExportCSV() {
        if (currentReports.isEmpty()) {
            AlertUtil.showWarning("No Data", "Generate a report first."); return;
        }

        FileChooser fc = new FileChooser();
        fc.setTitle("Export Report as CSV");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        fc.setInitialFileName("finance_report_" + LocalDate.now() + ".csv");
        File file = fc.showSaveDialog(getStage());

        if (file != null) {
            try (FileWriter fw = new FileWriter(file)) {
                fw.write("Period,Income,Expense,Net Savings\n");
                for (Report r : currentReports) {
                    fw.write(String.format("\"%s\",%.2f,%.2f,%.2f\n",
                            r.getLabel(), r.getTotalIncome(), r.getTotalExpense(), r.getNetSavings()));
                }
                AlertUtil.showInfo("Export Successful", "Report saved to:\n" + file.getAbsolutePath());
            } catch (IOException e) {
                AlertUtil.showError("Export Error", e.getMessage());
            }
        }
    }

    

    private void updateSummary(List<Report> reports) {
        double inc = reports.stream().mapToDouble(Report::getTotalIncome).sum();
        double exp = reports.stream().mapToDouble(Report::getTotalExpense).sum();
        double sav = inc - exp;
        String cur = SessionManager.getInstance().getCurrentUser().getCurrency();

        lblRptIncome.setText(cur + " " + String.format("%.2f", inc));
        lblRptExpense.setText(cur + " " + String.format("%.2f", exp));
        lblRptSavings.setText(cur + " " + String.format("%.2f", sav));
        lblSummary.setText(reports.size() + " record(s)");
    }

    

    private Stage getStage() { return (Stage) cbReportType.getScene().getWindow(); }

    @FXML private void showDashboard() { NavigationUtil.navigateTo(getStage(), "/view/Dashboard.fxml", "Dashboard"); }
    @FXML private void showIncome()    { NavigationUtil.navigateTo(getStage(), "/view/Income.fxml",    "Income"); }
    @FXML private void showExpenses()  { NavigationUtil.navigateTo(getStage(), "/view/Expense.fxml",   "Expenses"); }
    @FXML private void showBudget()    { NavigationUtil.navigateTo(getStage(), "/view/Budget.fxml",    "Budget"); }
    @FXML private void showReports()   { NavigationUtil.navigateTo(getStage(), "/view/Reports.fxml",   "Reports"); }
    @FXML private void showProfile()   { NavigationUtil.navigateTo(getStage(), "/view/Profile.fxml",   "Profile"); }

    @FXML
    private void handleLogout() {
        if (AlertUtil.showConfirm("Logout", "Are you sure?")) {
            SessionManager.getInstance().logout();
            NavigationUtil.navigateTo(getStage(), "/view/Login.fxml", "Finance Tracker");
        }
    }
}
