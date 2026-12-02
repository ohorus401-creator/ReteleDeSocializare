package controller;

import javafx.scene.control.Alert;
import javafx.stage.Window;

/**
 * Helper that shows messages to the user in alert windows.
 */
public class MessageAlert {

    /**
     * Shows a message.
     *
     * @param owner  the window that owns the alert, can be null
     * @param type   the type of the alert
     * @param header the header of the alert
     * @param text   the text of the alert
     */
    public static void showMessage(Window owner, Alert.AlertType type, String header, String text) {
        Alert message = new Alert(type);
        message.setHeaderText(header);
        message.setContentText(text);
        message.initOwner(owner);
        message.showAndWait();
    }

    /**
     * Shows an error message.
     *
     * @param owner the window that owns the alert, can be null
     * @param text  the text of the error
     */
    public static void showErrorMessage(Window owner, String text) {
        showMessage(owner, Alert.AlertType.ERROR, "Eroare", text);
    }
}