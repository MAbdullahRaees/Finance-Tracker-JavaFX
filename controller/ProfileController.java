package controller;

import dao.UserDAO;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.User;
import utility.*;

import java.io.*;
import java.net.URL;
import java.nio.file.Files;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class ProfileController implements Initializable {

    @FXML private ImageView    imgAvatar;
    @FXML private Label        lblUserId, lblWelcome, lblProfileMsg, lblPwdMsg;
    @FXML private TextField    tfFullName, tfUsername, tfEmail, tfPhone;
    @FXML private ComboBox<String> cbCurrency;
    @FXML private PasswordField pfCurrent, pfNew, pfConfirm;

    private final UserDAO userDAO = new UserDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cbCurrency.getItems().addAll("PKR", "USD", "EUR", "GBP", "AED", "SAR");
        loadUserData();
    }

    

    private void loadUserData() {
        User user = SessionManager.getInstance().getCurrentUser();
        lblWelcome.setText("Hello, " + user.getFullName());
        lblUserId.setText("User ID: #" + user.getUserId());
        tfFullName.setText(user.getFullName());
        tfUsername.setText(user.getUsername());
        tfEmail.setText(user.getEmail());
        tfPhone.setText(user.getPhone() != null ? user.getPhone() : "");
        cbCurrency.setValue(user.getCurrency());

        if (user.getProfilePic() != null && user.getProfilePic().length > 0) {
            imgAvatar.setImage(new Image(new ByteArrayInputStream(user.getProfilePic())));
        }
    }

    

    @FXML
    private void handleUpdateProfile() {
        hideMsg(lblProfileMsg);
        String fullName = tfFullName.getText().trim();
        String email    = tfEmail.getText().trim();
        String phone    = tfPhone.getText().trim();
        String currency = cbCurrency.getValue();

        if (ValidationUtil.isBlank(fullName)) {
            show(lblProfileMsg, "Full name cannot be empty.", false); return;
        }
        if (!ValidationUtil.isValidEmail(email)) {
            show(lblProfileMsg, "Please enter a valid email.", false); return;
        }

        User user = SessionManager.getInstance().getCurrentUser();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setCurrency(currency);

        try {
            if (userDAO.updateProfile(user)) {
                show(lblProfileMsg, "✓ Profile updated successfully!", true);
                lblWelcome.setText("Hello, " + user.getFullName());
            } else {
                show(lblProfileMsg, "Update failed. Try again.", false);
            }
        } catch (SQLException e) {
            show(lblProfileMsg, "DB error: " + e.getMessage(), false);
        }
    }

   

    @FXML
    private void handleChangePassword() {
        hideMsg(lblPwdMsg);
        String current = pfCurrent.getText();
        String newPwd  = pfNew.getText();
        String confirm = pfConfirm.getText();

        User user = SessionManager.getInstance().getCurrentUser();

        if (!PasswordUtil.verify(current, user.getPassword())) {
            show(lblPwdMsg, "Current password is incorrect.", false); return;
        }
        if (!ValidationUtil.isValidPassword(newPwd)) {
            show(lblPwdMsg, "New password must be 8+ chars with upper, lower, digit & special.", false); return;
        }
        if (!newPwd.equals(confirm)) {
            show(lblPwdMsg, "Passwords do not match.", false); return;
        }

        try {
            if (userDAO.updatePassword(user.getUserId(), newPwd)) {
                
                user.setPassword(PasswordUtil.hash(newPwd));
                show(lblPwdMsg, "✓ Password changed successfully!", true);
                pfCurrent.clear(); pfNew.clear(); pfConfirm.clear();
            }
        } catch (SQLException e) {
            show(lblPwdMsg, "DB error: " + e.getMessage(), false);
        }
    }

   
    @FXML
    private void handleUploadPicture() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Select Profile Picture");
        fc.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif"));
        File file = fc.showOpenDialog(getStage());

        if (file != null) {
            try {
                byte[] bytes = Files.readAllBytes(file.toPath());
                if (bytes.length > 2_000_000) {
                    AlertUtil.showWarning("File Too Large", "Please select an image under 2 MB.");
                    return;
                }
                userDAO.updateProfilePic(SessionManager.getInstance().getCurrentUserId(), bytes);
                SessionManager.getInstance().getCurrentUser().setProfilePic(bytes);
                imgAvatar.setImage(new Image(new ByteArrayInputStream(bytes)));
                AlertUtil.showInfo("Success", "Profile picture updated.");
            } catch (IOException | SQLException e) {
                AlertUtil.showError("Upload Error", e.getMessage());
            }
        }
    }

   

    private Stage getStage() { return (Stage) tfFullName.getScene().getWindow(); }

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

   
    private void show(Label lbl, String msg, boolean success) {
        lbl.setText(msg);
        lbl.setStyle(success ? "-fx-text-fill:#16a34a;" : "-fx-text-fill:#ef4444;");
        lbl.setVisible(true);
        lbl.setManaged(true);
    }

    private void hideMsg(Label lbl) {
        lbl.setVisible(false);
        lbl.setManaged(false);
    }
}
