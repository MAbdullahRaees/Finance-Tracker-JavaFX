package controller;

import dao.UserDAO;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;
import model.User;
import utility.AlertUtil;
import utility.NavigationUtil;
import utility.ValidationUtil;

import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;


public class RegisterController implements Initializable {

    @FXML private TextField     tfFullName, tfEmail, tfUsername, tfPhone;
    @FXML private PasswordField pfPassword, pfConfirm;
    @FXML private ComboBox<String> cbCurrency;
    @FXML private Label         lblFullNameErr, lblEmailErr, lblUsernameErr,
                                lblPasswordErr, lblConfirmErr,
                                lblStrength, lblError;

    private final UserDAO userDAO = new UserDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cbCurrency.getItems().addAll("PKR", "USD", "EUR", "GBP", "AED", "SAR");
        cbCurrency.setValue("PKR");

        
        pfPassword.textProperty().addListener((obs, o, n) ->
                lblStrength.setText("Strength: " + ValidationUtil.passwordStrength(n)));
    }

    

    @FXML
    private void handleRegister() {
        clearErrors();

        String fullName  = tfFullName.getText().trim();
        String email     = tfEmail.getText().trim();
        String username  = tfUsername.getText().trim();
        String phone     = tfPhone.getText().trim();
        String password  = pfPassword.getText();
        String confirm   = pfConfirm.getText();
        String currency  = cbCurrency.getValue();

        boolean valid = true;

        if (ValidationUtil.isBlank(fullName)) {
            show(lblFullNameErr, "Full name is required."); valid = false;
        }
        if (!ValidationUtil.isValidEmail(email)) {
            show(lblEmailErr, "Enter a valid email address."); valid = false;
        }
        if (ValidationUtil.isBlank(username) || username.length() < 4) {
            show(lblUsernameErr, "Username must be at least 4 characters."); valid = false;
        }
        if (!ValidationUtil.isValidPassword(password)) {
            show(lblPasswordErr, "Password must be 8+ chars with upper, lower, digit & special char.");
            valid = false;
        }
        if (!password.equals(confirm)) {
            show(lblConfirmErr, "Passwords do not match."); valid = false;
        }
        if (!valid) return;

        try {
            if (userDAO.usernameExists(username)) {
                show(lblUsernameErr, "Username already taken. Choose another."); return;
            }
            if (userDAO.emailExists(email)) {
                show(lblEmailErr, "Email already registered."); return;
            }

            User user = new User(fullName, email, username, password, phone, currency);
            if (userDAO.register(user)) {
                AlertUtil.showInfo("Registration Successful",
                        "Account created! You can now sign in.");
                handleGoToLogin();
            } else {
                showBanner("Registration failed. Please try again.");
            }
        } catch (SQLException ex) {
            showBanner("Database error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    @FXML
    private void handleGoToLogin() {
        Stage stage = (Stage) tfFullName.getScene().getWindow();
        NavigationUtil.navigateTo(stage, "/view/Login.fxml", "Finance Tracker – Login");
    }

    
    private void show(Label lbl, String msg) {
        lbl.setText(msg); lbl.setVisible(true); lbl.setManaged(true);
    }

    private void showBanner(String msg) {
        lblError.setText(msg); lblError.setVisible(true); lblError.setManaged(true);
    }

    private void clearErrors() {
        for (Label l : new Label[]{lblFullNameErr, lblEmailErr, lblUsernameErr,
                                    lblPasswordErr, lblConfirmErr, lblError}) {
            l.setVisible(false); l.setManaged(false);
        }
    }
}
