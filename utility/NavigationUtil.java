package utility;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Utility class for navigating between FXML screens.
 */
public class NavigationUtil {

    private NavigationUtil() {}

    /**
     * Replaces the current scene on the given stage with a new FXML screen.
     *
     * @param stage     The current stage (window).
     * @param fxmlPath  Classpath-relative path, e.g. "/view/Dashboard.fxml"
     * @param title     Window title for the new scene.
     */
    public static void navigateTo(Stage stage, String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(NavigationUtil.class.getResource(fxmlPath));
            Parent root = loader.load();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(
                    NavigationUtil.class.getResource("/css/style.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle(title);
            stage.show();
        } catch (IOException e) {
            AlertUtil.showError("Navigation Error",
                    "Could not load screen: " + fxmlPath + "\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Opens a new window (keeps the old one open).
     */
    public static void openWindow(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(NavigationUtil.class.getResource(fxmlPath));
            Parent root = loader.load();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(
                    NavigationUtil.class.getResource("/css/style.css").toExternalForm());
            Stage stage = new Stage();
            stage.setTitle(title);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            AlertUtil.showError("Window Error",
                    "Could not open window: " + fxmlPath + "\n" + e.getMessage());
            e.printStackTrace();
        }
    }
}
