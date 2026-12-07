package controller;

import dao.BudgetDAO;
import dao.ExpenseDAO;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.Budget;
import utility.AlertUtil;
import utility.NavigationUtil;
import utility.SessionManager;
import utility.ValidationUtil;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

public class BudgetController implements Initializable {

    @FXML private ComboBox<String>  cbCategory, cbMonth, cbYear;
    @FXML private ComboBox<String>  cbFilterMonth, cbFilterYear;
    @FXML private TextField         tfAmount;
    @FXML private Label             lblFormError, lblWelcome;
    @FXML private Button            btnSave;
    @FXML private VBox              alertBox;

    @FXML private TableView<Budget>              tableBudget;
    @FXML private TableColumn<Budget, String>    colCategory, colStatus;
    @FXML private TableColumn<Budget, Double>    colBudget, colSpent, colRemaining;
    @FXML private TableColumn<Budget, Void>      colAction;

    private final BudgetDAO  budgetDAO  = new BudgetDAO();
    private final ExpenseDAO expenseDAO = new ExpenseDAO();
    private Budget selectedBudget = null;

    private static final String[] MONTHS = {
        "January","February","March","April","May","June",
        "July","August","September","October","November","December"
    };

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        lblWelcome.setText("Hello, " + SessionManager.getInstance().getCurrentUser().getFullName());

       
        cbCategory.getItems().addAll(
                "Food","Transport","Bills","Shopping","Education","Health","Entertainment","Other");
        cbCategory.setValue("Food");

        for (String m : MONTHS) { cbMonth.getItems().add(m); cbFilterMonth.getItems().add(m); }

        int thisYear = LocalDate.now().getYear();
        for (int y = thisYear - 2; y <= thisYear + 1; y++) {
            cbYear.getItems().add(String.valueOf(y));
            cbFilterYear.getItems().add(String.valueOf(y));
        }

        cbMonth.setValue(MONTHS[LocalDate.now().getMonthValue() - 1]);
        cbYear.setValue(String.valueOf(thisYear));
        cbFilterMonth.setValue(MONTHS[LocalDate.now().getMonthValue() - 1]);
        cbFilterYear.setValue(String.valueOf(thisYear));

        setupTable();
        handleLoad();
    }

   

    private void setupTable() {
        colCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        colBudget.setCellValueFactory(new PropertyValueFactory<>("amount"));
        colSpent.setCellValueFactory(c ->
                new javafx.beans.property.SimpleDoubleProperty(c.getValue().getSpent()).asObject());
        colRemaining.setCellValueFactory(c ->
                new javafx.beans.property.SimpleDoubleProperty(c.getValue().getRemaining()).asObject());
        colStatus.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().isOverBudget() ? "⚠ Over Budget" : "✓ OK"));

       
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                setText(empty ? null : s);
                if (!empty && s != null && s.startsWith("⚠")) {
                    setStyle("-fx-text-fill:#ef4444;-fx-font-weight:bold;");
                } else {
                    setStyle("-fx-text-fill:#16a34a;-fx-font-weight:bold;");
                }
            }
        });

        addActionColumn();

        tableBudget.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n != null) populateForm(n);
        });
    }

    private void addActionColumn() {
        colAction.setCellFactory(col -> new TableCell<>() {
            private final Button btnEdit   = new Button("Edit");
            private final Button btnDelete = new Button("Del");
            private final HBox   box       = new HBox(6, btnEdit, btnDelete);
            {
                btnEdit.setStyle("-fx-background-color:#3b82f6;-fx-text-fill:white;-fx-font-size:11px;");
                btnDelete.setStyle("-fx-background-color:#ef4444;-fx-text-fill:white;-fx-font-size:11px;");
                btnEdit.setOnAction(e -> populateForm(getTableView().getItems().get(getIndex())));
                btnDelete.setOnAction(e -> handleDelete(getTableView().getItems().get(getIndex())));
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

   

    @FXML
    private void handleSave() {
        clearError();
        String category = cbCategory.getValue();
        String amtStr   = tfAmount.getText().trim();
        int month       = cbMonth.getSelectionModel().getSelectedIndex() + 1;
        int year        = Integer.parseInt(cbYear.getValue());

        if (!ValidationUtil.isPositiveDouble(amtStr)) {
            showError("Enter a valid positive budget amount."); return;
        }

        Budget budget = selectedBudget != null ? selectedBudget : new Budget();
        budget.setUserId(SessionManager.getInstance().getCurrentUserId());
        budget.setCategory(category);
        budget.setAmount(Double.parseDouble(amtStr));
        budget.setMonth(month);
        budget.setYear(year);

        try {
            if (budgetDAO.saveBudget(budget)) {
                AlertUtil.showInfo("Success", "Budget saved.");
                handleClear(); handleLoad();
            }
        } catch (SQLException e) {
            showError("Database error: " + e.getMessage());
        }
    }

    private void handleDelete(Budget b) {
        if (AlertUtil.showConfirm("Delete Budget", "Delete budget for " + b.getCategory() + "?")) {
            try {
                budgetDAO.deleteBudget(b.getBudgetId(),
                        SessionManager.getInstance().getCurrentUserId());
                handleLoad();
            } catch (SQLException e) {
                AlertUtil.showError("Error", e.getMessage());
            }
        }
    }

    @FXML
    private void handleClear() {
        selectedBudget = null;
        cbCategory.setValue("Food"); tfAmount.clear();
        btnSave.setText("Save Budget");
        tableBudget.getSelectionModel().clearSelection();
        clearError();
    }

    @FXML
    private void handleLoad() {
        try {
            int userId = SessionManager.getInstance().getCurrentUserId();
            int month  = cbFilterMonth.getSelectionModel().getSelectedIndex() + 1;
            int year   = Integer.parseInt(cbFilterYear.getValue());

            List<Budget> budgets = budgetDAO.getBudgetsByMonth(userId, month, year);
         
            for (Budget b : budgets) {
                double spent = expenseDAO.getSpentByCategory(userId, b.getCategory(), month, year);
                b.setSpent(spent);
            }

            tableBudget.setItems(FXCollections.observableArrayList(budgets));
            buildAlerts(budgets);
        } catch (SQLException e) {
            AlertUtil.showError("Error", "Could not load budgets: " + e.getMessage());
        }
    }

   

    private void buildAlerts(List<Budget> budgets) {
        alertBox.getChildren().clear();
        for (Budget b : budgets) {
            if (b.isOverBudget()) {
                Label lbl = new Label("⚠ " + b.getCategory()
                        + ": Over by " + String.format("%.2f", Math.abs(b.getRemaining())));
                lbl.setStyle("-fx-text-fill:#ef4444;-fx-font-size:12px;");
                alertBox.getChildren().add(lbl);
            } else if (b.getRemaining() < b.getAmount() * 0.1) {
                Label lbl = new Label("⚡ " + b.getCategory()
                        + ": Less than 10% remaining");
                lbl.setStyle("-fx-text-fill:#f97316;-fx-font-size:12px;");
                alertBox.getChildren().add(lbl);
            }
        }
        if (alertBox.getChildren().isEmpty()) {
            Label ok = new Label("✓ All budgets are within limits.");
            ok.setStyle("-fx-text-fill:#16a34a;");
            alertBox.getChildren().add(ok);
        }
    }

    private void populateForm(Budget b) {
        selectedBudget = b;
        cbCategory.setValue(b.getCategory());
        tfAmount.setText(String.valueOf(b.getAmount()));
        cbMonth.setValue(MONTHS[b.getMonth() - 1]);
        cbYear.setValue(String.valueOf(b.getYear()));
        btnSave.setText("Update Budget");
    }

   
    private Stage getStage() { return (Stage) tfAmount.getScene().getWindow(); }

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

    private void showError(String msg) {
        lblFormError.setText(msg); lblFormError.setVisible(true); lblFormError.setManaged(true);
    }
    private void clearError() {
        lblFormError.setVisible(false); lblFormError.setManaged(false);
    }
}
