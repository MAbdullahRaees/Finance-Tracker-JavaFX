package controller;

import dao.IncomeDAO;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import model.Income;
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


public class IncomeController implements Initializable {

    @FXML private TextField  tfAmount, tfSearch;
    @FXML private TextField  tfSource;
    @FXML private DatePicker dpDate;
    @FXML private TextArea   taDescription;
    @FXML private Label      lblFormError, lblTotalIncome, lblWelcome;
    @FXML private Button     btnSave;

    @FXML private TableView<Income>               tableIncome;
    @FXML private TableColumn<Income, Integer>    colId;
    @FXML private TableColumn<Income, Double>     colAmount;
    @FXML private TableColumn<Income, String>     colSource, colDate, colDesc;
    @FXML private TableColumn<Income, Void>       colAction;

    private final IncomeDAO incomeDAO  = new IncomeDAO();
    private ObservableList<Income> masterList = FXCollections.observableArrayList();
    private Income selectedIncome = null;   // null → Add mode, non-null → Edit mode

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        lblWelcome.setText("Hello, " + SessionManager.getInstance().getCurrentUser().getFullName());
        dpDate.setValue(LocalDate.now());
        setupTable();
        loadIncome();

        
        tfSearch.textProperty().addListener((obs, o, n) -> filterTable(n));
    }

    

    private void setupTable() {
        colId.setCellValueFactory(new PropertyValueFactory<>("incomeId"));
        colAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        colSource.setCellValueFactory(new PropertyValueFactory<>("source"));
        colDate.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getIncomeDate().toString()));
        colDesc.setCellValueFactory(new PropertyValueFactory<>("description"));
        addActionColumn();

      
        tableIncome.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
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
                btnEdit.setOnAction(e -> {
                    Income inc = getTableView().getItems().get(getIndex());
                    populateForm(inc);
                });
                btnDelete.setOnAction(e -> {
                    Income inc = getTableView().getItems().get(getIndex());
                    handleDelete(inc);
                });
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
        String amountStr = tfAmount.getText().trim();
        String source    = tfSource.getText().trim();
        LocalDate date   = dpDate.getValue();
        String desc      = taDescription.getText().trim();

        if (!ValidationUtil.isPositiveDouble(amountStr)) {
            showError("Please enter a valid positive amount."); return;
        }
        if (ValidationUtil.isBlank(source)) {
            showError("Income source is required."); return;
        }
        if (date == null) {
            showError("Please select a date."); return;
        }

        int userId = SessionManager.getInstance().getCurrentUserId();
        double amount = Double.parseDouble(amountStr);

        try {
            if (selectedIncome == null) {
                // ── Add ──
                Income inc = new Income(userId, amount, source, date, desc);
                if (incomeDAO.addIncome(inc)) {
                    AlertUtil.showInfo("Success", "Income added successfully.");
                    handleClear();
                    loadIncome();
                }
            } else {
              
                selectedIncome.setAmount(amount);
                selectedIncome.setSource(source);
                selectedIncome.setIncomeDate(date);
                selectedIncome.setDescription(desc);
                if (incomeDAO.updateIncome(selectedIncome)) {
                    AlertUtil.showInfo("Success", "Income updated successfully.");
                    handleClear();
                    loadIncome();
                }
            }
        } catch (SQLException e) {
            showError("Database error: " + e.getMessage());
        }
    }

    private void handleDelete(Income inc) {
        if (AlertUtil.showConfirm("Delete Income",
                "Delete income of " + inc.getAmount() + " from " + inc.getSource() + "?")) {
            try {
                if (incomeDAO.deleteIncome(inc.getIncomeId(),
                        SessionManager.getInstance().getCurrentUserId())) {
                    loadIncome();
                }
            } catch (SQLException e) {
                AlertUtil.showError("Error", e.getMessage());
            }
        }
    }

    @FXML
    private void handleClear() {
        selectedIncome = null;
        tfAmount.clear(); tfSource.clear(); taDescription.clear();
        dpDate.setValue(LocalDate.now());
        btnSave.setText("Save Income");
        tableIncome.getSelectionModel().clearSelection();
        clearError();
    }

  

    private void loadIncome() {
        try {
            int userId = SessionManager.getInstance().getCurrentUserId();
            List<Income> list = incomeDAO.getAllIncome(userId);
            masterList = FXCollections.observableArrayList(list);
            tableIncome.setItems(masterList);

            double total = list.stream().mapToDouble(Income::getAmount).sum();
            String cur = SessionManager.getInstance().getCurrentUser().getCurrency();
            lblTotalIncome.setText("Total: " + cur + " " + String.format("%.2f", total));
        } catch (SQLException e) {
            AlertUtil.showError("Error", "Could not load income: " + e.getMessage());
        }
    }

    private void filterTable(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            tableIncome.setItems(masterList);
            return;
        }
        String kw = keyword.toLowerCase();
        List<Income> filtered = masterList.stream()
                .filter(i -> i.getSource().toLowerCase().contains(kw)
                          || i.getIncomeDate().toString().contains(kw)
                          || (i.getDescription() != null && i.getDescription().toLowerCase().contains(kw)))
                .collect(Collectors.toList());
        tableIncome.setItems(FXCollections.observableArrayList(filtered));
    }

    private void populateForm(Income inc) {
        selectedIncome = inc;
        tfAmount.setText(String.valueOf(inc.getAmount()));
        tfSource.setText(inc.getSource());
        dpDate.setValue(inc.getIncomeDate());
        taDescription.setText(inc.getDescription() != null ? inc.getDescription() : "");
        btnSave.setText("Update Income");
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
