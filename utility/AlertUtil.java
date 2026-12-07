package utility;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import java.util.Optional;

/**
 * Utility class for showing JavaFX alert dialogs.
 */
public class AlertUtil {

    private AlertUtil() {}   // utility class

    /** Shows an informational dialog. */
    public static void showInfo(String title, String message) {
        show(AlertType.INFORMATION, title, message);
    }

    /** Shows a warning dialog. */
    public static void showWarning(String title, String message) {
        show(AlertType.WARNING, title, message);
    }

    /** Shows an error dialog. */
    public static void showError(String title, String message) {
        show(AlertType.ERROR, title, message);
    }

    /**
     * Shows a confirmation dialog.
     * @return true if the user clicked OK/Yes.
     */
    public static boolean showConfirm(String title, String message) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    // ── Internal helper ──────────────────────────────────────────────

    private static void show(AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
