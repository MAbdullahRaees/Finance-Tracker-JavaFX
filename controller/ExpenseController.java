package controller;

import dao.ExpenseDAO;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import model.Expense;
import utility.AlertUtil;
import utility.NavigationUtil;
import utility.SessionManager;
import utility.ValidationUtil;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;


public class ExpenseController implements Initializable {

    @FXML private TextField     tfAmount, tfSearch;
    @FXML private ComboBox<String> cbCategory, cbFilterCategory;
    @FXML private DatePicker    dpDate;
    @FXML private TextArea      taDescription;
    @FXML private Label         lblFormError, lblTotalExpense, lblWelcome;
    @FXML private Button        btnSave;

    @FXML private TableView<Expense>               tableExpense;
    @FXML private TableColumn<Expense, Integer>    colId;
    @FXML private TableColumn<Expense, Double>     colAmount;
    @FXML private TableColumn<Expense, String>     colCategory, colDate, colDesc;
    @FXML private TableColumn<Expense, Void>       colAction;

    private final ExpenseDAO expenseDAO = new ExpenseDAO();
    private ObservableList<Expense> masterList = FXCollections.observableArrayList();
    private Expense selectedExpense = null;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        lblWelcome.setText("Hello, " + SessionManager.getInstance().getCurrentUser().getFullName());
        dpDate.setValue(LocalDate.now());

        cbCategory.getItems().addAll(Expense.CATEGORIES);
        cbCategory.setValue("Food");

        cbFilterCategory.getItems().add("All Categories");
        cbFilterCategory.getItems().addAll(Expense.CATEGORIES);
        cbFilterCategory.setValue("All Categories");
        cbFilterCategory.setOnAction(e -> applyFilters());

        setupTable();
        loadExpenses();

        tfSearch.textProperty().addListener((obs, o, n) -> applyFilters());
    }

    
    private void setupTable() {
        colId.setCellValueFactory(new PropertyValueFactory<>("expenseId"));
        colAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        colCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        colDate.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getExpenseDate().toString()));
        colDesc.setCellValueFactory(new PropertyValueFactory<>("description"));
        addActionColumn();

        tableExpense.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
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
        String amtStr    = tfAmount.getText().trim();
        String category  = cbCategory.getValue();
        LocalDate date   = dpDate.getValue();
        String desc      = taDescription.getText().trim();

        if (!ValidationUtil.isPositiveDouble(amtStr)) {
            showError("Please enter a valid positive amount."); return;
        }
        if (category == null || category.isBlank()) {
            showError("Please select a category."); return;
        }
        if (date == null) {
            showError("Please select a date."); return;
        }

        int userId = SessionManager.getInstance().getCurrentUserId();
        double amount = Double.parseDouble(amtStr);

        try {
            if (selectedExpense == null) {
                Expense exp = new Expense(userId, amount, category, date, desc);
                if (expenseDAO.addExpense(exp)) {
                    AlertUtil.showInfo("Success", "Expense saved.");
                    handleClear(); loadExpenses();
                }
            } else {
                selectedExpense.setAmount(amount);
                selectedExpense.setCategory(category);
                selectedExpense.setExpenseDate(date);
                selectedExpense.setDescription(desc);
                if (expenseDAO.updateExpense(selectedExpense)) {
                    AlertUtil.showInfo("Success", "Expense updated.");
                    handleClear(); loadExpenses();
                }
            }
        } catch (SQLException e) {
            showError("Database error: " + e.getMessage());
        }
    }

    private void handleDelete(Expense exp) {
        if (AlertUtil.showConfirm("Delete", "Delete this expense record?")) {
            try {
                expenseDAO.deleteExpense(exp.getExpenseId(),
                        SessionManager.getInstance().getCurrentUserId());
                loadExpenses();
            } catch (SQLException e) {
                AlertUtil.showError("Error", e.getMessage());
            }
        }
    }

    @FXML
    private void handleClear() {
        selectedExpense = null;
        tfAmount.clear(); taDescription.clear();
        cbCategory.setValue("Food");
        dpDate.setValue(LocalDate.now());
        btnSave.setText("Save Expense");
        tableExpense.getSelectionModel().clearSelection();
        clearError();
    }

   
    private void loadExpenses() {
        try {
            int userId = SessionManager.getInstance().getCurrentUserId();
            masterList = FXCollections.observableArrayList(expenseDAO.getAllExpenses(userId));
            applyFilters();
            updateTotal(masterList);
        } catch (SQLException e) {
            AlertUtil.showError("Error", "Could not load expenses: " + e.getMessage());
        }
    }

    private void applyFilters() {
        String keyword = tfSearch.getText() == null ? "" : tfSearch.getText().toLowerCase();
        String catFilter = cbFilterCategory.getValue();

        List<Expense> filtered = masterList.stream()
                .filter(e -> (catFilter == null || catFilter.equals("All Categories")
                              || e.getCategory().equals(catFilter)))
                .filter(e -> keyword.isBlank()
                          || e.getCategory().toLowerCase().contains(keyword)
                          || e.getExpenseDate().toString().contains(keyword)
                          || (e.getDescription() != null && e.getDescription().toLowerCase().contains(keyword)))
                .collect(Collectors.toList());

        ObservableList<Expense> filteredList = FXCollections.observableArrayList(filtered);
        tableExpense.setItems(filteredList);
        updateTotal(filteredList);
    }

    private void updateTotal(List<Expense> list) {
        double total = list.stream().mapToDouble(Expense::getAmount).sum();
        String cur = SessionManager.getInstance().getCurrentUser().getCurrency();
        lblTotalExpense.setText("Total: " + cur + " " + String.format("%.2f", total));
    }

    private void populateForm(Expense exp) {
        selectedExpense = exp;
        tfAmount.setText(String.valueOf(exp.getAmount()));
        cbCategory.setValue(exp.getCategory());
        dpDate.setValue(exp.getExpenseDate());
        taDescription.setText(exp.getDescription() != null ? exp.getDescription() : "");
        btnSave.setText("Update Expense");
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
