package controller;

import dao.UserDAO;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import model.User;
import utility.AlertUtil;
import utility.NavigationUtil;
import utility.SessionManager;
import utility.ValidationUtil;

import java.sql.SQLException;


public class LoginController {

    @FXML private TextField     tfUsername;
    @FXML private PasswordField pfPassword;
    @FXML private CheckBox      chkRemember;
    @FXML private Label         lblUsernameError;
    @FXML private Label         lblPasswordError;
    @FXML private Label         lblError;
    @FXML private Button        btnLogin;

    private final UserDAO userDAO = new UserDAO();

   

    @FXML
    private void handleLogin() {
        clearErrors();

        String usernameOrEmail = tfUsername.getText().trim();
        String password        = pfPassword.getText();

        boolean valid = true;

        if (ValidationUtil.isBlank(usernameOrEmail)) {
            showFieldError(lblUsernameError, "Username or email is required.");
            valid = false;
        }
        if (ValidationUtil.isBlank(password)) {
            showFieldError(lblPasswordError, "Password is required.");
            valid = false;
        }
        if (!valid) return;

        try {
            User user = userDAO.login(usernameOrEmail, password);
            if (user != null) {
                SessionManager.getInstance().setCurrentUser(user);
                navigateToDashboard();
            } else {
                showBanner("Invalid credentials. Please try again.");
            }
        } catch (SQLException ex) {
            showBanner("Database error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    @FXML
    private void handleGoToRegister() {
        Stage stage = (Stage) btnLogin.getScene().getWindow();
        NavigationUtil.navigateTo(stage, "/view/Register.fxml", "Finance Tracker – Register");
    }

    @FXML
    private void handleForgotPassword() {
        AlertUtil.showInfo("Forgot Password",
                "Please contact the administrator or reset your password through the profile settings after login.");
    }



    private void navigateToDashboard() {
        Stage stage = (Stage) btnLogin.getScene().getWindow();
        NavigationUtil.navigateTo(stage, "/view/Dashboard.fxml", "Finance Tracker – Dashboard");
    }

    private void showFieldError(Label lbl, String msg) {
        lbl.setText(msg);
        lbl.setVisible(true);
        lbl.setManaged(true);
    }

    private void showBanner(String msg) {
        lblError.setText(msg);
        lblError.setVisible(true);
        lblError.setManaged(true);
    }

    private void clearErrors() {
        lblUsernameError.setVisible(false); lblUsernameError.setManaged(false);
        lblPasswordError.setVisible(false); lblPasswordError.setManaged(false);
        lblError.setVisible(false);         lblError.setManaged(false);
    }
}
